#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""import_exercise_images.py — importa poze de exercitii dintr-o arhiva stitch.

Usage:
    python tools/import_exercise_images.py <stitch_*.zip>             # dry-run (nu scrie nimic)
    python tools/import_exercise_images.py <stitch_*.zip> --apply     # scrie pozele + intrarea in harta
    python tools/import_exercise_images.py --coverage                 # regenereaza docs/exercise-image-coverage.md
        [--equipment home_dumbbells] [--gender male] [--out <file>]

Conventii:
  - numele folderului descrie exercitiul
    ("athletic_male_performing_band_wrist_curl_seated_..." -> "Band Wrist Curl"), potrivit
    contra catalogului din shared/.../DataProvider.kt;
  - fiecare poza se salveaza ca app/src/main/res/drawable/ex_<slug>\\.jpg (800x800 JPEG q80);
  - intrarea se adauga in blocul `images = mapOf(...)` din ExerciseImages.kt, cu cheia = numele
    EXACT din catalog (altfel recomandarea nu o gaseste niciodata).

Raport: MATCH / REFRESH (exercitiul avea deja poza) / UNMATCHED (folder fara exercitiu corespondent).
Idempotent: a doua rulare cu aceeasi arhiva nu schimba nici harta, nici JPEG-urile.
"""

import argparse
import io
import os
import re
import sys
import zipfile

PROJECT_ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DRAWABLE = os.path.join(PROJECT_ROOT, "app", "src", "main", "res", "drawable")
IMAGES_KT = os.path.join(
    PROJECT_ROOT, "app", "src", "main", "java", "com", "example", "kinetic", "ExerciseImages.kt"
)
DATA_PROVIDER = os.path.join(
    PROJECT_ROOT, "shared", "src", "commonMain", "kotlin", "com", "example", "kinetic", "shared",
    "DataProvider.kt"
)
COVERAGE_DOC = os.path.join(PROJECT_ROOT, "docs", "exercise-image-coverage.md")

STOPWORDS = {
    "athletic", "fit", "muscular", "man", "male", "female", "person", "performing",
    "with", "on", "a", "an", "the", "and", "from", "in", "for", "of", "to", "v",
}

BOX = "\u2500\u2500"

# Profilul folosit de --coverage (oglindit din prefs-ul de pe dispozitiv:
# shared_prefs/user_data_<id>.xml -> equipment_available / user_gender).
DEFAULT_EQUIPMENT = "home_dumbbells"
DEFAULT_GENDER = "male"

ALLOWED_TAGS = {
    "home_no_equipment": {"Bodyweight"},
    "home_dumbbells": {"Bodyweight", "Dumbbells", "Band", "Resistance band", "Weighted"},
    "full_gym": {
        "Bodyweight", "Dumbbells", "Barbell", "Cable", "Band", "Kettlebell", "EZ Bar", "Machine",
        "Assisted", "Stability Ball", "Medicine Ball", "Rope", "Sled Machine", "Ergometer",
        "Smith Machine", "Weighted", "Roller", "Resistance band", "Olympic barbell", "Bosu ball",
        "Wheel roller",
    },
}

GROUPS_RO = {
    "chest": "Piept", "back": "Spate", "shoulders": "Umeri", "biceps": "Biceps",
    "triceps": "Triceps", "abs": "Abdomen", "core": "Abdomen", "legs": "Picioare",
    "glutes": "Fese", "hamstrings": "Picioare", "calves": "Gambe", "forearms": "Antebrate",
    "arms": "Biceps", "cardio": "Cardio",
}

PPL_DAYS = [
    ("PUSH", ["chest", "shoulders", "triceps"]),
    ("PULL", ["back", "biceps", "forearms"]),
    ("LEGS", ["legs", "glutes", "calves"]),
]

COMPOUND_KEYWORDS = [
    "bench press", "incline press", "decline press", "chest press", "overhead press",
    "shoulder press", "military press", "squat", "front squat", "goblet squat", "leg press",
    "deadlift", "romanian deadlift", "sumo deadlift", "row", "bent over row", "cable row",
    "barbell row", "pull-up", "pull up", "chin-up", "chin up", "lat pulldown", "dip", "lunge",
    "split squat", "hip thrust", "glute bridge", "clean", "snatch", "jerk",
]


# ---------------------------------------------------------------- catalog

def load_catalog():
    """DataProvider.exercitiiPeGrupa -> {group: [(name, equipment), ...]} (ordinea din sursa)."""
    src = read(DATA_PROVIDER)
    groups = {}
    for name, group, equipment in re.findall(
        r'ExerciseDefinition\("([^"]+)",\s*"([^"]+)",\s*"([^"]+)"\)', src
    ):
        groups.setdefault(group, []).append((name, equipment))
    if not groups:
        fail("nu am gasit nicio definitie ExerciseDefinition in DataProvider.kt")
    return groups


def catalog_names(groups):
    return {name for items in groups.values() for name, _ in items}


# ------------------------------------------------------- folder -> exercise

def catalog_key(name):
    return re.sub(r"[^a-z0-9]", "", name.lower())


def folder_candidates(folder):
    words = [w for w in re.split(r"[_\-]+", folder.lower()) if w and w not in STOPWORDS]
    candidates = []
    for lo in range(len(words)):
        for hi in range(len(words), lo, -1):
            candidates.append(" ".join(words[lo:hi]).title())
    return candidates


def match_exercise(folder, index):
    for candidate in folder_candidates(folder):
        key = catalog_key(candidate)
        if len(key) < 4:
            continue
        if key in index:
            return index[key]
        hits = [name for k, name in index.items() if k.startswith(key)]
        if len(hits) == 1:
            return hits[0]
    return None


def name_to_slug(name):
    slug = re.sub(r"\(.*?\)", "", name)
    slug = re.sub(r"[^A-Za-z0-9]+", "_", slug)
    return slug.strip("_").lower()


# --------------------------------------------------------------- map I/O

def read(path):
    with io.open(path, encoding="utf-8") as handle:
        return handle.read()


def fail(message):
    print("EROARE: " + message)
    sys.exit(1)


def map_block(lines):
    """Intoarce (start, end) pentru blocul `private val images = mapOf(` ... `    )`."""
    starts = [i for i, l in enumerate(lines) if l.strip() == "private val images = mapOf("]
    if len(starts) != 1:
        fail("astept exact un bloc `private val images = mapOf(` in ExerciseImages.kt, gasit %d" % len(starts))
    start = starts[0]
    ends = [i for i in range(start, len(lines)) if lines[i] == "    )"]
    if not ends:
        fail("blocul `images = mapOf(` nu se inchide cu `    )`")
    return start, ends[0]


def map_entries(lines, start, end):
    """{nume exercitiu: slug} din liniile de intrare ale blocului."""
    entries = {}
    for line in lines[start + 1:end]:
        found = re.match(r'^\s+"(.+)" to R\.drawable\.ex_([A-Za-z0-9_]+),?\s*$', line)
        if found:
            entries[found.group(1)] = found.group(2)
    return entries


# ------------------------------------------------------------------- import

def plan_import(zip_path):
    catalog = load_catalog()
    index = {catalog_key(n): n for n in catalog_names(catalog) if len(catalog_key(n)) >= 4}

    with zipfile.ZipFile(zip_path) as archive:
        folders = sorted({
            entry.filename.split("/")[-2]
            for entry in archive.infolist()
            if entry.filename.endswith("/screen.png") and "/" in entry.filename
        })

    planned = []
    for folder in folders:
        name = match_exercise(folder, index)
        planned.append({
            "folder": folder,
            "name": name,
            "slug": name_to_slug(name) if name else None,
        })
    return planned


def existing_slugs():
    lines = read(IMAGES_KT).split("\n")
    start, end = map_block(lines)
    return map_entries(lines, start, end), lines, start, end


def run_import(zip_path, apply_changes):
    from PIL import Image

    entries, lines, start, end = existing_slugs()
    planned = plan_import(zip_path)
    zip_name = os.path.basename(zip_path)

    # Doua foldere pot descrie acelasi exercitiu (ex. "...calf_raise_1" si
    # "...calf_raise_2"): una singura poza poate ramane pe disc, deci pastram
    # ultimul folder in ordine alfabetica si raportam o singura potrivire.
    unique = {}
    for item in planned:
        unique[item["slug"] or item["folder"]] = item
    planned = list(unique.values())

    new_entries = []
    refreshed = []
    unmatched = []
    for item in planned:
        if not item["name"]:
            unmatched.append(item["folder"])
            continue
        (refreshed if item["name"] in entries else new_entries).append(item)

    print("arhiva: %s" % zip_name)
    print("MATCH     %2d" % (len(new_entries) + len(refreshed)))
    for item in new_entries + refreshed:
        tag = "REFRESH" if item in refreshed else "MATCH  "
        print("  %s  %-58s <- %s" % (tag, item["name"], item["folder"][:60]))
    print("UNMATCHED %2d" % len(unmatched))
    for folder in unmatched:
        print("  UNMATCHED  fara exercitiu in catalog: %s" % folder)

    if not apply_changes:
        print("\ndry-run: 0 fisiere scrise, harta neschimbata (adauga --apply)")
        return 0

    written = 0
    unchanged = 0
    with zipfile.ZipFile(zip_path) as archive:
        sources = {
            entry.filename: entry
            for entry in archive.infolist() if entry.filename.endswith("/screen.png")
        }
        for item in new_entries + refreshed:
            entry = next(
                (n for n in sources if n.split("/")[-2] == item["folder"]), None
            )
            if entry is None:
                continue
            image = Image.open(io.BytesIO(archive.read(entry))).convert("RGB")
            image = image.resize((800, 800), Image.LANCZOS)
            target = os.path.join(DRAWABLE, "ex_%s.jpg" % item["slug"])
            buffer = io.BytesIO()
            image.save(buffer, "JPEG", quality=80, optimize=True, progressive=True)
            payload = buffer.getvalue()
            if os.path.exists(target) and read_bytes(target) == payload:
                unchanged += 1
                continue
            write_bytes(target, payload)
            written += 1

    added = [item for item in new_entries]
    if added:
        insert_at = end
        header = [find_zip_header(lines, start, end, zip_name)]
        if header[0] is None:
            header = ["        // " + BOX + BOX + " Batch: " + zip_name + " " + BOX + BOX]
        else:
            header = []
        lines = lines[:insert_at] + header + [
            '        "%s" to R.drawable.ex_%s,' % (item["name"], item["slug"]) for item in added
        ] + lines[insert_at:]
        write_text(IMAGES_KT, "\n".join(lines))

    print("\naplicat: %d JPEG scrise, %d deja identice, %d intrari noi in harta"
          % (written, unchanged, len(added)))
    return 0


def find_zip_header(lines, start, end, zip_name):
    for line in lines[start + 1:end]:
        if line.strip().startswith("//") and zip_name in line:
            return line
    return None


def read_bytes(path):
    with open(path, "rb") as handle:
        return handle.read()


def write_bytes(path, payload):
    with open(path, "wb") as handle:
        handle.write(payload)


def write_text(path, text):
    if not text.endswith("\n"):
        text += "\n"
    parent = os.path.dirname(path)
    if parent:
        os.makedirs(parent, exist_ok=True)
    with io.open(path, "w", encoding="utf-8", newline="\n") as handle:
        handle.write(text)


# ---------------------------------------------------------------- coverage

def normalize_for_dedup(name):
    n = name.lower()
    n = re.sub(r"\s*\(.*?\)", "", n)
    n = re.sub(r"\s+on\s+(a |the |high |low |straight |dip|smith |cable |bar )?.*", "", n)
    n = re.sub(r"\s+with\s+.*", "", n)
    n = re.sub(r"\s*:\s*.*", "", n)
    return re.sub(r"\s+", " ", n).strip()


def is_compound(name):
    lower = name.lower()
    return any(keyword in lower for keyword in COMPOUND_KEYWORDS)


def exercise_priority(name, equipment):
    n = normalize_for_dedup(name)
    if equipment == "home_no_equipment":
        if n == "push-up":
            return 0
        if "push-up" in n and not any(x in n for x in ("handstand", "superman", "planche")):
            return 1
        if n in ("australian pull-up", "inverted row", "bodyweight row"):
            return 0
        if "row" in n and "cable" not in n and "barbell" not in n:
            return 1
        if n in ("pull-up", "chin-up"):
            return 0
        if "pull-up" in n or "chin-up" in n:
            return 1
        if n == "squat":
            return 0
        if "squat" in n and "barbell" not in n and "goblet" not in n:
            return 1
        if n == "lunge":
            return 0
        if "lunge" in n:
            return 1
        if "step-up" in n or "step up" in n:
            return 1
        if "glute bridge" in n or "hip thrust" in n:
            return 1
        if n in ("pike push-up", "pike push up"):
            return 0
        if "pike push" in n:
            return 1
        if "arm raise" in n and "barbell" not in n:
            return 1
        if n == "dip":
            return 2
        if "dip" in n and "assisted" not in n:
            return 2
        if "diamond push" in n:
            return 1
        if "close-grip push" in n:
            return 1
        if "curl" in n and "barbell" not in n and "cable" not in n:
            return 1
        if n == "plank":
            return 0
        if "plank" in n:
            return 1
        if "crunch" in n:
            return 1
        if "leg raise" in n:
            return 1
        if "russian twist" in n:
            return 1
        if "mountain climber" in n:
            return 1
        return 3
    if equipment == "home_dumbbells":
        for keyword in ("dumbbell", "push-up", "squat", "row", "curl", "press", "lunge"):
            if keyword in n:
                return 1
        return 3
    return 3


def pick_exercises(catalog, group_ro, equipment, gender):
    """Oglindeste FitnessAssistant.getExercisesFromProvider (max 4, ordinea din catalog)."""
    allowed = ALLOWED_TAGS.get(equipment, ALLOWED_TAGS["full_gym"])
    seen = set()
    filtered = []
    for name, tag in catalog.get(group_ro, []):
        key = normalize_for_dedup(name)
        if key in seen:
            continue
        if tag in allowed:
            seen.add(key)
            filtered.append((name, tag))
    if not filtered:
        seen = set()
        for name, tag in catalog.get(group_ro, []):
            key = normalize_for_dedup(name)
            if key in seen:
                continue
            if tag == "Bodyweight":
                seen.add(key)
                filtered.append((name, tag))
    if gender == "male":
        filtered = [x for x in filtered if "(female)" not in x[0].lower()]
    if gender == "female":
        filtered = [x for x in filtered if "(male)" not in x[0].lower()]
    filtered = [x for x in filtered if "stretch" not in x[0].lower()]
    filtered.sort(key=lambda x: (exercise_priority(x[0], equipment), 0 if is_compound(x[0]) else 1))
    return [x[0] for x in filtered[:4]]


def stretch_pool(catalog, group_ro, equipment):
    allowed = ALLOWED_TAGS.get(equipment, ALLOWED_TAGS["full_gym"])
    pool = [n for n, tag in catalog.get(group_ro, []) if "stretch" in n.lower() and tag in allowed]
    if not pool:
        pool = [n for n, tag in catalog.get(group_ro, []) if "stretch" in n.lower() and tag == "Bodyweight"]
    return pool


def run_coverage(equipment, gender, out_path):
    catalog = load_catalog()
    entries, _, _, _ = existing_slugs()
    photos = {name: slug for name, slug in entries.items()}

    lines = []
    lines.append("# Acoperire poze de exercitii (Today's Workout)")
    lines.append("")
    lines.append("Generat cu `python tools/import_exercise_images.py --coverage`. Sursa de adevar pentru")
    lines.append("selectie rămâne codul Kotlin (`FitnessAssistant` + `WorkoutCycleGenerator`); tabelul de mai")
    lines.append("jos oglindeste aceeasi ordine (filtru echipament -> dedup pe nume normalizat -> fara")
    lines.append("\"Stretch\" -> sortare pe prioritate + compuse -> primele 4).")
    lines.append("")
    lines.append("- Profil: echipament `%s`, gen `%s`, rotatie PPL pe zilele de antrenament." % (equipment, gender))
    lines.append("- Poze locale: %d exercitii in `ExerciseImages.images`." % len(photos))
    lines.append("- Intinderile (warm-up = prima grupa a zilei, cool-down = ultima) se rotesc cu ziua din ciclu.")
    lines.append("")

    missing = []
    fullgym_only = []
    used = set()
    from_pool = set()
    plan_exercises = set()
    plan_stretches = set()
    covered_stretches = set()
    missing_stretches = set()

    for day, groups in PPL_DAYS:
        lines.append("## %s" % day)
        lines.append("")
        lines.append("| Grupa | Exercitii selectate (max 4) | Poza |")
        lines.append("|---|---|---|")
        for group in groups:
            group_ro = GROUPS_RO[group]
            picks = pick_exercises(catalog, group_ro, equipment, gender)
            cells = []
            marks = []
            for name in picks:
                from_pool.add(name)
                plan_exercises.add(name)
                if name in photos:
                    used.add(name)
                    cells.append("**%s**" % name)
                    marks.append("da")
                else:
                    missing.append(name)
                    cells.append(name)
                    marks.append("nu")
            lines.append("| %s (`%s`) | %s | %s |"
                         % (group_ro, group, "<br>".join(cells), ", ".join(marks)))
        lines.append("")

    lines.append("## Intinderi care pot aparea")
    lines.append("")
    for day, groups in PPL_DAYS:
        warm = stretch_pool(catalog, GROUPS_RO[groups[0]], equipment)
        cool = stretch_pool(catalog, GROUPS_RO[groups[-1]], equipment)
        lines.append("- **%s**: warm-up %s (%d opțiuni), cool-down %s (%d opțiuni)"
                     % (day, GROUPS_RO[groups[0]], len(warm), GROUPS_RO[groups[-1]], len(cool)))
        for name in warm + cool:
            from_pool.add(name)
            plan_stretches.add(name)
            if name in photos:
                covered_stretches.add(name)
            else:
                missing_stretches.add(name)
    lines.append("")

    lines.append("## Poze importate care nu apar la acest profil")
    lines.append("")
    for name in sorted(photos):
        if name not in from_pool:
            fullgym_only.append(name)
            lines.append("- %s" % name)
    if not fullgym_only:
        lines.append("- niciuna")
    lines.append("")

    lines.append("## Rezumat")
    lines.append("")
    lines.append("| Categorie | Total | Cu poza | Fara poza |")
    lines.append("|---|---|---|---|")
    lines.append("| Exercitii selectate in plan | %d | %d | %d |"
                 % (len(plan_exercises), len(plan_exercises & used), len(missing)))
    lines.append("| Intinderi care pot aparea | %d | %d | %d |"
                 % (len(plan_stretches), len(covered_stretches), len(missing_stretches)))
    lines.append("")
    lines.append("### Lista de generat: exercitii fara poza (%d)" % len(missing))
    lines.append("")
    for name in missing:
        lines.append("- %s" % name)
    lines.append("")
    lines.append("### Intinderi fara poza (%d)" % len(missing_stretches))
    lines.append("")
    for name in sorted(missing_stretches):
        lines.append("- %s" % name)

    write_text(out_path, "\n".join(lines))
    print("scris %s" % os.path.relpath(out_path, PROJECT_ROOT))
    print("  exercitii: %d/%d cu poza  |  intinderi: %d/%d cu poza  |  poze nefolosite la profil: %d"
          % (len(plan_exercises & used), len(plan_exercises), len(covered_stretches),
             len(plan_stretches), len(fullgym_only)))
    return 0


# -------------------------------------------------------------------- main

def main():
    parser = argparse.ArgumentParser(description="Importa poze de exercitii dintr-o arhiva stitch.")
    parser.add_argument("zip", nargs="?", help="arhiva stitch cu foldere per exercitiu")
    parser.add_argument("--apply", action="store_true", help="scrie JPEG-urile si actualizeaza harta")
    parser.add_argument("--coverage", action="store_true", help="regenereaza raportul de acoperire")
    parser.add_argument("--equipment", default=DEFAULT_EQUIPMENT, help="profilul pentru --coverage")
    parser.add_argument("--gender", default=DEFAULT_GENDER, help="genul pentru --coverage")
    parser.add_argument("--out", default=COVERAGE_DOC, help="fisierul raportului de acoperire")
    args = parser.parse_args()

    if args.coverage:
        return run_coverage(args.equipment, args.gender, args.out)
    if not args.zip:
        parser.print_help()
        return 1
    if not os.path.isfile(args.zip):
        fail("arhiva nu exista: %s" % args.zip)
    return run_import(args.zip, args.apply)


if __name__ == "__main__":
    sys.exit(main())

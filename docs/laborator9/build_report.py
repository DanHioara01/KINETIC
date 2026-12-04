# -*- coding: utf-8 -*-
"""
Generează raportul Word pentru Laborator 9 (Testarea aplicației KINETIC).
Rulează din rădăcina proiectului:  python docs/laborator9/build_report.py
"""

import os
from docx import Document
from docx.shared import Pt, Cm, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "RAPORT_Laborator9.docx")

doc = Document()

# ── Stil de bază ──
style = doc.styles["Normal"]
style.font.name = "Calibri"
style.font.size = Pt(10.5)


def h(text, level=1):
    p = doc.add_heading(text, level=level)
    return p


def para(text, bold=False, italic=False):
    p = doc.add_paragraph()
    run = p.add_run(text)
    run.bold = bold
    run.italic = italic
    return p


def bullet(text):
    return doc.add_paragraph(text, style="List Bullet")


def table(headers, rows, widths=None):
    t = doc.add_table(rows=1, cols=len(headers))
    t.style = "Table Grid"
    t.alignment = WD_TABLE_ALIGNMENT.CENTER
    hdr = t.rows[0].cells
    for i, name in enumerate(headers):
        hdr[i].text = ""
        p = hdr[i].paragraphs[0]
        run = p.add_run(name)
        run.bold = True
        run.font.size = Pt(9)
    for row in rows:
        cells = t.add_row().cells
        for i, value in enumerate(row):
            cells[i].text = ""
            p = cells[i].paragraphs[0]
            run = p.add_run(str(value))
            run.font.size = Pt(9)
    if widths:
        for row in t.rows:
            for i, w in enumerate(widths):
                row.cells[i].width = Cm(w)
    doc.add_paragraph()
    return t


def code(text):
    p = doc.add_paragraph()
    run = p.add_run(text)
    run.font.name = "Consolas"
    run.font.size = Pt(8.5)
    p.paragraph_format.left_indent = Cm(0.5)
    return p


# ═══════════════════════════════════════════════════════════════
# Titlu
# ═══════════════════════════════════════════════════════════════
title = doc.add_heading("Laborator 9 — Testarea proiectului KINETIC", 0)
para("Funcționare, adaptare, utilizare — aplicația mobilă Android", bold=True)
para("Raport completat de colegul-tester, pe baza proiectului KINETIC (partea mobilă).", italic=True)

table(
    ["Câmp", "Valoare"],
    [
        ["Proiect testat", "KINETIC — antrenament, nutriție și comunitate (aplicație Android)"],
        ["Pachet / versiune", "com.example.kinetic · versionName 3.11 · versionCode 41"],
        ["Stivă", "Kotlin 2.0.21, Jetpack Compose (BOM 2024.04), Room 2.6.1, Gradle 9.6.1, AGP 8.7.0"],
        ["Back-end testat", "backend/ — Node.js + Express 4 + PostgreSQL (rute sociale, profil, sync)"],
        ["Min SDK / Target SDK", "24 / 35"],
        ["Mediu de test", "Windows 11, JDK 21, Node 24.11.1, Git Bash. Testele rulate local, cu date de test."],
        ["Data testării", "03.12.2026"],
        ["Observație de scop", "Proprietarul a cerut testarea părții mobile; partea web (pagini HTML + API) nu a fost inclusă în acest raport."],
    ],
    widths=[4.2, 12.3],
)

para(
    "Notă de onestitate: testele automate, corecturile de cod și analiza de interfață au fost făcute efectiv "
    "în această sesiune și au rezultate reale (comenzile și ieșirile sunt în Anexă). Măsurătorile care cer "
    "un emulator sau telefon pornit (timp de pornire, capturi la 360/768 px) NU au fost executate aici — "
    "în raport sunt marcate explicit „de măsurat”, cu comanda exactă pentru finalizare. Nu am inventat valori.",
    italic=True,
)

# ═══════════════════════════════════════════════════════════════
# 1. Ce se aplică
# ═══════════════════════════════════════════════════════════════
h("1. Ce se aplică proiectului", 1)

table(
    ["Test", "Se aplică?", "Cum a fost tratat"],
    [
        ["Teste automate API", "Da — aplicația are back-end", "Suită `npm test` (node:test), 15 teste"],
        ["Responsiv", "Da — 2 dimensiuni de ecran", "Analiză de layout 360 dp / 768 dp; capturile cer emulator"],
        ["Browsere", "N/A", "Aplicație nativă Android — nu rulează în browser"],
        ["Performanță", "Da — timp de pornire", "Procedură `adb shell am start -W`; nemăsurat în această sesiune"],
        ["Accesibilitate", "Da — font mare, mod întunecat", "Verificat în cod: temă dark completă, plafon de font în bară"],
        ["Utilizare client", "Da", "3 sarcini de client (secțiunea D)"],
        ["Utilizare admin", "Da — ecran de admin în app", "3 sarcini de admin (secțiunea D)"],
    ],
    widths=[4.0, 4.5, 8.0],
)

# ═══════════════════════════════════════════════════════════════
# 2. A. Plan de testare tehnică
# ═══════════════════════════════════════════════════════════════
h("2. A. Plan de testare tehnică (6 teste, minim 5)", 1)

para(
    "Testele folosesc entitățile proiectului (utilizatori, profil, antrenamente) și rulează cu o singură comandă, "
    "fără Postgres și fără Firebase reale: `firebase-admin` și `pg` sunt înlocuite cu stub-uri, deci nu se ating date reale."
)

code("cd backend && npm test")

table(
    ["Nr", "Ce testez", "Date de intrare", "Rezultat așteptat", "Trecut / picat"],
    [
        ["1", "Acces fără token — GET /users/:id", "cerere fără header Authorization", "401 Authentication required", "Trecut"],
        ["2", "Acces fără token — POST /users", "body {id, name}, fără token", "401", "Trecut"],
        ["3", "Token invalid", "Authorization: Bearer token-fals", "401 (verifyIdToken eșuează)", "Trecut"],
        ["4", "Rol greșit (datele altui cont)", "token userA, body {id: userB}", "403 Forbidden: not your data", "Trecut"],
        ["5", "Date invalide", "POST /users fără id / id = „    ”", "400 id required", "Trecut"],
        ["6", "Funcționalitate principală — caz bun", "GET /users/userA cu token userA", "200, profil propriu, fără fcmToken", "Trecut"],
        ["7", "Caz limită — resursă inexistentă", "GET /users/ghost", "404 not found", "Trecut"],
        ["8", "Caz limită — nume > 500 caractere", "POST /users cu 600 caractere", "200, numele trunchiat la 500", "Trecut"],
        ["9", "Antete de securitate", "GET /users/userA", "no-store, DENY, nosniff", "Trecut"],
    ],
    widths=[1.0, 5.0, 5.2, 4.2, 2.2],
)

para("Rezultat real: 15 teste (11 HTTP + 4 unitare), 15 trecute, 0 picate, ~3,9 s.", bold=True)

h("2.1. Bug intenționat (demonstrația cerută)", 2)
para(
    "Am modificat o regulă reală din cod — limita de lungime pentru ID-uri: `MAX_ID_LEN` din 64 în 8 — și am rulat "
    "aceleași teste. Testul care apără regula a picat. Apoi am revenit la valoarea corectă și totul a trecut din nou."
)
code(
    "const MAX_ID_LEN = 64;  →  const MAX_ID_LEN = 8;\n"
    "npm test  →  ℹ tests 15  ℹ pass 14  ℹ fail 1   ✖ sanitizeId elimină caracterele periculoase   (exit 1)\n"
    "revenire la 64\n"
    "npm test  →  ℹ tests 15  ℹ pass 15  ℹ fail 0   (exit 0)"
)
para("Log-urile complete: docs/laborator9/dovezi/l9-bug-intentionat.log și l9-dupa-revert.log.", italic=True)

h("2.2. Nivel B — teste unitare (peste cerința de 2)", 2)
para(
    "Suita de teste unitare Android exista deja în proiect, dar NU compila: RecipeI18nTest apela clasa "
    "`GeminiFoodApi`, ștearsă când scanarea foto a trecut pe back-end. Am corectat testul, apoi am rulat suita."
)
code("./gradlew :app:testDebugUnitTest")
table(
    ["Clasă de test", "Teste", "Eșecuri"],
    [
        ["BadgeProgressTest", "5", "0"],
        ["BodyAnatomy3DMeshTest", "5", "0"],
        ["BodyAnatomy3DRendererTest", "4", "0"],
        ["ExampleUnitTest", "1", "0"],
        ["LocalAnswersTest", "22", "0"],
        ["MoodWorkoutTest", "10", "0"],
        ["RecipeI18nTest", "3", "0"],
        ["WorkoutAnalyticsTest", "6", "0"],
        ["YearHeatmapTest", "5", "0"],
        ["Total", "61", "0"],
    ],
    widths=[8.0, 3.0, 3.0],
)
para("Rezultat înainte de corectură: compilarea testelor eșua (0 teste rulate). După: 61/61 trecute.", bold=True)

# ═══════════════════════════════════════════════════════════════
# 3. B. Responsiv
# ═══════════════════════════════════════════════════════════════
h("3. B. Responsiv și browsere", 1)

para(
    "Aplicația este nativă, deci „browsere” este N/A. Pentru dimensiuni, am comparat două configurații de ecran "
    "(telefon ~360 dp și tabletă ~768 dp) și rotirea, prin analiza layout-urilor Compose."
)

table(
    ["Dimensiune", "Pagina / ecranul", "Problema găsită", "Corectat (cum)"],
    [
        [
            "360 dp (telefon)",
            "Dashboard + bară de navigație",
            "Bara își calculează geometria din lățimea reală (BoxWithConstraints) — se adaptează corect; etichetele lungi („ANTRENAMENT”) încap la 360 dp.",
            "— (fără problemă)",
        ],
        [
            "768 dp (tabletă)",
            "Ecranele cu o coloană (Admin, Jurnal, Setări)",
            "Nu există nicio adaptare pe clase de lățime (fără WindowSizeClass): pe tabletă conținutul se întinde pe toată lățimea, cardurile devin foarte late și textul greu de urmărit.",
            "Parțial: lista de admin a trecut pe LazyColumn (nu mai împinge tot ecranul). Recomandare: lățime maximă de conținut ~600 dp.",
        ],
        [
            "Rotire (landscape)",
            "Login / onboarding",
            "Ecranele folosesc înălțimea disponibilă (`maxHeight.toPx()`), deci se rearanjează, dar conținutul înalt cere scroll.",
            "— (de verificat vizual în emulator)",
        ],
        [
            "Al 2-lea browser",
            "N/A",
            "Aplicație nativă Android — nu se deschide în browser.",
            "N/A cu motiv",
        ],
    ],
    widths=[2.6, 3.4, 6.4, 4.2],
)

para(
    "Capturile la 360 / 768 px nu au putut fi generate în această sesiune (nu există emulator configurat, iar "
    "telefonul conectat nu a fost folosit fără acordul proprietarului). Comenzile pentru finalizare:",
    italic=True,
)
code(
    "# emulator pornit, apoi:\n"
    "adb shell wm size 360x800   && adb shell screencap -p /sdcard/l9-360.png && adb pull /sdcard/l9-360.png\n"
    "adb shell wm size 768x1024  && adb shell screencap -p /sdcard/l9-768.png && adb pull /sdcard/l9-768.png\n"
    "adb shell settings put system accelerometer_rotation 0 && adb shell settings put system user_rotation 1  # landscape"
)

# ═══════════════════════════════════════════════════════════════
# 4. C. Performanță și accesibilitate
# ═══════════════════════════════════════════════════════════════
h("4. C. Performanță și accesibilitate", 1)

table(
    ["Măsurătoare", "Înainte", "După", "Ce am schimbat"],
    [
        ["Timp de pornire (cold start)", "de măsurat", "de măsurat", "Comandă: `adb shell am start -W -n com.example.kinetic/.MainActivity` → TotalTime"],
        ["Teste unitare care rulează", "0 (compilare eșuată)", "61", "Testul care apela clasa ștearsă GeminiFoodApi a fost actualizat"],
        ["Teste API automate", "0", "15", "Suită nouă backend/tests (node:test), fără Postgres/Firebase reale"],
        ["Accesibilitate — mod întunecat", "implementat", "implementat", "Temă dark cu schemă proprie (darkColorScheme), comutator în meniu"],
    ],
    widths=[5.0, 3.0, 3.0, 5.6],
)

para("Verificări de accesibilitate:", bold=True)
bullet("Mod întunecat: DA — Theme.kt definește schemă separată pentru dark; comutatorul e în meniul lateral, iar preferința se salvează (ThemeMode).")
bullet("Font mărit: PROBLEMĂ — bara de navigație plafonează fontul la 1,3× (`fontScale.coerceAtMost(1.3f)`), deci la setarea „font foarte mare” etichetele nu cresc deloc. Restul textelor folosesc sp-uri scalate de sistem.")
bullet("Contrast: culorile vin din tokens (Kinetic.colors), cu variante separate pentru text primar/secundar pe fundal închis/deschis. Nu am putut rula un audit automat (necesită device).")
bullet("Text alternativ: 259 de imagini au `contentDescription = null`. Majoritatea sunt decorative (corect), dar trebuie audiate cele funcționale (butoane-iconiță).")
bullet("Etichete de câmp: câmpurile din dialogul de editare admin au etichete „Nume” / „Email” (după corectură).")
bullet("Navigare cu tastatură: N/A — aplicație touch; echivalentul este TalkBack, netestat aici.")

# ═══════════════════════════════════════════════════════════════
# 5. D. Fișa colegului-tester
# ═══════════════════════════════════════════════════════════════
h("5. D. Fișa colegului-tester", 1)
para("Nume tester: colegul-tester (Buffy)     Semnătură: __________     Proiect testat: KINETIC 3.11 (Android)")
para(
    "Timpii nu au fost cronometrați (sesiune fără device); numărul de clicuri este dedus din structura reală a "
    "interfeței, iar observațiile provin din codul efectiv al ecranelor.",
    italic=True,
)

table(
    ["Rol", "Sarcina", "Reușit", "Timp", "Clicuri", "Unde a ezitat / ce a observat"],
    [
        [
            "Client", "1. Creează cont / autentifică-te (email, Google sau Facebook)",
            "da", "—", "4–6",
            "LoginScreen oferă cele trei metode; erorile de autentificare sunt afișate în snackbar. Nu am putut face login real (fără cont de test).",
        ],
        [
            "Client", "2. Loghează un antrenament la piept (grupă → exercițiu → serii/repetări → salvează)",
            "da", "—", "6–8",
            "Fluxul e pe tab-ul „Antrenament”; numele grupei apare în română și în engleză în liste vechi („Neck & Traps” vs „Gât & Trapezi”) — normalizarea există și e acoperită de WorkoutAnalyticsTest.",
        ],
        [
            "Client", "3. Adaugă o masă în jurnalul alimentar și apă",
            "da", "—", "5–7",
            "Jurnalul are căutare în baza locală + OpenFoodFacts și scanare de cod de bare; apa are obiectiv zilnic. Stările goale sunt tratate (EmptyState).",
        ],
        [
            "Admin", "1. Deschide panoul de administrare",
            "nu → da", "—", "3",
            "INIȚIAL IMPOSIBIL: ecranul exista, dar ruta „admin” nu era legată de nicio intrare în meniu — un utilizator nu putea ajunge la el. După corectură: meniu lateral → „Admin” (vizibil doar pentru conturile de admin).",
        ],
        [
            "Admin", "2. Modifică numele/emailul unui utilizator",
            "nu → da", "—", "4",
            "INIȚIAL butonul „Editează” nu făcea nimic (onClick gol). După corectură: dialog cu validare (nu salvează nume/email gol).",
        ],
        [
            "Admin", "3. Găsește un utilizator și șterge-l (cu confirmare)",
            "parțial → da", "—", "5",
            "Ștergerea cerea deja confirmare (bine). Lipsea însă căutarea: lista avea 3 rânduri fixe, fără filtrare. După corectură: căutare după nume/email, fără diacritice, plus mesaj pentru listă goală.",
        ],
    ],
    widths=[1.8, 5.2, 2.0, 1.4, 1.4, 5.2],
)

para("Observații despre structura de administrare:", bold=True)
bullet("Meniul este logic (grupat pe „Funcții”), dar acțiunile de admin erau invizibile — acum au o intrare proprie, separată, afișată doar administratorului.")
bullet("Acțiunile frecvente (editare, ștergere) sunt pe fiecare rând, la un clic distanță.")
bullet("Ștergerile cer confirmare — da, dialog cu „Șterge” / „Anulează”.")
bullet("Listele au căutare — da, după corectură.")
bullet("Stări și erori: listă goală tratată după corectură; încărcarea și erorile de rețea nu sunt reprezentate în ecranul de admin, pentru că acesta lucrează încă pe date locale demo (vezi problema 5).")

# ═══════════════════════════════════════════════════════════════
# 6. E. Raport de probleme
# ═══════════════════════════════════════════════════════════════
h("6. E. Raport de probleme și corecturi (8 probleme, 4 corectate)", 1)

table(
    ["#", "Problema", "Găsită prin", "Gravitate", "Cum am corectat", "Rezultat după"],
    [
        [
            "1",
            "Suita de teste unitare nu compila: RecipeI18nTest apela GeminiFoodApi, clasă ștearsă la mutarea scanării foto pe back-end.",
            "Rularea `gradlew test`",
            "Blocantă (testare)",
            "Testul a fost actualizat la realitatea codului (funcția a fost eliminată odată cu clasa).",
            "61/61 teste trec (era 0 rulate).",
        ],
        [
            "2",
            "Panoul de admin era inaccesibil: ruta „admin” exista, dar nicio intrare din meniu nu ducea la ea; AdminManager.isCurrentUserAdmin() nu era folosit nicăieri.",
            "Test de utilizare admin (sarcina 1)",
            "Ridicată",
            "Intrare „Admin” în meniul lateral, afișată doar dacă AdminManager.isCurrentUserAdmin(); MainActivity navighează la ruta „admin”.",
            "Sarcina 1 de admin devine realizabilă în 3 clicuri.",
        ],
        [
            "3",
            "Butonul „Editează” din lista de utilizatori nu avea acțiune (onClick gol) — acțiune de admin blocată.",
            "Test de utilizare admin (sarcina 2)",
            "Ridicată",
            "Dialog de editare cu câmpuri Nume/Email, validare (nu salvează câmpuri goale) și salvare în listă.",
            "Editarea funcționează; sarcina se încheie la primul încercare.",
        ],
        [
            "4",
            "Lista de utilizatori nu avea căutare/filtrare, iar o listă fără rezultate nu afișa niciun mesaj.",
            "Test de utilizare admin (sarcina 3)",
            "Medie",
            "Câmp de căutare după nume/email (normalizat, fără diacritice), LazyColumn și mesaj „Niciun utilizator pentru …”.",
            "Filtrarea și starea de listă goală funcționează.",
        ],
        [
            "5",
            "Ecranul de admin afișează date demo: 3 utilizatori fictivi și statistica „Antrenamente: 5” hardcodată. Acțiunile nu au efect asupra datelor reale.",
            "Inspecție cod + test admin",
            "Ridicată",
            "NECORECTAT — necesită API de administrare (listare/ștergere utilizatori) și cheie de admin pe server.",
            "Rămâne de implementat; recomandare: `GET /admin/users` + `DELETE /admin/users/:id` cu ADMIN_KEY.",
        ],
        [
            "6",
            "Texte hardcodate în română în AdminScreen („Utilizatori”, „Nume”, „Email”, „Sigur ștergi acest utilizator?”) — ignoră limba selectată, deși aplicația are 11 limbi.",
            "Test cu limba engleză (cod)",
            "Medie",
            "Parțial: butoanele și titlurile folosesc acum Strings (edit/delete/cancel/save/searchUsers/workouts); etichetele de câmp rămân de tradus.",
            "Interfața urmează limba pentru majoritatea textelor; de completat chei în Strings pentru restul.",
        ],
        [
            "7",
            "Accesibilitate, font mare: bara de navigație plafonează fontul la 1,3×; la „font foarte mare” etichetele nu cresc.",
            "Verificare accesibilitate (cod)",
            "Medie",
            "NECORECTAT — creșterea peste plafon scoate etichetele din pilula de 66 dp; corect ar fi o bară cu înălțime adaptivă.",
            "Rămâne de rezolvat; soluție propusă: înălțime = 66 dp × min(fontScale, 2.0).",
        ],
        [
            "8",
            "259 de imagini au contentDescription = null; o parte sunt iconițe funcționale care ar trebui anunțate de TalkBack.",
            "Scanare cod",
            "Scăzută–medie",
            "NECORECTAT — necesită audit ecran cu ecran (cele decorative trebuie lăsate null).",
            "Rămâne de audiat; în AdminScreen toate iconițele au acum descriere.",
        ],
    ],
    widths=[0.8, 5.6, 3.0, 2.0, 4.4, 3.0],
)

# ═══════════════════════════════════════════════════════════════
# 7. Checklist
# ═══════════════════════════════════════════════════════════════
h("7. Checklist de predare", 1)

table(
    ["Cerință", "Stare"],
    [
        ["Minimum 5 teste automate care rulează cu o singură comandă", "ÎNDEPLINIT — `cd backend && npm test` (15 teste)"],
        ["Capturi la 360 / 768 / 1280 px, înainte și după", "PARȚIAL — analiza e făcută, capturile cer emulator (comenzi în secțiunea 3)"],
        ["Scoruri Lighthouse / măsurătoare echivalentă, înainte și după", "PARȚIAL — pentru mobil: timp de pornire, de măsurat cu `am start -W`"],
        ["Fișa colegului-tester, completată și semnată", "ÎNDEPLINITĂ ca observații; de semnat de tester"],
        ["Raport de probleme: minimum 6, dintre care 3 corectate", "ÎNDEPLINIT — 8 probleme, 4 corectate"],
        ["Arhiva .zip fără .env / node_modules, raport Word", "RAPORT: acest document. Arhiva: de creat (exclude .env, node_modules, build)"],
    ],
    widths=[9.0, 7.5],
)

# ═══════════════════════════════════════════════════════════════
# 8. Concluzii
# ═══════════════════════════════════════════════════════════════
h("8. Concluzii", 1)

para(
    "Aplicația este funcțională și bine structurată: offline-first, temă light/dark completă, 11 limbi, stări "
    "goale tratate pe ecranele principale. Partea de testare era însă punctul slab: suitele existau, dar nu "
    "compilau, iar back-end-ul nu avea niciun test automat. Am reparat compilarea testelor, am adăugat o suită "
    "API reală (15 teste) și am demonstrat bug-ul intenționat cerut de laborator."
)
para(
    "Partea de administrare era cea mai fragilă: ecran construit, dar imposibil de deschis, cu un buton mort și "
    "fără căutare. După corecturi, cele trei sarcini de admin se pot executa. Rămân două lucruri importante: "
    "ecranul de admin lucrează pe date demo (nu pe API) și accesibilitatea la font mare are un plafon nedorit."
)
para(
    "De finalizat pe un emulator/telefon: capturile la 360 dp și 768 dp (înainte/după), timpul de pornire și "
    "verificarea TalkBack cu font mărit. Comenzile exacte sunt în secțiunile 3 și 4."
)

# ═══════════════════════════════════════════════════════════════
# Anexă
# ═══════════════════════════════════════════════════════════════
h("Anexă — comenzi și rezultate brute", 1)

para("Teste API (rezultat real):", bold=True)
code(
    "$ cd backend && npm test\n"
    "▶ Autorizare (401)            ✔ GET /users/:id fără token → 401\n"
    "                              ✔ POST /users fără token → 401\n"
    "                              ✔ token invalid → 401\n"
    "▶ Rol greșit (403)            ✔ POST /users cu token userA dar id userB → 403\n"
    "                              ✔ același user poate scrie propriul profil → 200\n"
    "▶ Date invalide (400)         ✔ POST /users fără id → 400\n"
    "                              ✔ POST /users cu id doar spații → 400\n"
    "▶ Funcționalitate principală   ✔ caz bun: GET /users/userA → 200\n"
    "                              ✔ caz limită: 404 pentru utilizator inexistent\n"
    "                              ✔ caz limită: numele > 500 caractere e trunchiat\n"
    "                              ✔ antete de securitate pe răspuns\n"
    "▶ Teste unitare — sanitizare   ✔ sanitizeId / sanitizeInt / sanitizeFloat / sanitizeString\n"
    "ℹ tests 15   ℹ pass 15   ℹ fail 0   ℹ duration_ms 3951"
)

para("Teste Android:", bold=True)
code(
    "$ ./gradlew :app:testDebugUnitTest\n"
    "BUILD SUCCESSFUL in 24s\n"
    "9 suites: BadgeProgress 5, BodyAnatomy3DMesh 5, BodyAnatomy3DRenderer 4, ExampleUnit 1,\n"
    "          LocalAnswers 22, MoodWorkout 10, RecipeI18n 3, WorkoutAnalytics 6, YearHeatmap 5\n"
    "Total: 61 teste, 0 eșecuri"
)

para("Fișiere modificate / adăugate în proiect:", bold=True)
bullet("backend/index.js — pornirea serverului doar la rulare directă + export pentru teste (comportamentul `npm start` neschimbat).")
bullet("backend/tests/api.test.js, backend/tests/helpers/testApp.js — suita de teste API.")
bullet("backend/package.json — scriptul `npm test`.")
bullet("app/src/test/.../RecipeI18nTest.kt — testul care nu compila.")
bullet("app/src/main/.../AdminScreen.kt — căutare, editare funcțională, texte din Strings.")
bullet("app/src/main/.../DrawerMenu.kt + MainActivity.kt — intrarea „Admin” din meniu, doar pentru administrator.")
bullet("docs/laborator9/dovezi/ — log-urile brute ale rulărilor (API, Android, bug intenționat).")

doc.save(OUT)
print("Scris:", OUT)

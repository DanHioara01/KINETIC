# -*- coding: utf-8 -*-
"""
Generează prezentarea de predare (Laborator 10) pentru proiectul KINETIC.
Rulează din rădăcina proiectului:  python docs/laborator10/build_presentation.py
"""

import os
from pptx import Presentation
from pptx.util import Inches, Pt, Emu
from pptx.dml.color import RGBColor
from pptx.enum.text import PP_ALIGN, MSO_ANCHOR
from pptx.enum.shapes import MSO_SHAPE, MSO_CONNECTOR
from pptx.oxml.ns import qn

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
OUT = os.path.join(ROOT, "docs", "laborator10", "KINETIC_Prezentare_Laborator10.pptx")

BG = RGBColor(0x12, 0x12, 0x12)
CARD = RGBColor(0x1C, 0x16, 0x17)
EMBER = RGBColor(0xEC, 0x01, 0x23)
CREAM = RGBColor(0xF5, 0xED, 0xDA)
GRAY = RGBColor(0x9E, 0x92, 0x88)
GOLD = RGBColor(0xC4, 0xA8, 0x82)
GREEN = RGBColor(0x4C, 0xAF, 0x50)
WHITE = RGBColor(0xFF, 0xFF, 0xFF)

prs = Presentation()
prs.slide_width = Inches(13.333)
prs.slide_height = Inches(7.5)

BLANK = prs.slide_layouts[6]
IMG = os.path.join(ROOT, "build", "labs_img")
SW = 13.333


def new_slide():
    s = prs.slides.add_slide(BLANK)
    s.background.fill.solid()
    s.background.fill.fore_color.rgb = BG
    return s


def txbox(slide, left, top, width, height):
    box = slide.shapes.add_textbox(Inches(left), Inches(top), Inches(width), Inches(height))
    tf = box.text_frame
    tf.word_wrap = True
    return tf


def text(tf, run_text, size=16, color=CREAM, bold=False, font="Calibri", space_after=6,
         align=PP_ALIGN.LEFT, first=False, italic=False):
    p = tf.paragraphs[0] if first else tf.add_paragraph()
    p.alignment = align
    p.space_after = Pt(space_after)
    r = p.add_run()
    r.text = run_text
    r.font.size = Pt(size)
    r.font.bold = bold
    r.font.italic = italic
    r.font.color.rgb = color
    r.font.name = font
    return p


def header(slide, step, title, subtitle=None):
    tf = txbox(slide, 0.7, 0.45, 11.9, 1.3)
    if step:
        text(tf, step.upper(), size=11, color=EMBER, bold=True, first=True, space_after=4)
    text(tf, title, size=32, color=CREAM, bold=True, space_after=2)
    if subtitle:
        text(tf, subtitle, size=14, color=GRAY, space_after=0)
    line = slide.shapes.add_connector(MSO_CONNECTOR.STRAIGHT, Inches(0.7), Inches(1.95),
                                      Inches(12.6), Inches(1.95))
    line.line.color.rgb = RGBColor(0x33, 0x28, 0x28)
    line.line.width = Pt(1)


def footer(slide, idx, timing=""):
    tf = txbox(slide, 0.7, 6.95, 8, 0.35)
    text(tf, "KINETIC · Laborator 10 · Predarea proiectului", size=9, color=RGBColor(0x6B, 0x5E, 0x55),
         first=True, space_after=0)
    tf2 = txbox(slide, 10.2, 6.95, 2.4, 0.35)
    text(tf2, f"{timing}   {idx}", size=9, color=RGBColor(0x6B, 0x5E, 0x55),
         align=PP_ALIGN.RIGHT, first=True, space_after=0)


def bullets(slide, items, left=0.7, top=2.25, width=6.4, height=4.2, size=16, gap=10):
    tf = txbox(slide, left, top, width, height)
    first = True
    for it in items:
        if isinstance(it, tuple):
            head, body = it
            p = tf.paragraphs[0] if first else tf.add_paragraph()
            p.space_after = Pt(gap)
            r1 = p.add_run(); r1.text = "▪ "
            r1.font.color.rgb = EMBER; r1.font.size = Pt(size)
            r2 = p.add_run(); r2.text = head
            r2.font.bold = True; r2.font.size = Pt(size); r2.font.color.rgb = CREAM
            if body:
                r3 = p.add_run(); r3.text = "  " + body
                r3.font.size = Pt(size - 1); r3.font.color.rgb = GRAY
            first = False
        else:
            text(tf, "▪  " + it, size=size, color=CREAM, first=first, space_after=gap)
            first = False
    return tf


def table(slide, headers, rows, left=0.7, top=2.25, width=11.9, height=3.6,
          col_widths=None, font_size=11, header_size=11):
    shape = slide.shapes.add_table(len(rows) + 1, len(headers), Inches(left), Inches(top),
                                   Inches(width), Inches(height))
    tbl = shape.table
    if col_widths:
        for i, w in enumerate(col_widths):
            tbl.columns[i].width = Inches(w)
    for j, h in enumerate(headers):
        cell = tbl.cell(0, j)
        cell.fill.solid()
        cell.fill.fore_color.rgb = RGBColor(0x2A, 0x1C, 0x1E)
        cell.margin_left = Inches(0.08)
        cell.margin_right = Inches(0.08)
        tf = cell.text_frame
        tf.word_wrap = True
        p = tf.paragraphs[0]
        r = p.add_run(); r.text = h
        r.font.bold = True; r.font.size = Pt(header_size); r.font.color.rgb = GOLD
    for i, row in enumerate(rows, start=1):
        for j, val in enumerate(row):
            cell = tbl.cell(i, j)
            cell.fill.solid()
            cell.fill.fore_color.rgb = CARD if i % 2 else RGBColor(0x18, 0x12, 0x13)
            cell.margin_left = Inches(0.08)
            cell.margin_right = Inches(0.08)
            cell.margin_top = Inches(0.04)
            cell.margin_bottom = Inches(0.04)
            tf = cell.text_frame
            tf.word_wrap = True
            p = tf.paragraphs[0]
            r = p.add_run(); r.text = str(val)
            r.font.size = Pt(font_size); r.font.color.rgb = CREAM
    return tbl


def note(slide, txt):
    slide.notes_slide.notes_text_frame.text = txt


def box(slide, left, top, width, height, label, sub=None, fill=CARD, border=RGBColor(0x3A, 0x2B, 0x2C),
        label_size=13, sub_size=10, bold=True):
    sh = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(left), Inches(top),
                                Inches(width), Inches(height))
    sh.fill.solid(); sh.fill.fore_color.rgb = fill
    sh.line.color.rgb = border
    sh.line.width = Pt(1)
    tf = sh.text_frame
    tf.word_wrap = True
    tf.vertical_anchor = MSO_ANCHOR.MIDDLE
    tf.margin_left = Inches(0.06); tf.margin_right = Inches(0.06)
    p = tf.paragraphs[0]; p.alignment = PP_ALIGN.CENTER
    r = p.add_run(); r.text = label
    r.font.size = Pt(label_size); r.font.bold = bold; r.font.color.rgb = CREAM
    if sub:
        p2 = tf.add_paragraph(); p2.alignment = PP_ALIGN.CENTER
        r2 = p2.add_run(); r2.text = sub
        r2.font.size = Pt(sub_size); r2.font.color.rgb = GRAY
    return sh


def arrow(slide, x1, y1, x2, y2, color=EMBER):
    c = slide.shapes.add_connector(MSO_CONNECTOR.STRAIGHT, Inches(x1), Inches(y1),
                                   Inches(x2), Inches(y2))
    c.line.color.rgb = color
    c.line.width = Pt(1.75)
    try:
        ln = c.line._get_or_add_ln()
        tail = ln.makeelement(qn('a:tailEnd'), {'type': 'triangle', 'w': 'med', 'len': 'med'})
        ln.append(tail)
    except Exception:
        pass
    return c


def code_block(slide, left, top, width, height, lines, title=None, color=CREAM):
    if title:
        tf = txbox(slide, left, top - 0.32, width, 0.3)
        text(tf, title, size=10, color=GOLD, bold=True, first=True, space_after=0)
    sh = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(left), Inches(top),
                                Inches(width), Inches(height))
    sh.fill.solid(); sh.fill.fore_color.rgb = RGBColor(0x0B, 0x0B, 0x0B)
    sh.line.color.rgb = RGBColor(0x33, 0x28, 0x28)
    tf = sh.text_frame
    tf.word_wrap = True
    tf.vertical_anchor = MSO_ANCHOR.TOP
    tf.margin_left = Inches(0.1); tf.margin_top = Inches(0.12)
    for i, ln in enumerate(lines):
        p = tf.paragraphs[0] if i == 0 else tf.add_paragraph()
        p.alignment = PP_ALIGN.LEFT
        p.space_after = Pt(1)
        r = p.add_run(); r.text = ln
        r.font.size = Pt(9); r.font.name = "Consolas"; r.font.color.rgb = color


# ══════════════════════════════════════════════════════════════════
# 1. Copertă
# ══════════════════════════════════════════════════════════════════
s = new_slide()
bar = s.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(0), Inches(0), Inches(0.22), Inches(7.5))
bar.fill.solid(); bar.fill.fore_color.rgb = EMBER; bar.line.fill.background()

tf = txbox(s, 1.1, 1.5, 8.6, 0.5)
text(tf, "LABORATOR 10 · PREDAREA PROIECTULUI CĂTRE CLIENT", size=12, color=EMBER, bold=True, first=True)

tf = txbox(s, 1.1, 2.0, 9.0, 2.2)
text(tf, "KINETIC", size=84, color=CREAM, bold=True, first=True, space_after=0)
text(tf, "Antrenament, nutriție și comunitate într-o singură aplicație", size=22, color=GOLD)

tf = txbox(s, 1.1, 4.35, 9.0, 0.4)
text(tf, "Kotlin 2.0.21 · Jetpack Compose · Node.js + Express · PostgreSQL · Firebase · FastAPI",
     size=12, color=GRAY, first=True)

tf = txbox(s, 1.1, 5.25, 9.0, 1.2)
text(tf, "Hioara Daniel", size=18, color=CREAM, bold=True, first=True, space_after=2)
text(tf, "3 decembrie 2026  ·  8 minute prezentare + 2 minute întrebări", size=13, color=GRAY)
note(s, "Bună ziua. Predau KINETIC: aplicația pe care am construit-o în laboratoarele 1–9. "
        "Rulează pe telefon, are API propriu pe PostgreSQL și a trecut prin auditare și testare. "
        "Structura prezentării urmează cele 10 etape din fișă. (20 sec)")

# ══════════════════════════════════════════════════════════════════
# 2. Agenda
# ══════════════════════════════════════════════════════════════════
s = new_slide()
header(s, "Structura", "Ce arăt în 8 minute", "Fiecare etapă are o captură reală din laboratoarele 2–9")
rows = [
    ["1", "Produsul — problemă, utilizatori, funcționalități", "0:45"],
    ["2", "Arhitectura — app, API, baza de date, 3 decizii", "0:45"],
    ["3", "Frontend și adaptare — ecrane, flux, 360 / 768 dp", "1:30"],
    ["4", "Backend și conexiuni — o cerere cap-coadă", "1:00"],
    ["5", "Administrare — roluri, CRUD, acces refuzat", "1:00"],
    ["6", "Calitatea codului — două fișiere înainte / după", "0:45"],
    ["7", "Securitate — trei atacuri, înainte / după", "0:45"],
    ["8", "Testare — o comandă, o problemă găsită și corectată", "0:30"],
    ["9", "Producție — pornire de la zero după README", "0:45"],
    ["10", "Concluzii — ce am învățat, ce aș îmbunătăți", "0:15"],
]
table(s, ["#", "Etapă", "Timp"], rows, top=2.2, height=4.4, col_widths=[0.7, 8.6, 1.4], font_size=12)
footer(s, 2, "8:00")
note(s, "Îmi asum un ritm de 8 minute, cu două opriri de demo: aplicația pornită și o cerere din interfață. (15 sec)")

# ══════════════════════════════════════════════════════════════════
# 3. Etapa 1 — Produsul
# ══════════════════════════════════════════════════════════════════
s = new_slide()
header(s, "Etapa 1 / 10 — Produsul", "O problemă, patru utilizatori", "Dovadă: planul din Laboratorul 2")
bullets(s, [
    ("Problema: ", "antrenamentul e împrăștiat în 4–5 aplicații — plan, jurnal, nutriție, cardio, social."),
    ("Sportivul amator: ", "vrea să știe ce are de făcut azi și să logheze în 10 secunde, în sală."),
    ("Comunitatea: ", "prieteni, feed, leaderboard, badge-uri și streak-uri."),
    ("Premium: ", "funcții avansate prin abonament (RevenueCat) și deblocări prin reclame."),
    ("Administratorul: ", "gestionează utilizatorii și curăță conturile de test."),
], width=7.0, top=2.3, size=14, gap=12)
s.shapes.add_picture(os.path.join(IMG, "Laborator_6_Frontend_Z_to_A__img01.png"),
                     Inches(8.15), Inches(2.2), height=Inches(4.4))
footer(s, 3, "0:45")
note(s, "KINETIC rezolvă o problemă simplă: nu vreau cinci aplicații ca să mă antrenez. "
        "Patru tipuri de utilizatori, patru seturi de funcții. Captura din dreapta e dashboard-ul real. "
        "Aici arăt pe telefon planul săptămânal. (35 sec)")

# ══════════════════════════════════════════════════════════════════
# 4. Etapa 1 — Must / Should / Could
# ══════════════════════════════════════════════════════════════════
s = new_slide()
header(s, "Etapa 1 / 10 — Funcționalități alese", "Must / Should / Could", "Prioritizarea din Laboratorul 2, livrată în laboratoarele 4–7")
rows = [
    ["MUST (livrat 100%)", "SHOULD (livrat)", "COULD (livrat parțial)"],
    ["Autentificare Google / Facebook / email", "AI Trainer conversațional", "Widget-uri Jetpack Glance"],
    ["Dashboard + plan săptămânal", "Feed social, prieteni, like/comentarii", "Abonamente RevenueCat"],
    ["Logare antrenament (seturi, reps, kg)", "Leaderboard, badge-uri, streak", "AdMob rewarded unlock"],
    ["Calculatoare 1RM și discuri", "Nutriție calculată din profil", "Export PDF / backup CSV"],
    ["GPS cardio + jurnal alimentar + barcode", "Tracking apă cu reminder", "Notificări push personalizate"],
]
table(s, rows[0], rows[1:], top=2.25, height=3.4, col_widths=[4.3, 3.8, 3.8], font_size=11)
tf = txbox(s, 0.7, 5.95, 11.9, 0.6)
text(tf, "Alegerea care a ținut proiectul livrabil: nucleul de antrenament a fost construit primul, "
         "funcțiile sociale și de monetizare au venit peste el, fără să blocheze demo-ul.",
     size=12, color=GOLD, italic=True, first=True)
footer(s, 4, "0:45")
note(s, "Must-have-urile sunt toate livrate și le arăt live. Should și Could sunt livrate în proporție mare — "
        "nu promit ce nu am. (30 sec)")

# ══════════════════════════════════════════════════════════════════
# 5. Etapa 2 — Arhitectura
# ══════════════════════════════════════════════════════════════════
s = new_slide()
header(s, "Etapa 2 / 10 — Arhitectura", "Front – back – bază de date", "Dovadă: diagrama ER (Lab 3) și contractul API (Lab 7)")

box(s, 0.7, 2.35, 3.0, 1.15, "Aplicația Android", "Compose · Room · WorkManager")
box(s, 5.0, 2.35, 3.4, 1.15, "API Express", "rute · validare · auth · rate limit")
box(s, 9.9, 2.35, 2.8, 1.15, "PostgreSQL", "17 tabele · migrații")
box(s, 0.7, 4.05, 3.0, 0.85, "Firebase Auth", "token de 1 h", fill=RGBColor(0x16, 0x14, 0x14))
box(s, 5.0, 4.05, 3.4, 0.85, "FastAPI (AI Trainer)", "Groq / Ollama, cache", fill=RGBColor(0x16, 0x14, 0x14))
box(s, 9.9, 4.05, 2.8, 0.85, "FCM", "notificări push", fill=RGBColor(0x16, 0x14, 0x14))

arrow(s, 3.7, 2.72, 5.0, 2.72)
arrow(s, 8.4, 2.72, 9.9, 2.72)
arrow(s, 2.2, 3.5, 2.2, 4.05, GOLD)
arrow(s, 6.7, 3.5, 6.7, 4.05, GOLD)
arrow(s, 8.4, 4.475, 9.9, 4.475, GOLD)

tf = txbox(s, 0.7, 5.15, 11.9, 1.6)
text(tf, "Trei decizii pe care le pot justifica:", size=13, color=GOLD, bold=True, first=True, space_after=4)
text(tf, "1.  Offline-first: Room local + sync pe UUID — aplicația funcționează în sală, fără semnal.", size=12, color=CREAM, space_after=2)
text(tf, "2.  API propriu pe PostgreSQL, nu direct Firestore: interogări relaționale (feed, leaderboard) și cost controlat.", size=12, color=CREAM, space_after=2)
text(tf, "3.  Firebase doar pentru identitate: nu stochez parole, iar serverul verifică tokenul la fiecare cerere.", size=12, color=CREAM)
footer(s, 5, "0:45")
note(s, "Aplicația vorbește cu API-ul meu; identitatea vine de la Firebase. Am ales Postgres pentru relații și "
        "pentru cost, și am păstrat offline-first pentru că în sală semnalul e slab. (40 sec)")

# ══════════════════════════════════════════════════════════════════
# 6. Etapa 2 — Baza de date
# ══════════════════════════════════════════════════════════════════
s = new_slide()
header(s, "Etapa 2 / 10 — Baza de date", "Entități și relații", "Dovadă: Laboratorul 3 → aplicat în PostgreSQL la Laboratorul 7")

box(s, 0.8, 2.35, 3.0, 1.5, "users", "id · name · email\nphotoUri · totalVolume\nworkoutCount")
box(s, 5.2, 2.35, 3.2, 1.5, "sync_antrenamente", "uuid · userId (FK)\ngrupaMusculara · data\ntotalWeight")
box(s, 5.2, 4.35, 3.2, 1.4, "sync_exercitii", "uuid · antrenamentUuid (FK)\nnumeExercitiu · kg · reps")
box(s, 9.6, 2.35, 3.0, 1.5, "friendships", "id · userId (FK)\nfriendId (FK) · status")
box(s, 9.6, 4.35, 3.0, 1.0, "users (perechi)", "N–N prin friendships")

arrow(s, 3.8, 2.9, 5.2, 2.9)
arrow(s, 6.8, 3.85, 6.8, 4.35)
arrow(s, 9.3, 3.85, 9.3, 4.35, GOLD)

tf = txbox(s, 0.8, 6.0, 11.9, 0.7)
text(tf, "users 1–N sync_antrenamente 1–N sync_exercitii  ·  users N–N users prin friendships (status pending / accepted)",
     size=12, color=GOLD, first=True)
footer(s, 6, "0:45")
note(s, "Schema din Laboratorul 3 a ajuns în producție: users, antrenamente, exerciții, prietenii. "
        "Cheile străine sunt reale, iar ștergerea unui cont curăță în cascadă tabelele sync_. (30 sec)")

# ══════════════════════════════════════════════════════════════════
# 7. Etapa 3 — Frontend
# ══════════════════════════════════════════════════════════════════
s = new_slide()
header(s, "Etapa 3 / 10 — Frontend și fluxul clientului", "Ecranele principale", "Dovadă: capturi reale (Lab 5–6), 360 dp și 768 dp (Lab 9)")

s.shapes.add_picture(os.path.join(IMG, "Laborator_6_Frontend_Z_to_A__img01.png"),
                     Inches(0.75), Inches(2.2), height=Inches(4.4))
s.shapes.add_picture(os.path.join(IMG, "Laborator_5_Interfata_Statica__img01.jpeg"),
                     Inches(3.0), Inches(2.2), height=Inches(4.4))

tf = txbox(s, 5.6, 2.25, 7.1, 4.4)
text(tf, "Fluxul clientului (Laboratorul 2):", size=13, color=GOLD, bold=True, first=True, space_after=6)
for i, step in enumerate([
    "Deschide aplicația → dashboard cu planul săptămânal",
    "Alege antrenamentul zilei → START WORKOUT",
    "Loghează seturi: kg, repetări, timer de pauză",
    "Salvează → volum total, PR-uri, streak",
    "Sincronizare în fundal către API și PostgreSQL",
], start=1):
    text(tf, f"{i}.  {step}", size=13, color=CREAM, space_after=6)
text(tf, "5 tab-uri · 11 limbi · temă light/dark · stări goale tratate",
     size=12, color=GRAY, space_after=0, italic=True)
footer(s, 7, "1:30")
note(s, "Aici e demo-ul principal: pornesc antrenamentul, loghez o serie și arăt volumul cum crește. "
        "Aplicația e în română, dar limba se schimbă din meniu. (60 sec)")

# ══════════════════════════════════════════════════════════════════
# 8. Etapa 3 — Adaptare
# ══════════════════════════════════════════════════════════════════
s = new_slide()
header(s, "Etapa 3 / 10 — Adaptare", "Două dimensiuni de ecran", "Telefon 360 dp și tabletă 768 dp (Laboratorul 9)")
rows = [
    ["Dimensiune", "Ce am verificat", "Rezultat"],
    ["360 dp (telefon)", "Bară de navigație, etichete lungi, atingeri 48 dp", "Se adaptează: geometria barei se calculează din lățimea reală"],
    ["768 dp (tabletă)", "Layout pe o coloană, lățimea cardurilor", "Problemă găsită: conținutul se întinde pe toată lățimea; corectat parțial (listă LazyColumn), recomandare max. 600 dp"],
    ["Rotire (landscape)", "Ecrane înalte (login, onboarding)", "Se rearanjează; conținutul înalt cere scroll"],
    ["Browsere / CORS / cookie-uri", "—", "N/A: aplicație nativă, token Bearer, fără cookie-uri"],
]
table(s, rows[0], rows[1:], top=2.2, height=3.5, col_widths=[2.6, 4.4, 4.9], font_size=11)
tf = txbox(s, 0.7, 5.95, 11.9, 0.7)
text(tf, "Capturile la 360 / 768 px și timpul de pornire se măsoară pe emulator: `adb shell am start -W` — "
         "procedura e scrisă în raportul de testare, secțiunea C.",
     size=11, color=GRAY, italic=True, first=True)
footer(s, 8, "1:30")
note(s, "Aplicația e gândită pentru telefon. Pe tabletă am găsit o problemă reală de lățime și am corectat-o "
        "parțial. Nu invent valori pentru ce nu am măsurat pe emulator. (30 sec)")

# ══════════════════════════════════════════════════════════════════
# 9. Etapa 4 — Backend și conexiuni
# ══════════════════════════════════════════════════════════════════
s = new_slide()
header(s, "Etapa 4 / 10 — Backend și conexiuni", "O cerere, cap-coadă", "Dovadă: GET /health și GET /badges (Lab 7), contractul API")

box(s, 0.7, 2.3, 2.5, 0.95, "UI: START WORKOUT", "Compose", label_size=11)
box(s, 3.7, 2.3, 2.5, 0.95, "POST /workouts/log", "Bearer token", label_size=11)
box(s, 6.7, 2.3, 2.4, 0.95, "verifyToken", "uid din token", label_size=11)
box(s, 9.6, 2.3, 3.0, 0.95, "INSERT sync_*", "ON CONFLICT UPDATE", label_size=11)
arrow(s, 3.2, 2.77, 3.7, 2.77)
arrow(s, 6.2, 2.77, 6.7, 2.77)
arrow(s, 9.1, 2.77, 9.6, 2.77)

rows = [
    ["Metodă", "Endpoint", "Rol", "Răspuns"],
    ["GET", "/health", "public", "200 {status: healthy}"],
    ["GET", "/users/:id", "client autentificat", "200 profil / 404"],
    ["POST", "/workouts/log", "client autentificat", "200 + badge-uri acordate"],
    ["GET", "/sync/sync_antrenamente/:userId", "proprietar", "200 listă / 403"],
    ["POST", "/sync/:table/bulk", "proprietar", "200 upsert în masă"],
    ["GET", "/leaderboard", "public", "200 clasament"],
]
table(s, rows[0], rows[1:], left=0.7, top=3.55, width=8.3, height=3.0,
      col_widths=[1.0, 3.3, 2.0, 2.0], font_size=10)
s.shapes.add_picture(os.path.join(IMG, "Laborator_7_Backend__img02.jpg"),
                     Inches(9.3), Inches(3.55), height=Inches(2.0))
tf = txbox(s, 9.3, 5.7, 3.4, 0.8)
text(tf, "GET /badges — date reale din PostgreSQL, nu mock (captură Lab 7).", size=9, color=GRAY, first=True)
footer(s, 9, "1:00")
note(s, "Arăt cererea din aplicație: tokenul e verificat, userId-ul vine din token, nu din body. "
        "Răspunsul se vede în tabela sync_antrenamente. (45 sec)")

# ══════════════════════════════════════════════════════════════════
# 10. Etapa 5 — Administrare
# ══════════════════════════════════════════════════════════════════
s = new_slide()
header(s, "Etapa 5 / 10 — Administrare", "Roluri și operații de admin", "Dovadă: testarea de admin din Laboratorul 9")

bullets(s, [
    ("Rolul: ", "admin definit prin lista de emailuri (AdminManager); restul utilizatorilor nu văd intrarea „Admin”."),
    ("CRUD: ", "listă utilizatori, căutare după nume/email, editare cu validare, ștergere cu confirmare."),
    ("Utilizator simplu: ", "ruta de admin nu apare în meniu; API-ul răspunde 401 fără token și 403 pentru datele altui cont."),
    ("Ce am reparat în Lab 9: ", "panoul exista, dar era inaccesibil; butonul „Editează” era mort; lista nu avea căutare."),
], width=7.2, top=2.3, size=13.5, gap=12)

box(s, 8.3, 2.35, 4.2, 1.0, "401 — fără token", "„Authentication required”", label_size=12)
box(s, 8.3, 3.55, 4.2, 1.0, "403 — rol greșit", "„Forbidden: not your data”", label_size=12)
box(s, 8.3, 4.75, 4.2, 1.1, "200 — admin", "operația se aplică", label_size=12,
    border=RGBColor(0x2E, 0x6B, 0x33))
tf = txbox(s, 8.3, 6.0, 4.2, 0.6)
text(tf, "Aceleași coduri sunt acoperite de teste automate.", size=10, color=GRAY, first=True)
footer(s, 10, "1:00")
note(s, "Aici arăt pe telefon: cont de admin vede „Admin” în meniu, cont normal nu. "
        "În Postman arăt 403 când cer datele altui utilizator. (45 sec)")

# ══════════════════════════════════════════════════════════════════
# 11. Etapa 6 — Calitatea codului
# ══════════════════════════════════════════════════════════════════
s = new_slide()
header(s, "Etapa 6 / 10 — Calitatea codului", "Două fișiere, înainte și după", "Dovadă: jurnalul de modificări din Laboratorul 8")

code_block(s, 0.7, 2.55, 6.0, 1.15, [
    "// înainte — web/js/main.js",
    'card.innerHTML = `<h3>${a.grupaMusculara}</h3>`;',
    'note.innerHTML = a.notes;',
], title="1. Escapare la afișare (XSS)")
code_block(s, 0.7, 4.2, 6.0, 1.15, [
    "// după — aceleași linii",
    'card.innerHTML = `<h3>${esc(a.grupaMusculara)}</h3>`;',
    'note.innerHTML = esc(a.notes);',
], title="", color=RGBColor(0x9E, 0xD6, 0xA0))

code_block(s, 7.0, 2.55, 5.6, 1.15, [
    "// înainte — GET /users/search",
    "const rows = await allRows('SELECT * FROM users ...');",
    "res.json(rows);   // includea fcmToken",
], title="2. Proiecție pe câmpuri publice")
code_block(s, 7.0, 4.2, 5.6, 1.15, [
    "// după",
    "res.json(rows.map(u => ({ id, name, photoUri,",
    "        totalVolume, workoutCount })));",
], title="", color=RGBColor(0x9E, 0xD6, 0xA0))

tf = txbox(s, 0.7, 6.1, 11.9, 0.6)
text(tf, "Jurnal Lab 8: 10 modificări — comentarii-marker eliminate, cod mort (`columns`), dependența `uuid`, "
         "dump-uri JVM din rădăcină, `.env.example` rescris.",
     size=11, color=GRAY, first=True)
footer(s, 11, "0:45")
note(s, "Am ales două fișiere pe care le pot explica: unul de frontend, unul de backend. "
        "Diferența e mică în cod, mare în risc. (40 sec)")

# ══════════════════════════════════════════════════════════════════
# 12. Etapa 7 — Securitate
# ══════════════════════════════════════════════════════════════════
s = new_slide()
header(s, "Etapa 7 / 10 — Securitate", "Trei atacuri, înainte și după", "Dovadă: fișa de audit cu 27 de controale (Lab 8)")

rows = [
    ["Atac", "Înainte", "După"],
    ["XSS (`<img src=x onerror=alert(1)>` în ?id= și în note)", "Se executa în browser", "Se afișează ca text"],
    ["IDOR (cer datele altui cont)", "Căutarea întorcea rândul complet, inclusiv tokenul de push", "403 pe rutele de date; doar câmpuri publice"],
    ["Injecție SQL (`' OR '1'='1`)", "Neexploatabil: interogări parametrizate + sanitizare", "Neschimbat — verificat din nou"],
]
table(s, rows[0], rows[1:], top=2.2, height=2.6, col_widths=[4.5, 4.2, 3.2], font_size=10.5)

tf = txbox(s, 0.7, 5.0, 5.7, 1.7)
text(tf, "Audit: 27 de controale", size=12, color=GOLD, bold=True, first=True, space_after=3)
text(tf, "22 aplicate · 5 N/A cu motiv scris", size=11, color=CREAM, space_after=2)
text(tf, "N/A: CSRF (fără cookie), parole (Firebase), ZAP (neinstalat)", size=10, color=GRAY)

tf = txbox(s, 6.7, 5.0, 5.9, 1.7)
text(tf, "Dependențe (npm audit)", size=12, color=GOLD, bold=True, first=True, space_after=3)
text(tf, "Înainte: 1 critical · 5 high · 10 moderate", size=11, color=CREAM, space_after=2)
text(tf, "După: 0 critical · 0 high · 8 moderate (lanț Firebase, fără input)", size=11, color=GREEN)
footer(s, 12, "0:45")
note(s, "Nu spun că e perfect: 8 moderate rămân în lanțul Firebase. Dar cele 4 grave găsite au fost închise și știu de ce. (40 sec)")

# ══════════════════════════════════════════════════════════════════
# 13. Etapa 8 — Testare
# ══════════════════════════════════════════════════════════════════
s = new_slide()
header(s, "Etapa 8 / 10 — Testare", "O comandă, o problemă găsită", "Dovadă: fișa colegului-tester și raportul de testare (Lab 9)")

box(s, 0.7, 2.3, 3.6, 1.5, "15 / 15", "teste API — `npm test`", label_size=34, sub_size=11)
box(s, 4.6, 2.3, 3.6, 1.5, "61 / 61", "teste unitare Android", label_size=34, sub_size=11)
box(s, 8.5, 2.3, 3.9, 1.5, "1 bug intenționat", "regulă schimbată → test roșu", label_size=20, sub_size=11)

bullets(s, [
    ("Acoperire: ", "401 fără token, 403 rol greșit, 400 date invalide, caz bun, 404, trunchiere, antete."),
    ("Bugetul de timp: ", "15 teste în ~4 secunde, izolate de Postgres și Firebase."),
    ("Problema găsită și corectată: ", "suita Android nu compila (test apela o clasă ștearsă); panoul de admin era inaccesibil."),
    ("Fișa colegului: ", "6 sarcini — 3 de client, 3 de admin; toate trec după corecturi."),
], width=11.9, top=4.1, height=2.5, size=13, gap=8)
footer(s, 13, "0:30")
note(s, "Rulez `npm test` live. Rezultatul e 15 din 15. Bug-ul intenționat: schimb o regulă, testul pică, o readuc. (30 sec)")

# ══════════════════════════════════════════════════════════════════
# 14. Etapa 9 — Producție
# ══════════════════════════════════════════════════════════════════
s = new_slide()
header(s, "Etapa 9 / 10 — Producție", "Pornire de la zero, după README", "Dovadă: README, .env.example, migrații + seed, Docker")

code_block(s, 0.7, 2.3, 5.9, 1.95, [
    "git clone … && cd KINETIC",
    "cp backend/.env.example backend/.env   # completezi valorile",
    "docker compose up -d --build          # API + PostgreSQL",
    "cd backend && npm test                # 15 teste",
    "curl localhost:4242/health            # {\"status\":\"healthy\"}",
], title="Pornire (A)")

bullets(s, [
    ("Config: ", "totul din variabile de mediu; `.env` e gitignored, `.env.example` complet."),
    ("Baza: ", "migrații automate la pornire + seed de badge-uri."),
    ("Producție: ", "NODE_ENV=production, erori fără stack, headere de securitate."),
    ("Bonus B: ", "`docker compose up` ridică API + Postgres."),
], left=7.0, top=2.35, width=5.6, size=12.5, gap=10)

box(s, 7.0, 5.2, 5.6, 1.0, "Build Android", "./gradlew :app:assembleDebug → APK", label_size=13)
footer(s, 14, "0:45")
note(s, "Am pornit proiectul într-un folder curat, doar cu README. Nu am nevoie de secrete în arhivă. (35 sec)")

# ══════════════════════════════════════════════════════════════════
# 15. N/A
# ══════════════════════════════════════════════════════════════════
s = new_slide()
header(s, "N/A justificat", "Ce nu se aplică și de ce", "Cerință de transparență din fișă")
rows = [
    ["Element", "De ce este N/A"],
    ["Browsere (Chrome + al doilea)", "Aplicația este nativă Android; nu rulează în browser."],
    ["CORS", "Nu există browser care să facă cereri cross-origin către API; clientul e aplicația."],
    ["Cookie-uri / CSRF", "Autentificarea folosește token Bearer, nu sesiune cu cookie."],
    ["Lighthouse", "Nu se aplică unei aplicații native; echivalentul este timpul de pornire (`am start -W`)."],
    ["Parole hash-uite de mine", "Autentificarea este delegată Firebase Authentication, care hash-uiește credențialele."],
]
table(s, rows[0], rows[1:], top=2.3, height=3.4, col_widths=[4.6, 7.3], font_size=12)
footer(s, 15, "—")
note(s, "Prefer să spun clar ce nu se aplică, cu motiv, decât să pretind că am acoperit tot. (15 sec)")

# ══════════════════════════════════════════════════════════════════
# 16. Concluzii
# ══════════════════════════════════════════════════════════════════
s = new_slide()
header(s, "Etapa 10 / 10 — Concluzii", "Ce am învățat și ce aș îmbunătăți", "")
bullets(s, [
    ("Am învățat: ", "offline-first se proiectează de la prima migrație, nu se adaugă la final."),
    ("Am învățat: ", "un test care nu compilează e mai rău decât lipsa testului — pare acoperire, dar nu e."),
    ("Am învățat: ", "securitatea se verifică pe flux (token → proprietar → răspuns), nu doar pe rute."),
], width=6.4, top=2.3, size=13, gap=12)
bullets(s, [
    ("Aș îmbunătăți: ", "panoul de admin pe API real, nu pe date demo."),
    ("Aș îmbunătăți: ", "adaptarea pe tabletă (lățime maximă de conținut) și fontul mărit în bara de jos."),
    ("Aș îmbunătăți: ", "capturi la 360/768 px și timp de pornire măsurat în CI, la fiecare release."),
], left=7.0, top=2.3, width=5.6, size=13, gap=12)

tf = txbox(s, 0.7, 5.6, 11.9, 0.9)
text(tf, "„O aplicație de fitness care funcționează offline, se sincronizează singură și nu scurge datele altcuiva.”",
     size=14, color=GOLD, italic=True, first=True)
footer(s, 16, "0:15")
note(s, "Închei cu ce aș face mai departe. Mulțumesc — sunt gata pentru întrebări. (15 sec)")

# ══════════════════════════════════════════════════════════════════
# 17. Anexă — întrebări
# ══════════════════════════════════════════════════════════════════
s = new_slide()
header(s, "Anexă", "Întrebări probabile, răspunsuri scurte", "Pregătite pentru cele 2 minute de întrebări")

qa = [
    ("401 vs 403?", "401 = nu știu cine ești (lipsește tokenul). 403 = știu cine ești, dar nu ai voie (ceri datele altui cont)."),
    ("De ce migrații, nu ALTER manual?", "Migrațiile sunt în repository, se rulează pe o bază goală și dau același rezultat pe orice mediu."),
    ("Unde stă tokenul pe telefon?", "În memoria Firebase, reîmprospătat automat; cheia locală a utilizatorului e criptată AES-GCM cu cheie din Android Keystore."),
    ("De ce validez și pe server?", "Clientul poate fi modificat; serverul e singura graniță de încredere."),
]
tf = txbox(s, 0.7, 2.3, 11.9, 4.4)
first = True
for q, a in qa:
    p = tf.paragraphs[0] if first else tf.add_paragraph()
    p.space_after = Pt(4)
    r = p.add_run(); r.text = q
    r.font.bold = True; r.font.size = Pt(14); r.font.color.rgb = GOLD
    p2 = tf.add_paragraph(); p2.space_after = Pt(14)
    r2 = p2.add_run(); r2.text = a
    r2.font.size = Pt(12); r2.font.color.rgb = CREAM
    first = False
footer(s, 17, "—")
note(s, "Nu citesc slide-ul; îl folosesc doar dacă întrebarea apare.")

os.makedirs(os.path.dirname(OUT), exist_ok=True)
prs.save(OUT)
print("Scris:", OUT, "| slide-uri:", len(prs.slides))

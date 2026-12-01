# Starea designului KINETIC

Ultima actualizare: 23 octombrie 2026. Document ținut pentru continuitate între sesiuni —
conține valorile de design, ce s-a livrat și ce a rămas.

## Valorile sistemului (sursa de adevăr: `ui/theme/`)

| Element | Dark | Light |
|---|---|---|
| Fundal | `#121212` | `#F8F5F0` |
| Card | `#1B1B1B` (alb 4%) | `#FFFFFF` |
| Suprafață | `#232323` (alb 8%) | `#FFFFFF` |
| Accent | `#EC0123` | `#C0112B` (desaturat 15%, întunecat 12%) |
| Avertisment | `#F5A623` | `#B26A00` |
| „Live" | `#2DD4A0` | `#1B8F6B` |
| Text | `#F2F1EF` | `#131110` |

- Text: 100 / 62 / 34 / 18% opacitate
- Hairline: alb 10% (dark) / negru 10% (light)
- Raze: 4 (chip) / 10 (card) / 14 (sheet) — nimic altceva
- Margini: 20dp lateral, 20dp sus / 16dp jos la carduri (padding optic)
- Fonturi: **Encode Sans Semi Expanded** (display, tracking −2%), **General Sans** (text),
  **JetBrains Mono** (date, tabular)
- Mișcare: un singur moment orchestrat per ecran, 520ms, `cubic-bezier(.16, 1, .3, 1)`;
  restul 120ms. Stagger 80ms pe liste.

Fișiere: `ui/theme/Tokens.kt` (nou, definește totul), `AppPalette.kt` (proiecție),
`Theme.kt` (Material), `Color.kt` (constante istorice, parțial neutralizate).

## Mockup de referință

`mockups/home_acasa.html` — pagină Acasă completă, fonturi încorporate base64, comutator
light/dark, demo pentru ceremonia de PR și empty state. Se deschide direct în browser.
Preview-uri PNG în `mockups/preview*.png` (pot fi regenerate cu `build_mockup.py`).

## Livrat și verificat pe telefon

- **Global**: fundal plat; paletă neutră moștenită de toate ecranele; bară de sus ancorată
  la stânga, cu iconiță proprie (două linii); bară de jos plată, cu 5 iconițe proprii
  desenate pe grid 24, stroke 1.5.
- **Home**: eyebrow + titlu display; săptămână ca tabel cu hairline; inel de activitate
  monocrom (roșu pe seria principală, două trepte de gri); macros cu cifra în display;
  buton de antrenament în accent; card de provocare cu cadran 60 gradații și `4 / 50`.
- **Statistici**: antete de secțiune cu hairline și aer; selector 7D/30D/ALL ca text;
  DURATION cu trei valori pe un rând despărțite de hairline verticale; ACTIVITY ca rânduri
  cu bară de 2dp; VOLUME monocrom cu opacitate pe rang; EXERCISES ca rânduri cu hairline;
  PBS ca tabel, fără trofee aurii.
- **Hydro**: antet nou (eyebrow cu data + titlu display 26 Medium).

## Instalat, dar neconfirmat vizual

- Inelul hidric: tub 24px → arc 3dp, cadran 232dp → 210dp.
- Legenda radarului fără valorile `kg · %` (rămâne bulină + nume).

## Rămas de făcut

**Hydro**
1. Cadran: gradații + cifră display 44 + unitate la 40%.
2. Pastila „0%" (duplicat al cifrei) — de mutat sub cifră sau eliminat.
3. „HYDRATION STAGE: LOW" — roșu centrat → rând cu punct ambră, aliniat stânga.
4. Albastrul din istoricul săptămânal → o singură decizie (neutru sau accent).
5. Auriul din „AI Insight" și „System Kinetic" → neutru (decor, nu date).
6. „NEXT GLASS" — card cu pastilă „250 ML" → rând cu hairline.
7. QUICK REFUEL — ilustrații 3D albastre → glife monoline.

**Statistici**
8. Duplicatul `Gat & Trapezi` (0 kg, a doua cheie în DB) — filtru de afișare în
   `StatsScreen` la construcția `muscleUi`.
9. Punctele de 0 kg din radar (stau în centru la opacitate plină).

**Restul aplicației**
10. Food Journal, Profil, Drawer — rânduri în loc de carduri, emoji scoase, titluri
    adoptate din `SectionTitle`.

## Capcane întâlnite (de evitat la reluare)

- `appPalette` are câmpurile `bg, sf, cr, card, bd, tp, ts, tt, ac, acg, acs, gn, gns,
  am, ams, bl, bls, pu, pus, rs, rss` — **nu** are `s1/s2/s3` (acelea sunt în `Kinetic.colors`).
- `PersonalBestUi` **nu** are câmpul `isNew`; culoarea se decidea la construcție.
- `StatsScreen.kt` și `WaterTrackingScreen.kt` sunt **LF**; `DashboardScreen.kt`,
  `MainActivity.kt`, `LanguageManager.kt` sunt **CRLF** — editările trebuie să respecte asta.
- Aplicația repornește pe tab-ul FEED; un tap pe STATS/HYDRO imediat după `am start` se
  pierde. Așteaptă 10–12s și apasă de două ori.
- `drawBehind`, `Size`, `Offset` trebuie importate explicit înainte de a fi folosite.
- Aurii istorice: `TanGold` (`#C4A882` → neutralizat la `#B8B3AA`), `BestSetGold`
  (`#FFD700` → `#F2F1EF`), `TanGoldDial`, `GoldPR`, `BadgeTierGold` — verificate pe rând.

## Stare HYDRO (23 oct, după ultimele valuri)

Verificat pe telefon: antet nou (eyebrow „FRIDAY, 23 OCTOBER" + titlu display 26 Medium);
cadran subțire 3dp la 210dp cu cifră display 44 + „/ 2.600 ML" în mono; pastila „0%"
ștearsă; rândul de stare aliniat stânga cu punct ambră („HYDRATION STAGE: LOW").

Următorul pas — cardul NEXT GLASS, în `WaterTrackingScreen.kt` liniile 405–432:
container `Box` (de la ~405) cu iconiță `NotificationsActive` tint Ember în cerc, `Column`
cu `MicroLabel(strings.waterNextGlass, color = #FFB4A2)` + `Text("≈ $nextGlassMin min",
Encode SemiBold 15, Cream)`, și `StatusChip("250 ml", accent = Ember, filled = true,
leadingDot = false)`. Se transformă în rând: etichetă stânga, `250 ml · ≈ N min` în mono
dreapta, hairline dedesubt; fără cerc colorat, fără pastilă.

Restul pe HYDRO: QUICK REFUEL (ilustrații 3D albastre + card vișiniu cu X), albastrul
„AquaTier" din istoricul săptămânal, auriul din „AI Insight" și „System Kinetic"
(`TanGoldDial`), și `stageAccent` care azi comută între `AquaTier` / `TanGoldDial` / `Ember`.

## Arhivă capturi (consemnat înainte de ștergerea din conversație)

Fiecare intrare = ce se vedea în captura respectivă, ca să poată fi reconstruită verbal.

**mockups/preview.png · preview_bottom.png · preview_light.png** — mockup-ul paginii Acasă:
antet KINETIC ancorat stânga, cu iconiță de meniu desenată din două linii inegale;
eyebrow „MIERCURI · 23 OCT" + titlu display; week strip ca tabel cu hairline și litere mono;
card greu cu cadran de 60 gradații, `4 / 50`, arc accent 3dp; status ambră „Ritm lent" +
„46 rămase"; chip „EȘTI ÎN PROVOCARE" cu punct; CTA roșu solid „Numără repetițiile";
clasament cu `№ 1…№ 5` în mono (Ana M. 41, Radu P. 32, Ioana D. 23, Dan 20, Mara T. 12) și
bare de 3dp; rânduri de date „PAȘI 6.240 / 7.000" și „CALORII 1.840 / 2.400" cu bară de 2dp;
empty state ca slot cu contur punctat care respiră; nav plat cu 5 iconițe proprii, „ACASĂ"
activ. Light: fundal crem `#F8F5F0`, card alb, accent `#C0112B`. Sursa: `mockups/home_acasa.html`.

**k2.png** — ecran complet negru: splash/Welcome cu SurfaceView Filament (helix 3D);
`adb screencap` nu poate captura suprafața, deci apare neagră. Nu e un bug.

**k4.png** — Food Journal: tab-uri segmentate Journal / Recipes / Metabolic (Journal activ,
roșu); card „DAILY INTAKE" cu `0 KCAL`, „3250 remaining", „0% REACHED"; patru rânduri macro
cu tile-uri colorate: Calories 0/3250, Protein 0/142, Carbs 0/493, Fat 0/79, fiecare cu bară
subțire; două butoane albe „Scan barcode" și „Add"; buton roșu „Scan food with AI".

**k5.png** — Home (stare veche): antet KINETIC + dot verde; „GOOD" roșu + „HIOARA DANIEL"
majuscule pe două rânduri; avatar dreapta; week strip card cu Mon 19 → Sun 25, vineri 23
roșu pe fill vișiniu, puncte verzi pe zilele trecute; card activitate cu inel în patru culori
(roșu/verde/albastru/tan) și rândurile STEPS `1.033 / 7K` + „+ Goal", ACTIVE TIME `1 min / 90`,
CALORIES `41 / 500`; card „TODAY'S MACROS" cu `3250 KCAL` roșu, „0 / 3250 · remaining",
„+ Add to journal".

**k6.png** — Home jos: „HOW DO YOU FEEL?" cu patru fețe ilustrate (Exhausted gri, Tired violet,
Normal cyan selectat cu fill verde, Energic galben); card de sfat cu badge „Push It" portocaliu
și text despre ultimele 2 repetiții; card antrenament „MUSCLE MASS / Friday, 23 October" cu
fotografie, „14 exercises · ~42 min · 38 Sets" și buton alb „SEE TODAY'S EXERCISES".

**k7.png · k8.png** — Home derulat: capul cardului de provocare „⚡ CHALLENGE OF THE WEEK"
cu numărătoare inversă „2d 17:09:30" și buton de reset; „Pull-Ups" + „TEAM CHALLENGE";
cardurile „WEEKLY HISTORY 30 / Duration: 0 min" și „CURRENT STREAK 2 / Best Streak: 2 days"
cu fill vișiniu, calendar auriu și flacără roșie.

**p1.png · p2.png** — Home după paleta globală neutră: carduri `#1B1B1B` pe `#121212`,
week strip hairline cu colțuri drepte, `HIOARA DANIEL` la 26 Medium tracking −2%, inel de
activitate monocrom (roșu + două gri), macros cu cifra în display.

**p3.png · p4.png** — Home după ajustările de tipografie: `3250` alb în display (nu roșu mono);
inel monocrom confirmat; rândurile STEPS/ACTIVE TIME/CALORIES cu puncte gri.

**p5.png · p6.png · p7.png** — mood selector și cardul de sfat: fețele colorate păstrate,
selecția roșu accent (nu verde smarald); badge-urile de categorie unificate în roșu
(„Recovery", „Push It", „Energize", „Motivation"); încercarea de tint monocrom pe fețe a
produs patru discuri identice și a fost reversată.

**p8.png** — Home: butonul „SEE TODAY'S EXERCISES" roșu solid (fost alb), cardul de
antrenament cu imagine; deasupra, cardurile vișinii WEEKLY HISTORY / CURRENT STREAK rămase.

**s1.png · s2.png** — Statistici: selector 7D / 30D / ALL ca pastilă roșie (înainte de
conversia la text); card ACTIVITY cu trei inele (Current Streak roșu, Best Streak auriu,
Badges auriu); „THIS MONTH" cu calendar heatmap pe nuanțe de roșu și legendă Low→High;
MUSCLE GROUPS cu radar colorat pe nouă nuanțe și legendă „Back 124.7K kg · 56%" etc.;
DURATION cu `0 min` și trei mini-carduri AVERAGE / ACTIVE DAYS / DAYS.

**s4.png** — Statistici, partea de sus, înainte de conversia la text: pastilă roșie 7D /
30D / ALL; card DURATION cu `0 min`, „Longest session" și trei mini-carduri (0 AVERAGE,
5 ACTIVE DAYS, 0 DAYS), fiecare cu o bară colorată sus (roșu / auriu / albastru); ACTIVITY
cu trei inele — Current Streak **2** (roșu), Best Streak **2** (auriu), Badges **4** (auriu);
VOLUME cu rânduri pe grupe (Chest 90700 kg 41%, Neck & Traps 5000 kg 2%, Shoulders 0 kg,
**„Gat &amp; Trapezi" 0 kg**, Thighs 0 kg, Biceps 0 kg); „MOST TRAINED" apărea de două ori
(antet de secțiune + în interiorul cardului); numele „Alternate Lateral Pulld…" trunchiat.

**s3.png** — capturată, dar niciodată citită; nu conține fapte folosite în decizii.




- **Home/feed inițial** (`kinetic_flat.png`): fundal plat `#121212`; provocare 4/50 (8%),
  „Behind pace", „46 to go"; CTA gradient roșu→portocaliu „Count reps"; clasament cu
  medalii emoji — Ana M. 41, Radu P. 32, Ioana D. 23, Vlad S. 20, Mara T. 12.
- **Mockup** (`preview.png`, `preview_bottom.png`, `preview_light.png`): antet KINETIC
  stânga; eyebrow + titlu display; week strip tabel; card greu cu cadran 60 gradații și
  `4 / 50`; status ambră + „46 rămase"; CTA roșu solid; clasament `№ 1…5` cu bare 3dp;
  rânduri de date `6.240 / 7.000`; empty state ca slot punctat; nav plat. Light: crem,
  card alb, accent `#C0112B`. Sursa: `mockups/home_acasa.html`.
- **Splash** (`k2.png`): negru — SurfaceView Filament, necapturabil prin `screencap`.
- **Food Journal** (`k4.png`): tab-uri Journal / Recipes / Metabolic; card „DAILY INTAKE";
  ținte **3250 kcal, 142 g proteine, 493 g carbo, 79 g grăsimi**; butoane „Scan barcode",
  „Add", „Scan food with AI".
- **Home vechi** (`k5`–`k8`): „GOOD / HIOARA DANIEL" majuscule; week strip card cu vineri
  roșu; inel de activitate cu 4 culori (roșu/verde/albastru/tan); card macros **3250 kcal**;
  mood selector cu 4 fețe; card de sfat cu badge colorat; card antrenament cu buton alb
  „SEE TODAY'S EXERCISES".
- **După paleta globală** (`p1`–`p5`): carduri `#1B1B1B` pe `#121212`; text 100/62/34%;
  macros cu cifra albă în display; inel monocrom (roșu + două gri); week strip hairline;
  mood cu selecție roșie; badge de sfat roșu; buton antrenament roșu.
- **Mood / sfaturi / antrenament** (`p6`, `p7`): patru fețe ilustrate (gri, violet, cyan,
  galben) reparați după încercarea de tint monocrom — selecția e roșu accent, nu verde;
  badge de categorie roșu („Push It", „Energize", „Motivation"); cardul de antrenament are
  buton roșu solid „SEE TODAY'S EXERCISES" cu text alb; deasupra, cardurile „WEEKLY
  HISTORY" (30) și „CURRENT STREAK" (2) au fill vișiniu și iconițe colorate (calendar
  auriu, flacără roșie) — rămase neatinse.

- **HYDRO, stare finală verificată**: antet eyebrow + display; cadran 210dp cu arc 3dp și
  cifră display 44 („1.250 / 2.600 ML"); rând de stare cu punct ambră („MODERATE
  HYDRATION STAGE"); NEXT GLASS ca rând (clopoțel neutru, „≈ 22 min", „250 ml" mono),
  fără card și fără pastilă; arcul devine albastru (`AquaTier`) peste 70%.



Ecranele de dinainte de redesign, ca referință istorică:

- **Home/feed inițial**: provocare 4/50 (8%), „Behind pace", „46 to go", CTA gradient
  roșu→portocaliu „Count reps"; clasament cu medalii emoji: Ana M. 41, Radu P. 32,
  Ioana D. 23, Vlad S. 20, Mara T. 12; inel de activitate cu patru culori
  (roșu/verde/albastru/tan); card macros **3250 kcal**, „0 / 3250 · remaining".
- **Food Journal**: tab-uri Journal / Recipes / Metabolic; card „DAILY INTAKE" cu
  0 kcal din 3250; macro-uri **proteine 142 g, carbo 493 g, grăsimi 79 g**; butoane
  „Scan barcode", „Add", „Scan food with AI".
- **HYDRO inițial**: titlu „Daily / Hydration" pe două rânduri (W900, 22sp), pastilă roșie
  cu data, cadran 232dp cu tub de 24px, pastilă „0%" plutind dreapta, „HYDRATION STAGE:
  LOW" roșu centrat, card „NEXT GLASS ≈ 51 min" cu clopoțel în cerc roșu și pastilă
  „250 ML", „QUICK REFUEL" cu trei ilustrații 3D albastre (+250 pahar, +500 sticlă,
  +750 shaker) și un card vișiniu cu X.
- **Splash/Welcome**: suprafață SurfaceView (Filament, helix 3D) — nu poate fi capturată
  prin `adb screencap`, apare neagră.

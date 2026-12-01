# Muscle Recovery 3D

Înlocuiește cele două siluete 2D din ecranul de progres cu o singură figură 3D
low-poly, randată software în Compose. Nu se adaugă assets, biblioteci native
sau XML; mesh-ul este generat procedural la prima afișare.

## Fișiere

| Fișier | Rol |
| --- | --- |
| `MuscleGroup.kt` | enum-ul celor 13 grupe + maparea pe cheile existente de recuperare |
| `BodyAnatomy3DMesh.kt` | geometria procedurală; fiecare grupă = triunghiuri proprii |
| `BodyAnatomy3DRenderer.kt` | proiecție, iluminare, sortare pe adâncime, hit-test |
| `BodyAnatomy3D.kt` | composable: rotație automată, drag, revenire după 3 s, pauză pe lifecycle |
| `MainActivity.kt` | înlocuiește `BodyAnatomyMapSimple` cu `BodyAnatomy3D` (344 dp) |

## Maparea grupelor

Cheile de recuperare rămân cele existente din `DataProvider.grupeMusculare`;
nu s-a modificat Room, ViewModel-ul sau logica de antrenament. Sub-grupele
vizuale iau nivelul din cea mai specifică cheie disponibilă; spatele superior
ia maximul dintre lats și trapez, ca o cheie să nu o mascheze pe cealaltă.

| # | Grupă 3D | Mesh | Cheie (prioritate) | Test de colorare |
| --- | --- | --- | --- | --- |
| 1 | Piept | 2 plăci pectorale | `Piept` | ✅ |
| 2 | Umeri | 2 capace deltoid | `Umeri` | ✅ |
| 3 | Biceps | patch frontal braț | `Biceps` | ✅ |
| 4 | Triceps | patch dorsal braț | `Triceps` | ✅ |
| 5 | Antebraț | tub separat, sub cot | `Antebrate` | ✅ |
| 6 | Abdomen | 6 plăci (3×2) | `Abdomen` | ✅ |
| 7 | Oblici | 2 plăci laterale | `Oblici` → `Abdomen` | ✅ |
| 8 | Spate superior | lats + trapez | max(`Spate superior`, `Gat & Trapezi`, `Spate`) | ✅ |
| 9 | Spate inferior | 2 coloane erectori | `Spate inferior` → `Spate` | ✅ |
| 10 | Fesieri | 2 plăci pe pelvis | `Fese` | ✅ |
| 11 | Cvadricepși | patch frontal coapsă | `Cvadricepși` → `Picioare` | ✅ |
| 12 | Femurali | patch dorsal coapsă | `Femurali` → `Picioare` | ✅ |
| 13 | Gambe | tub separat, sub genunchi | `Gambe` | ✅ |

Testul `BodyAnatomy3DRendererTest.every muscle group changes color independently`
rulează pipeline-ul real de proiecție pentru fiecare grupă, la 0°, 90° și 180°,
și verifică faptul că modificarea nivelului unei singure grupe schimbă culoarea
randată. Toate cele 13 trec.

> Notă: proiectul nu avea un enum de grupe musculare — grupele erau string-uri
> în `DataProvider.grupeMusculare`. `MuscleGroup` este enum-ul unic introdus
> pentru maparea mușchi → mesh, cu cheile existente ca sursă de adevăr.
>
> `Picioare` și `Spate` sunt agregate: cvadricepșii/femuralii și, respectiv,
> spatele superior/inferior sunt obiecte separate, dar împart aceeași cheie
> până când apar chei granulare în date. Enum-ul le acceptă deja
> (`Cvadricepși`, `Femurali`, `Spate superior`, `Spate inferior`, `Oblici`)
> și le dă prioritate.

## Performanță și ciclu de viață

- 5.218 triunghiuri / 15.654 vertecși; un singur `Canvas.drawVertices` pe frame.
- Buget: `prepare()` măsurat pe JVM la **0,9–1,1 ms/frame** (420×860); pe telefon
  se adaugă draw-ul GPU, dar rămâne loc în bugetul de 16,6 ms.
- Fără alocări pe frame: array-uri reutilizate, sortare pe `LongArray` packed.
- Rotația se oprește când composable-ul iese din compoziție (LazyColumn) sau
  când aplicația primește `ON_STOP`.
- Fundal transparent; doar un halo și o umbră caldă sunt desenate sub figură.

## Verificare

- `:app:assembleDebug` — trece.
- `BodyAnatomy3DMeshTest` (5 teste) + `BodyAnatomy3DRendererTest` (4 teste) — trec.
- Suita completă are o singură eșec preexistent, dependent de limbă:
  `YearHeatmapTest.monthLabelsAppearExactlyTwelveTimes` așteaptă eticheta
  „Dec” în engleză, dar `LanguageManager` returnează „dec.” pe JVM-ul local.
  Nu are legătură cu anatomia 3D.
- Randare de referință: `mockups/muscle-recovery-3d-render.png`.
- Mockup interactiv: `mockups/muscle-recovery-3d.html`.

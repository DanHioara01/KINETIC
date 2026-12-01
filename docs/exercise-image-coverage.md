# Acoperire poze de exercitii (Today's Workout)

Generat cu `python tools/import_exercise_images.py --coverage`. Sursa de adevar pentru
selectie rămâne codul Kotlin (`FitnessAssistant` + `WorkoutCycleGenerator`); tabelul de mai
jos oglindeste aceeasi ordine (filtru echipament -> dedup pe nume normalizat -> fara
"Stretch" -> sortare pe prioritate + compuse -> primele 4).

- Profil: echipament `home_dumbbells`, gen `male`, rotatie PPL pe zilele de antrenament.
- Poze locale: 26 exercitii in `ExerciseImages.images`.
- Intinderile (warm-up = prima grupa a zilei, cool-down = ultima) se rotesc cu ziua din ciclu.

## PUSH

| Grupa | Exercitii selectate (max 4) | Poza |
|---|---|---|
| Piept (`chest`) | **Band Bench Press**<br>**Band One Arm Twisting Chest Press**<br>Dumbbell Bench Press<br>Dumbbell Decline Bench Press | da, da, nu, nu |
| Umeri (`shoulders`) | Band Shoulder Press<br>Band Standing Rear Delt Row<br>Band Twisting Overhead Press<br>Dumbbell One Arm Shoulder Press | nu, nu, nu, nu |
| Triceps (`triceps`) | Dumbbell Forward Lunge Triceps Extension<br>Dumbbell Neutral Grip Bench Press<br>Dumbbell Palms In Incline Bench Press<br>Dumbbell Twisting Bench Press | nu, nu, nu, nu |

## PULL

| Grupa | Exercitii selectate (max 4) | Poza |
|---|---|---|
| Spate (`back`) | **Band One Arm Standing Low Row**<br>**Band One Arm Twisting Seated Row**<br>**Bodyweight Squatting Row**<br>Bodyweight Standing Close-grip One Arm Row | da, da, da, nu |
| Biceps (`biceps`) | **Biceps Narrow Pull-ups**<br>**Dumbbell Bicep Curl Lunge With Bowling Motion**<br>Dumbbell Biceps Curl Squat<br>Dumbbell Lunge With Bicep Curl | da, da, nu, nu |
| Antebrate (`forearms`) | Band Reverse Wrist Curl<br>**Band Wrist Curl**<br>Dumbbell Finger Curls<br>Dumbbell Lying Pronation | nu, da, nu, nu |

## LEGS

| Grupa | Exercitii selectate (max 4) | Poza |
|---|---|---|
| Picioare (`legs`) | **Band One Arm Single Leg Split Squat**<br>**Band Single Leg Split Squat**<br>**Dumbbell Goblet Squat**<br>**Dumbbell Single Leg Split Squat** | da, da, da, da |
| Fese (`glutes`) | **Band Squat**<br>**Band Squat Row**<br>**Bodyweight Drop Jump Squat**<br>**Curtsey Squat** | da, da, da, da |
| Gambe (`calves`) | **Dumbbell Seated Calf Raise**<br>**Dumbbell Seated One Leg Calf Raise**<br>Dumbbell Seated One Leg Calf Raise - Hammer Grip<br>Dumbbell Seated One Leg Calf Raise - Palm Up | da, da, nu, nu |

## Intinderi care pot aparea

- **PUSH**: warm-up Piept (2 opțiuni), cool-down Triceps (2 opțiuni)
- **PULL**: warm-up Spate (7 opțiuni), cool-down Antebrate (1 opțiuni)
- **LEGS**: warm-up Picioare (7 opțiuni), cool-down Gambe (5 opțiuni)

## Poze importate care nu apar la acest profil

- Assisted Chest Dip (kneeling)
- Assisted Wide-grip Chest Dip (kneeling)
- Barbell Palms Down Wrist Curl Over A Bench
- Biceps Pull-up
- Cable Squatting Curl
- Dumbbell Incline Biceps Curl
- Kettlebell Alternating Hang Clean

## Rezumat

| Categorie | Total | Cu poza | Fara poza |
|---|---|---|---|
| Exercitii selectate in plan | 36 | 18 | 18 |
| Intinderi care pot aparea | 24 | 1 | 23 |

### Lista de generat: exercitii fara poza (18)

- Dumbbell Bench Press
- Dumbbell Decline Bench Press
- Band Shoulder Press
- Band Standing Rear Delt Row
- Band Twisting Overhead Press
- Dumbbell One Arm Shoulder Press
- Dumbbell Forward Lunge Triceps Extension
- Dumbbell Neutral Grip Bench Press
- Dumbbell Palms In Incline Bench Press
- Dumbbell Twisting Bench Press
- Bodyweight Standing Close-grip One Arm Row
- Dumbbell Biceps Curl Squat
- Dumbbell Lunge With Bicep Curl
- Band Reverse Wrist Curl
- Dumbbell Finger Curls
- Dumbbell Lying Pronation
- Dumbbell Seated One Leg Calf Raise - Hammer Grip
- Dumbbell Seated One Leg Calf Raise - Palm Up

### Intinderi fara poza (23)

- All Fours Squad Stretch
- Back Pec Stretch
- Calf Push Stretch With Hands Against Wall
- Calf Stretch With Hands Against Wall
- Chair Leg Extended Stretch
- Chest And Front Of Shoulder Stretch
- Circles Knee Stretch
- Dynamic Chest Stretch (male)
- Hamstring Stretch
- Kneeling Lat Stretch
- Leg Up Hamstring Stretch
- Lying (side) Quads Stretch
- Overhead Triceps Stretch
- Runners Stretch
- Seated Calf Stretch (male)
- Seated Lower Back Stretch
- Side Lying Floor Stretch
- Side Wrist Pull Stretch
- Spine Stretch
- Standing Calves Calf Stretch
- Standing Lateral Stretch
- Triceps Stretch
- World Greatest Stretch

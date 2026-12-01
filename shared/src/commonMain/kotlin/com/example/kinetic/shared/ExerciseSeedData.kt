package com.example.kinetic.shared

/**
 * Seed de exerciții (stil Hevy/Lyfta) + generarea unui antrenament.
 *
 * REGULA PRINCIPALA: un exercitiu = o miscare distincta. NU exista variante ale
 * aceleiasi miscari (inclinare, priza, bara vs. gantere, pauza). Diferentele de
 * volum se obtin din mai multe serii cu greutati/rep diferite, nu din exercitii noi.
 *
 * Exceptie unica: contrapartida de echipament ceruta de regula de acoperire
 * (ex. Barbell Squat <-> Bodyweight Squat, Overhead Press <-> Pike Push-Up).
 *
 * Buckets de echipament OMISE unde nu sunt fezabil anatomic fara a duplica o miscare
 * (documentat mai jos, per grupa):
 *  - Lower Back: DUMBBELL / RESISTANCE_BAND (ar duplica hinge-ul sau extensia)
 *  - Biceps:     BARBELL / MACHINE / CABLE (curl cu bara/cablu = aceeasi miscare)
 *  - Forearms:   BARBELL / MACHINE / CABLE (wrist curl cu bara = aceeasi miscare)
 *  - Calves:     DUMBBELL / RESISTANCE_BAND (ridicari cu gantere = aceeasi miscare)
 *  - Traps:      DUMBBELL / RESISTANCE_BAND (shrug cu gantere = aceeasi miscare)
 *
 * NOTE DE UNITATI: pentru Dead Hang si Plank, repRange = secunde; pentru
 * Farmer's Walk = metri; pentru Banded Lateral Walk = repetari pe picior;
 * pentru Dumbbell Lunge = repetari pe picior.
 */

/** Tipurile de echipament acceptate de seed (enum din spec). */
val SEED_EQUIPMENT_ALL = listOf(
    "BARBELL", "DUMBBELL", "MACHINE", "CABLE", "BODYWEIGHT", "RESISTANCE_BAND", "KETTLEBELL"
)

const val TYPE_COMPOUND = "COMPOUND"
const val TYPE_ISOLATION = "ISOLATION"

/** Cele 13 grupe musculare ale seed-ului (ordine stabila). */
val SEED_MUSCLE_GROUPS = listOf(
    "Chest", "Back", "Lower Back", "Shoulders", "Biceps", "Triceps", "Forearms",
    "Abs", "Quads", "Hamstrings", "Glutes", "Calves", "Traps"
)

data class ExerciseSeed(
    val id: String,                  // slug unic, ex. "barbell_bench_press"
    val name: String,                // nume in engleza
    val nameRo: String,              // nume in romana (cu diacritice)
    val primaryMuscle: String,       // una din cele 13 grupe
    val secondaryMuscles: List<String>,
    val equipment: String,           // un singur element din SEED_EQUIPMENT_ALL
    val type: String,                // COMPOUND sau ISOLATION
    val defaultSets: Int,
    val repRangeMin: Int,
    val repRangeMax: Int,
    val restSeconds: Int,
    val instructions: List<String>,  // 3-4 pasi scurti de executie (engleza)
    val tips: String                 // o singura propozitie despre greseala frecventa
)

/** Seria goala — greutatea si repetarile le introduce utilizatorul. */
data class WorkoutSet(val weightKg: Double? = null, val reps: Int? = null)

data class WorkoutExercise(
    val id: String,
    val name: String,
    val nameRo: String,
    val primaryMuscle: String,
    val secondaryMuscles: List<String>,
    val equipment: String,
    val type: String,
    val repRangeMin: Int,
    val repRangeMax: Int,
    val restSeconds: Int,
    val instructions: List<String>,
    val tips: String,
    val sets: List<WorkoutSet>
)

val exerciseSeedList: List<ExerciseSeed> = listOf(

    // ── Chest ────────────────────────────────────────────────────────────────
    ExerciseSeed(
        id = "barbell_bench_press",
        name = "Barbell Bench Press",
        nameRo = "Presa cu bara (bench press)",
        primaryMuscle = "Chest",
        secondaryMuscles = listOf("Triceps", "Shoulders"),
        equipment = "BARBELL",
        type = TYPE_COMPOUND,
        defaultSets = 4, repRangeMin = 5, repRangeMax = 10, restSeconds = 150,
        instructions = listOf(
            "Lie on the bench with the eyes under the bar and the feet planted.",
            "Grip slightly wider than shoulder width and pull the shoulder blades together.",
            "Lower the bar to mid-chest with the elbows at about 45 degrees.",
            "Press back up to lockout without shrugging the shoulders."
        ),
        tips = "Flaring the elbows to 90 degrees shifts the stress onto the shoulder joint."
    ),
    ExerciseSeed(
        id = "push_up",
        name = "Push-Up",
        nameRo = "Flotari",
        primaryMuscle = "Chest",
        secondaryMuscles = listOf("Triceps", "Shoulders", "Abs"),
        equipment = "BODYWEIGHT",
        type = TYPE_COMPOUND,
        defaultSets = 3, repRangeMin = 8, repRangeMax = 20, restSeconds = 90,
        instructions = listOf(
            "Place the hands slightly wider than shoulder width, body in one straight line.",
            "Lower until the chest is a fist above the floor, elbows at 45 degrees.",
            "Keep the core and glutes braced so the hips do not sag.",
            "Push back up to full arm lockout."
        ),
        tips = "Sagging hips turn the push-up into a lower-back exercise; squeeze the glutes."
    ),
    ExerciseSeed(
        id = "dumbbell_fly",
        name = "Dumbbell Fly",
        nameRo = "Fluturari cu gantere",
        primaryMuscle = "Chest",
        secondaryMuscles = listOf("Shoulders"),
        equipment = "DUMBBELL",
        type = TYPE_ISOLATION,
        defaultSets = 3, repRangeMin = 10, repRangeMax = 15, restSeconds = 75,
        instructions = listOf(
            "Lie on a flat bench holding the dumbbells over the chest with a soft elbow.",
            "Open the arms wide until the elbows are level with the torso.",
            "Feel the chest stretch, then bring the dumbbells back together in an arc.",
            "Keep the wrists locked and the lowering phase slow."
        ),
        tips = "Do not turn the fly into a press by bending the elbows; keep the arc constant."
    ),
    ExerciseSeed(
        id = "chest_dip",
        name = "Chest Dip",
        nameRo = "Dips la paralele",
        primaryMuscle = "Chest",
        secondaryMuscles = listOf("Triceps", "Shoulders"),
        equipment = "BODYWEIGHT",
        type = TYPE_COMPOUND,
        defaultSets = 3, repRangeMin = 6, repRangeMax = 15, restSeconds = 120,
        instructions = listOf(
            "Support yourself on the parallel bars and lean the torso forward about 30 degrees.",
            "Lower until the elbows reach roughly 90 degrees, keeping the lean.",
            "Keep the shoulders down, away from the ears, the whole set.",
            "Press back up without locking the elbows hard."
        ),
        tips = "An upright torso shifts the work to the triceps; keep the forward lean for chest."
    ),

    // ── Back (lats + mid-back) ───────────────────────────────────────────────
    ExerciseSeed(
        id = "pull_up",
        name = "Pull-Up",
        nameRo = "Tractiuni la bara",
        primaryMuscle = "Back",
        secondaryMuscles = listOf("Biceps", "Forearms"),
        equipment = "BODYWEIGHT",
        type = TYPE_COMPOUND,
        defaultSets = 3, repRangeMin = 5, repRangeMax = 12, restSeconds = 150,
        instructions = listOf(
            "Grab the bar with palms facing away, hands slightly wider than the shoulders.",
            "Start from a dead hang with the shoulders active, not slouched.",
            "Pull the elbows down and back until the chin clears the bar.",
            "Lower under control to a full hang."
        ),
        tips = "Kipping or half reps miss the lats; use full range even if that means fewer reps."
    ),
    ExerciseSeed(
        id = "barbell_row",
        name = "Barbell Row",
        nameRo = "Randuri cu bara",
        primaryMuscle = "Back",
        secondaryMuscles = listOf("Biceps", "Lower Back"),
        equipment = "BARBELL",
        type = TYPE_COMPOUND,
        defaultSets = 4, repRangeMin = 6, repRangeMax = 12, restSeconds = 120,
        instructions = listOf(
            "Hinge at the hips until the torso is about 45 degrees, knees soft.",
            "Grip the bar just outside the knees with a flat back.",
            "Row the bar to the lower ribs, driving the elbows back.",
            "Lower until the arms are straight without rounding the spine."
        ),
        tips = "Do not jerk the torso upright to move the bar; the back, not momentum, does the work."
    ),
    ExerciseSeed(
        id = "straight_arm_pulldown",
        name = "Straight-Arm Pulldown",
        nameRo = "Pulldown cu bratele drepte",
        primaryMuscle = "Back",
        secondaryMuscles = listOf("Shoulders", "Triceps"),
        equipment = "CABLE",
        type = TYPE_ISOLATION,
        defaultSets = 3, repRangeMin = 10, repRangeMax = 15, restSeconds = 75,
        instructions = listOf(
            "Face the cable stack and grip the bar at shoulder width with straight arms.",
            "Brace the core and keep the arms locked with a soft elbow.",
            "Sweep the bar down to the thighs using only the lats.",
            "Let the bar rise under control until the arms reach the head."
        ),
        tips = "Bending the elbows turns this into a press-down; keep the angle fixed."
    ),
    ExerciseSeed(
        id = "band_pull_apart",
        name = "Band Pull-Apart",
        nameRo = "Deschideri cu banda elastica",
        primaryMuscle = "Back",
        secondaryMuscles = listOf("Shoulders", "Traps"),
        equipment = "RESISTANCE_BAND",
        type = TYPE_ISOLATION,
        defaultSets = 3, repRangeMin = 12, repRangeMax = 20, restSeconds = 60,
        instructions = listOf(
            "Hold the band at shoulder height with arms straight and palms down.",
            "Pull the band apart until it touches the chest, squeezing the shoulder blades.",
            "Pause briefly at the end range.",
            "Return slowly without letting the band snap back."
        ),
        tips = "Shrugging the shoulders takes over; keep them pressed down."
    ),

    // ── Lower Back ───────────────────────────────────────────────────────────
    ExerciseSeed(
        id = "deadlift",
        name = "Deadlift",
        nameRo = "Indreptare cu bara (deadlift)",
        primaryMuscle = "Lower Back",
        secondaryMuscles = listOf("Glutes", "Hamstrings", "Back", "Traps"),
        equipment = "BARBELL",
        type = TYPE_COMPOUND,
        defaultSets = 3, repRangeMin = 3, repRangeMax = 8, restSeconds = 180,
        instructions = listOf(
            "Stand with the mid-foot under the bar, feet hip width apart.",
            "Hinge down and grip just outside the legs with a flat back.",
            "Take the slack out of the bar, then push the floor away to stand up.",
            "Lock out with hips and knees together, then lower under control."
        ),
        tips = "Rounding the lower back under load is the main risk; reset the brace every rep."
    ),
    ExerciseSeed(
        id = "back_extension",
        name = "Back Extension",
        nameRo = "Extensii de spate (hyperextensie)",
        primaryMuscle = "Lower Back",
        secondaryMuscles = listOf("Glutes", "Hamstrings"),
        equipment = "BODYWEIGHT",
        type = TYPE_ISOLATION,
        defaultSets = 3, repRangeMin = 10, repRangeMax = 20, restSeconds = 75,
        instructions = listOf(
            "Set the pad of the hyperextension bench just below the hips.",
            "Cross the arms and lower the torso until you feel a hamstring stretch.",
            "Extend the hips until the body forms a straight line.",
            "Pause at the top without leaning past neutral."
        ),
        tips = "Going into hyperextension compresses the spine; stop at body alignment."
    ),

    // ── Shoulders ────────────────────────────────────────────────────────────
    ExerciseSeed(
        id = "overhead_press",
        name = "Overhead Press",
        nameRo = "Presa deasupra capului",
        primaryMuscle = "Shoulders",
        secondaryMuscles = listOf("Triceps", "Traps", "Abs"),
        equipment = "BARBELL",
        type = TYPE_COMPOUND,
        defaultSets = 4, repRangeMin = 5, repRangeMax = 10, restSeconds = 150,
        instructions = listOf(
            "Hold the bar at the collarbones with the elbows slightly in front of the bar.",
            "Brace the glutes and core with the ribs down.",
            "Press the bar straight up, moving the head back out of the path.",
            "Lock out overhead with the bar stacked over mid-foot."
        ),
        tips = "Leaning back turns the press into an incline bench; keep the ribs down."
    ),
    ExerciseSeed(
        id = "pike_push_up",
        name = "Pike Push-Up",
        nameRo = "Flotari in V (pike push-up)",
        primaryMuscle = "Shoulders",
        secondaryMuscles = listOf("Triceps", "Chest"),
        equipment = "BODYWEIGHT",
        type = TYPE_COMPOUND,
        defaultSets = 3, repRangeMin = 6, repRangeMax = 15, restSeconds = 120,
        instructions = listOf(
            "From a push-up position, walk the feet in and lift the hips into a V.",
            "Keep the back flat and the head between the arms.",
            "Bend the elbows to lower the crown of the head toward the floor.",
            "Press back up until the arms lock out."
        ),
        tips = "If the hips stay low the rep becomes a push-up; keep the pike high."
    ),
    ExerciseSeed(
        id = "lateral_raise",
        name = "Lateral Raise",
        nameRo = "Ridicari laterale",
        primaryMuscle = "Shoulders",
        secondaryMuscles = emptyList(),
        equipment = "DUMBBELL",
        type = TYPE_ISOLATION,
        defaultSets = 3, repRangeMin = 10, repRangeMax = 20, restSeconds = 60,
        instructions = listOf(
            "Stand tall with the dumbbells at the sides, slight bend in the elbows.",
            "Raise the arms out to shoulder height in a wide arc.",
            "Lead with the elbows and keep the wrists neutral.",
            "Lower slowly to the starting position."
        ),
        tips = "Swinging and shrugging steals the work from the side delts; use lighter weight."
    ),
    ExerciseSeed(
        id = "face_pull",
        name = "Face Pull",
        nameRo = "Tractiuni fata la cablu (face pull)",
        primaryMuscle = "Shoulders",
        secondaryMuscles = listOf("Back", "Traps"),
        equipment = "CABLE",
        type = TYPE_ISOLATION,
        defaultSets = 3, repRangeMin = 12, repRangeMax = 20, restSeconds = 60,
        instructions = listOf(
            "Set a rope at upper-chest height and grip with palms facing each other.",
            "Pull the rope toward the forehead with the elbows high and wide.",
            "Finish with the knuckles beside the temples and externally rotate.",
            "Return under control without letting the stack slam."
        ),
        tips = "Pulling low with the elbows down misses the rear delts; keep the elbows above the hands."
    ),

    // ── Biceps ───────────────────────────────────────────────────────────────
    ExerciseSeed(
        id = "chin_up",
        name = "Chin-Up",
        nameRo = "Tractiuni cu priza supinata (chin-up)",
        primaryMuscle = "Biceps",
        secondaryMuscles = listOf("Back", "Forearms"),
        equipment = "BODYWEIGHT",
        type = TYPE_COMPOUND,
        defaultSets = 3, repRangeMin = 6, repRangeMax = 12, restSeconds = 150,
        instructions = listOf(
            "Grab the bar with palms facing you, hands shoulder width apart.",
            "Hang with the shoulders active and the core braced.",
            "Pull the elbows down until the chin passes the bar.",
            "Lower to a full hang with control."
        ),
        tips = "Half reps cut the biceps stimulus; lower all the way every rep."
    ),
    ExerciseSeed(
        id = "dumbbell_curl",
        name = "Dumbbell Curl",
        nameRo = "Flexii cu gantere",
        primaryMuscle = "Biceps",
        secondaryMuscles = listOf("Forearms"),
        equipment = "DUMBBELL",
        type = TYPE_ISOLATION,
        defaultSets = 3, repRangeMin = 8, repRangeMax = 15, restSeconds = 75,
        instructions = listOf(
            "Stand with the dumbbells at the sides, palms facing forward.",
            "Curl the dumbbells up without moving the elbows.",
            "Squeeze at the top with the pinky slightly higher than the thumb.",
            "Lower slowly until the arms are fully straight."
        ),
        tips = "Swinging the torso or drifting the elbows forward turns the curl into a shoulder raise."
    ),

    // ── Triceps ──────────────────────────────────────────────────────────────
    ExerciseSeed(
        id = "triceps_pushdown",
        name = "Triceps Pushdown",
        nameRo = "Impingeri la cablu (triceps pushdown)",
        primaryMuscle = "Triceps",
        secondaryMuscles = emptyList(),
        equipment = "CABLE",
        type = TYPE_ISOLATION,
        defaultSets = 3, repRangeMin = 10, repRangeMax = 15, restSeconds = 75,
        instructions = listOf(
            "Set a bar or rope at chest height and pin the elbows to the ribs.",
            "Press the attachment down until the arms are locked out.",
            "Turn the palms down at the bottom and squeeze the triceps.",
            "Return until the forearms pass parallel, keeping the elbows still."
        ),
        tips = "Letting the elbows drift forward turns this into a press; keep them glued to the sides."
    ),
    ExerciseSeed(
        id = "overhead_triceps_extension",
        name = "Overhead Triceps Extension",
        nameRo = "Extensii deasupra capului cu gantere",
        primaryMuscle = "Triceps",
        secondaryMuscles = emptyList(),
        equipment = "DUMBBELL",
        type = TYPE_ISOLATION,
        defaultSets = 3, repRangeMin = 10, repRangeMax = 15, restSeconds = 75,
        instructions = listOf(
            "Hold one dumbbell with both hands behind the head, elbows pointing up.",
            "Lower the weight behind the head until the forearm touches the biceps.",
            "Keep the elbows narrow and the ribs down.",
            "Extend the arms back to lockout."
        ),
        tips = "Flaring the elbows spreads the load off the long head; keep them facing forward."
    ),
    ExerciseSeed(
        id = "bench_dip",
        name = "Bench Dip",
        nameRo = "Dips pe banca",
        primaryMuscle = "Triceps",
        secondaryMuscles = listOf("Chest", "Shoulders"),
        equipment = "BODYWEIGHT",
        type = TYPE_COMPOUND,
        defaultSets = 3, repRangeMin = 8, repRangeMax = 20, restSeconds = 90,
        instructions = listOf(
            "Sit on the edge of a bench and grip the edge next to your hips.",
            "Slide the hips off with legs extended, or bent for easier reps.",
            "Bend the elbows to lower until the upper arms are parallel to the floor.",
            "Press back up without shrugging the shoulders."
        ),
        tips = "Going too deep strains the shoulder capsule; stop when the upper arms are parallel."
    ),

    // ── Forearms ─────────────────────────────────────────────────────────────
    ExerciseSeed(
        id = "dead_hang",
        name = "Dead Hang",
        nameRo = "Atarnare la bara (dead hang)",
        primaryMuscle = "Forearms",
        secondaryMuscles = listOf("Back"),
        equipment = "BODYWEIGHT",
        type = TYPE_COMPOUND,
        defaultSets = 3, repRangeMin = 15, repRangeMax = 45, restSeconds = 60,
        instructions = listOf(
            "Grab the bar with a shoulder-width overhand grip.",
            "Hang with the arms straight and shoulders active, not passive.",
            "Keep the body still and breathe normally.",
            "Step down before the grip fails completely."
        ),
        tips = "Stopping only when the hands open trains failure, not grip; end a few seconds early."
    ),
    ExerciseSeed(
        id = "wrist_curl",
        name = "Wrist Curl",
        nameRo = "Flexii de incheieturi",
        primaryMuscle = "Forearms",
        secondaryMuscles = emptyList(),
        equipment = "DUMBBELL",
        type = TYPE_ISOLATION,
        defaultSets = 3, repRangeMin = 12, repRangeMax = 20, restSeconds = 60,
        instructions = listOf(
            "Sit with the forearms on the thighs, wrists just past the knees, palms up.",
            "Let the dumbbells roll to the fingertips, then curl the wrists up.",
            "Squeeze at the top and lower under control.",
            "Keep the forearms planted the whole time."
        ),
        tips = "Moving the elbows turns the wrist curl into a biceps curl; keep them still."
    ),
    ExerciseSeed(
        id = "farmer_s_walk",
        name = "Farmer's Walk",
        nameRo = "Mers cu greutati (farmer's walk)",
        primaryMuscle = "Forearms",
        secondaryMuscles = listOf("Traps", "Abs"),
        equipment = "KETTLEBELL",
        type = TYPE_COMPOUND,
        defaultSets = 3, repRangeMin = 20, repRangeMax = 40, restSeconds = 90,
        instructions = listOf(
            "Pick up a kettlebell in each hand from a hinge, not a squat.",
            "Walk tall with the shoulders down and ribs stacked over the hips.",
            "Take short, quick steps without letting the weights swing.",
            "Set the weights down with the same flat-back hinge."
        ),
        tips = "Rounded shoulders and a side lean mean the load is too heavy for a stable walk."
    ),

    // ── Abs ──────────────────────────────────────────────────────────────────
    ExerciseSeed(
        id = "crunch",
        name = "Crunch",
        nameRo = "Crunch",
        primaryMuscle = "Abs",
        secondaryMuscles = emptyList(),
        equipment = "BODYWEIGHT",
        type = TYPE_ISOLATION,
        defaultSets = 3, repRangeMin = 12, repRangeMax = 25, restSeconds = 60,
        instructions = listOf(
            "Lie on your back with the knees bent and hands lightly behind the head.",
            "Press the lower back into the floor.",
            "Curl the shoulders off the floor one vertebra at a time.",
            "Lower slowly without yanking the neck."
        ),
        tips = "Pulling the head forward strains the neck; the movement comes from ribs toward hips."
    ),
    ExerciseSeed(
        id = "plank",
        name = "Plank",
        nameRo = "Plansa (plank)",
        primaryMuscle = "Abs",
        secondaryMuscles = listOf("Lower Back", "Shoulders"),
        equipment = "BODYWEIGHT",
        type = TYPE_ISOLATION,
        defaultSets = 3, repRangeMin = 20, repRangeMax = 60, restSeconds = 60,
        instructions = listOf(
            "Set the forearms under the shoulders with the body in one straight line.",
            "Squeeze the glutes and tuck the pelvis slightly.",
            "Keep the head neutral and look at the floor between the hands.",
            "Breathe steadily until the hips start to drop."
        ),
        tips = "Hips hiking or sagging ends the set; quality beats the clock."
    ),
    ExerciseSeed(
        id = "dumbbell_side_bend",
        name = "Dumbbell Side Bend",
        nameRo = "Aplecari laterale cu gantere",
        primaryMuscle = "Abs",
        secondaryMuscles = emptyList(),
        equipment = "DUMBBELL",
        type = TYPE_ISOLATION,
        defaultSets = 3, repRangeMin = 10, repRangeMax = 15, restSeconds = 60,
        instructions = listOf(
            "Stand tall with one dumbbell at the side, free hand behind the head.",
            "Slide the dumbbell down the leg by bending sideways only.",
            "Pull back to upright using the oblique on the opposite side.",
            "Keep the shoulders stacked; do not twist or lean forward."
        ),
        tips = "Leaning forward or back misses the obliques; move strictly sideways."
    ),
    ExerciseSeed(
        id = "cable_woodchop",
        name = "Cable Woodchop",
        nameRo = "Rotiri la cablu (woodchop)",
        primaryMuscle = "Abs",
        secondaryMuscles = listOf("Shoulders", "Back"),
        equipment = "CABLE",
        type = TYPE_COMPOUND,
        defaultSets = 3, repRangeMin = 10, repRangeMax = 15, restSeconds = 75,
        instructions = listOf(
            "Set the pulley high and grab the handle with both hands.",
            "Stand sideways with feet shoulder width and arms extended.",
            "Chop diagonally across the body by rotating the torso, not the arms.",
            "Return slowly and resist the pull on the way back."
        ),
        tips = "Swinging with the arms works the shoulders; drive the movement from the trunk."
    ),

    // ── Quads ────────────────────────────────────────────────────────────────
    ExerciseSeed(
        id = "barbell_squat",
        name = "Barbell Squat",
        nameRo = "Genuflexiuni cu bara (squat)",
        primaryMuscle = "Quads",
        secondaryMuscles = listOf("Glutes", "Hamstrings", "Lower Back", "Abs"),
        equipment = "BARBELL",
        type = TYPE_COMPOUND,
        defaultSets = 4, repRangeMin = 5, repRangeMax = 10, restSeconds = 180,
        instructions = listOf(
            "Set the bar on the upper traps and grip it just outside the shoulders.",
            "Unrack, step back, feet shoulder width with the toes slightly out.",
            "Brace and sit between the hips until the thighs pass parallel.",
            "Drive the floor away and finish with hips and knees locked."
        ),
        tips = "Knees collapsing inward is the common failure; push them over the little toes."
    ),
    ExerciseSeed(
        id = "bodyweight_squat",
        name = "Bodyweight Squat",
        nameRo = "Genuflexiuni fara greutate",
        primaryMuscle = "Quads",
        secondaryMuscles = listOf("Glutes", "Hamstrings"),
        equipment = "BODYWEIGHT",
        type = TYPE_COMPOUND,
        defaultSets = 3, repRangeMin = 12, repRangeMax = 25, restSeconds = 90,
        instructions = listOf(
            "Stand with feet shoulder width, arms forward for balance.",
            "Sit back and down until the thighs are at least parallel.",
            "Keep the heels planted and the chest up.",
            "Stand tall and squeeze the glutes at the top."
        ),
        tips = "Heels lifting off the floor means the stance is too narrow or the ankles are tight."
    ),
    ExerciseSeed(
        id = "dumbbell_lunge",
        name = "Dumbbell Lunge",
        nameRo = "Fandari cu gantere (lunge)",
        primaryMuscle = "Quads",
        secondaryMuscles = listOf("Glutes", "Hamstrings"),
        equipment = "DUMBBELL",
        type = TYPE_COMPOUND,
        defaultSets = 3, repRangeMin = 8, repRangeMax = 12, restSeconds = 120,
        instructions = listOf(
            "Hold the dumbbells at the sides and stand tall.",
            "Step forward and lower until the back knee is just above the floor.",
            "Keep the front shin mostly vertical and the torso upright.",
            "Push through the front heel to return, then alternate legs."
        ),
        tips = "Stepping too short loads the knee; keep the front heel down and the shin vertical."
    ),
    ExerciseSeed(
        id = "leg_extension",
        name = "Leg Extension",
        nameRo = "Extensii de picioare (leg extension)",
        primaryMuscle = "Quads",
        secondaryMuscles = emptyList(),
        equipment = "MACHINE",
        type = TYPE_ISOLATION,
        defaultSets = 3, repRangeMin = 10, repRangeMax = 15, restSeconds = 75,
        instructions = listOf(
            "Sit with the back pad supporting the spine and the roller above the ankles.",
            "Align the machine pivot with the knee joint.",
            "Extend the knees until the legs are straight and squeeze the quads.",
            "Lower slowly without letting the stack touch down."
        ),
        tips = "Slamming the weight down removes the tension; control the lowering phase."
    ),

    // ── Hamstrings ───────────────────────────────────────────────────────────
    ExerciseSeed(
        id = "dumbbell_romanian_deadlift",
        name = "Dumbbell Romanian Deadlift",
        nameRo = "Indreptare cu gantere (Romanian deadlift)",
        primaryMuscle = "Hamstrings",
        secondaryMuscles = listOf("Glutes", "Lower Back"),
        equipment = "DUMBBELL",
        type = TYPE_COMPOUND,
        defaultSets = 3, repRangeMin = 6, repRangeMax = 12, restSeconds = 120,
        instructions = listOf(
            "Stand with the dumbbells in front of the thighs, knees softly bent.",
            "Push the hips back and slide the weights down the legs.",
            "Stop when the hamstrings pull, keeping a flat back.",
            "Drive the hips forward to stand back up."
        ),
        tips = "Bending the knees more turns this into a squat; keep the shin angle fixed."
    ),
    ExerciseSeed(
        id = "lying_leg_curl",
        name = "Lying Leg Curl",
        nameRo = "Flexii de picioare culcat (leg curl)",
        primaryMuscle = "Hamstrings",
        secondaryMuscles = emptyList(),
        equipment = "MACHINE",
        type = TYPE_ISOLATION,
        defaultSets = 3, repRangeMin = 10, repRangeMax = 15, restSeconds = 75,
        instructions = listOf(
            "Lie face down with the roller just above the heels.",
            "Keep the hips pressed into the pad.",
            "Curl the heels toward the glutes and squeeze at the top.",
            "Lower slowly until the legs are straight."
        ),
        tips = "Hips lifting off the pad shifts the load to the lower back; keep them down."
    ),
    ExerciseSeed(
        id = "nordic_curl",
        name = "Nordic Curl",
        nameRo = "Nordic curl (flexie excentrica la hamstrings)",
        primaryMuscle = "Hamstrings",
        secondaryMuscles = listOf("Glutes", "Calves"),
        equipment = "BODYWEIGHT",
        type = TYPE_ISOLATION,
        defaultSets = 3, repRangeMin = 3, repRangeMax = 8, restSeconds = 120,
        instructions = listOf(
            "Anchor the ankles under a pad or partner, kneeling tall.",
            "Keep the hips extended and the body in one line.",
            "Lower toward the floor as slowly as possible using the hamstrings.",
            "Catch with the hands and push back to the start."
        ),
        tips = "Bending at the hips first lets the quads take over; keep the glutes squeezed."
    ),

    // ── Glutes ───────────────────────────────────────────────────────────────
    ExerciseSeed(
        id = "barbell_hip_thrust",
        name = "Barbell Hip Thrust",
        nameRo = "Hip thrust cu bara",
        primaryMuscle = "Glutes",
        secondaryMuscles = listOf("Hamstrings", "Quads"),
        equipment = "BARBELL",
        type = TYPE_COMPOUND,
        defaultSets = 4, repRangeMin = 6, repRangeMax = 12, restSeconds = 150,
        instructions = listOf(
            "Sit on the floor with the upper back on a bench and the bar over the hips.",
            "Plant the feet hip width so the shins are vertical at the top.",
            "Drive through the heels until hips and knees are in line.",
            "Squeeze the glutes hard, then lower under control."
        ),
        tips = "Arching the lower back instead of extending the hips shifts work off the glutes."
    ),
    ExerciseSeed(
        id = "glute_bridge",
        name = "Glute Bridge",
        nameRo = "Pod pentru fese (glute bridge)",
        primaryMuscle = "Glutes",
        secondaryMuscles = listOf("Hamstrings"),
        equipment = "BODYWEIGHT",
        type = TYPE_COMPOUND,
        defaultSets = 3, repRangeMin = 12, repRangeMax = 20, restSeconds = 75,
        instructions = listOf(
            "Lie on your back with knees bent and feet flat, hip width.",
            "Press the heels down and lift the hips until knees, hips and shoulders align.",
            "Squeeze the glutes at the top for a full second.",
            "Lower slowly without resting on the floor."
        ),
        tips = "Overextending at the top arches the back; stop at a straight line."
    ),
    ExerciseSeed(
        id = "banded_lateral_walk",
        name = "Banded Lateral Walk",
        nameRo = "Mers lateral cu banda elastica",
        primaryMuscle = "Glutes",
        secondaryMuscles = listOf("Quads"),
        equipment = "RESISTANCE_BAND",
        type = TYPE_ISOLATION,
        defaultSets = 3, repRangeMin = 12, repRangeMax = 20, restSeconds = 60,
        instructions = listOf(
            "Place a loop band just above the knees or around the ankles.",
            "Half-squat slightly and keep the toes pointing forward.",
            "Step sideways, keeping tension on the band the whole time.",
            "Follow with the trailing leg without letting the knees cave in."
        ),
        tips = "Letting the knees collapse inward releases the band tension; keep them pushed out."
    ),

    // ── Calves ───────────────────────────────────────────────────────────────
    ExerciseSeed(
        id = "standing_calf_raise",
        name = "Standing Calf Raise",
        nameRo = "Ridicari pe varfuri in picioare",
        primaryMuscle = "Calves",
        secondaryMuscles = emptyList(),
        equipment = "MACHINE",
        type = TYPE_ISOLATION,
        defaultSets = 4, repRangeMin = 8, repRangeMax = 15, restSeconds = 75,
        instructions = listOf(
            "Stand under the pads with the balls of the feet on the platform.",
            "Drop the heels for a full stretch at the bottom.",
            "Rise as high as possible onto the toes and squeeze.",
            "Pause at the top, then lower slowly."
        ),
        tips = "Bouncing at the bottom turns the reps into tendon work; pause in the stretch."
    ),
    ExerciseSeed(
        id = "bodyweight_calf_raise",
        name = "Bodyweight Calf Raise",
        nameRo = "Ridicari pe varfuri cu propria greutate",
        primaryMuscle = "Calves",
        secondaryMuscles = emptyList(),
        equipment = "BODYWEIGHT",
        type = TYPE_ISOLATION,
        defaultSets = 3, repRangeMin = 15, repRangeMax = 30, restSeconds = 60,
        instructions = listOf(
            "Stand on the edge of a step with the heels hanging off.",
            "Lower the heels below the step for a deep stretch.",
            "Rise onto the balls of the feet as high as you can.",
            "Control the descent without rushing."
        ),
        tips = "Short reps at the top never stretch the calf; use the full range."
    ),

    // ── Traps ────────────────────────────────────────────────────────────────
    ExerciseSeed(
        id = "barbell_shrug",
        name = "Barbell Shrug",
        nameRo = "Ridicari de umeri cu bara (shrug)",
        primaryMuscle = "Traps",
        secondaryMuscles = listOf("Forearms"),
        equipment = "BARBELL",
        type = TYPE_COMPOUND,
        defaultSets = 4, repRangeMin = 8, repRangeMax = 15, restSeconds = 90,
        instructions = listOf(
            "Stand tall with the barbell in front of the thighs, arms straight.",
            "Shrug the shoulders straight up toward the ears.",
            "Squeeze the traps at the top for a moment.",
            "Lower under control; do not roll the shoulders."
        ),
        tips = "Shoulder rolling does not hit the traps harder and stresses the joint; move straight up and down."
    ),
    ExerciseSeed(
        id = "scapular_pull_up",
        name = "Scapular Pull-Up",
        nameRo = "Tractiuni scapulare",
        primaryMuscle = "Traps",
        secondaryMuscles = listOf("Back"),
        equipment = "BODYWEIGHT",
        type = TYPE_COMPOUND,
        defaultSets = 3, repRangeMin = 8, repRangeMax = 15, restSeconds = 90,
        instructions = listOf(
            "Hang from the bar with the arms straight and shoulders active.",
            "Without bending the elbows, pull the shoulder blades down and together.",
            "Pause for a second with the chest slightly rising.",
            "Return to a full dead hang with control."
        ),
        tips = "Bending the arms turns this into a regular pull-up; keep the elbows locked."
    ),
    ExerciseSeed(
        id = "cable_upright_row",
        name = "Cable Upright Row",
        nameRo = "Ridicari la cablu in fata (upright row)",
        primaryMuscle = "Traps",
        secondaryMuscles = listOf("Shoulders", "Biceps"),
        equipment = "CABLE",
        type = TYPE_COMPOUND,
        defaultSets = 3, repRangeMin = 10, repRangeMax = 15, restSeconds = 75,
        instructions = listOf(
            "Set a straight bar on the low pulley and grip it narrow, palms down.",
            "Stand close to the stack with a slight elbow bend.",
            "Pull the bar up to chin height leading with the elbows.",
            "Lower slowly until the arms are straight."
        ),
        tips = "Elbows dropping below the hands turns the rep into a curl; keep them leading."
    )
)

private fun ExerciseSeed.toWorkoutExercise() = WorkoutExercise(
    id = id,
    name = name,
    nameRo = nameRo,
    primaryMuscle = primaryMuscle,
    secondaryMuscles = secondaryMuscles,
    equipment = equipment,
    type = type,
    repRangeMin = repRangeMin,
    repRangeMax = repRangeMax,
    restSeconds = restSeconds,
    instructions = instructions,
    tips = tips,
    sets = List(defaultSets) { WorkoutSet() }
)

/**
 * Genereaza un antrenament pe baza grupelor si a echipamentului disponibil.
 *
 * - Pentru fiecare grupa se selecteaza UN SINGUR exercitiu compatibil;
 *   COMPOUND-urile sunt primele in ordinea de selectie, apoi ISOLATION.
 * - Rotație determinista: indexul depinde de `seed` si de pozitia grupei,
 *   deci acelasi seed = acelasi antrenament, iar seed diferit = variatie.
 * - `highVolume = true` adauga un al doilea exercitiu pentru aceeasi grupa
 *   (primul ISOLATION liber), doar la cererea explicita a utilizatorului.
 * - O grupa fara niciun exercițiu compatibil se sare (fara fallback fortat).
 * - Fiecare exercitiu primeste `defaultSets` serii goale (greutate si repetari
 *   le introduce utilizatorul) si intervalul de repetari recomandat.
 */
fun generateWorkout(
    muscleGroups: List<String>,
    equipment: Set<String>,
    seed: Int = 0,
    highVolume: Boolean = false
): List<WorkoutExercise> {
    val result = mutableListOf<WorkoutExercise>()
    muscleGroups.forEachIndexed { groupIndex, group ->
        val eligible = exerciseSeedList.filter {
            it.primaryMuscle.equals(group, ignoreCase = true) && it.equipment in equipment
        }
        if (eligible.isEmpty()) return@forEachIndexed

        val ordered = eligible.filter { it.type == TYPE_COMPOUND } +
            eligible.filter { it.type == TYPE_ISOLATION }
        val primary = ordered[(seed + groupIndex).mod(ordered.size)]
        result.add(primary.toWorkoutExercise())

        if (highVolume) {
            val second = eligible.firstOrNull {
                it.type == TYPE_ISOLATION && it.id != primary.id
            } ?: eligible.firstOrNull { it.id != primary.id }
            if (second != null) result.add(second.toWorkoutExercise())
        }
    }
    return result
}

/**
 * Expandarea cheilor de grupa din onboarding la cele 13 grupe ale seed-ului:
 *  - chest   -> Chest
 *  - back    -> Back + Lower Back + Traps
 *  - shoulders -> Shoulders
 *  - arms    -> Biceps + Triceps + Forearms
 *  - legs    -> Quads + Hamstrings + Calves
 *  - glutes  -> Glutes
 *  - core    -> Abs
 *  - fullbody -> toate cele 13
 *  - cardio  -> ignorat
 *  - orice nume de grupa seed (ex. "Quads") -> trece ca atare.
 * Lista rezultata este distincta, in ordinea introdusa.
 */
fun muscleGroupsFromOnboarding(selectedGroups: List<String>): List<String> {
    if (selectedGroups.isEmpty()) return emptyList()
    val out = linkedSetOf<String>()
    for (key in selectedGroups) {
        when (key.lowercase()) {
            "chest" -> out += "Chest"
            "back" -> {
                out += "Back"
                out += "Lower Back"
                out += "Traps"
            }
            "shoulders" -> out += "Shoulders"
            "arms" -> {
                out += "Biceps"
                out += "Triceps"
                out += "Forearms"
            }
            "legs" -> {
                out += "Quads"
                out += "Hamstrings"
                out += "Calves"
            }
            "glutes" -> out += "Glutes"
            "core" -> out += "Abs"
            "fullbody" -> out += SEED_MUSCLE_GROUPS
            "cardio" -> Unit
            else -> SEED_MUSCLE_GROUPS.firstOrNull { it.equals(key, ignoreCase = true) }
                ?.let { out += it }
        }
    }
    return out.toList()
}

/**
 * Converteste alegerea de echipament din onboarding (profile.equipment) in
 * setul de echipamente al seed-ului:
 *  - full_gym          -> toate cele 7
 *  - home_no_equipment -> BODYWEIGHT
 *  - home_dumbbells    -> BODYWEIGHT + DUMBBELL + RESISTANCE_BAND
 *  - custom|Tag1|...   -> doar tag-urile clare (Bodyweight e inclus mereu):
 *      Barbell / Olympic barbell / EZ Bar -> BARBELL
 *      Dumbbells                          -> DUMBBELL
 *      Cable                              -> CABLE
 *      Band / Resistance band             -> RESISTANCE_BAND
 *      Machine                            -> MACHINE
 *      Kettlebell                         -> KETTLEBELL
 *    Tag-urile ambigue (Rope, Weighted, Assisted, Smith Machine, Stability Ball,
 *    Medicine Ball, Bosu ball, Roller, Wheel roller, Ergometer, Sled Machine)
 *    se ignora. Valori necunoscute -> echipament complet (ca in FitnessAssistant).
 */
fun equipmentFromOnboarding(raw: String): Set<String> {
    val result = mutableSetOf("BODYWEIGHT")
    when {
        raw == "full_gym" -> result += SEED_EQUIPMENT_ALL
        raw == "home_no_equipment" -> Unit // doar BODYWEIGHT
        raw == "home_dumbbells" -> {
            result += "DUMBBELL"
            result += "RESISTANCE_BAND"
        }
        raw.startsWith("custom|") -> {
            for (tag in raw.removePrefix("custom|").split("|")) {
                when (tag.trim()) {
                    "Barbell", "Olympic barbell", "EZ Bar" -> result += "BARBELL"
                    "Dumbbells" -> result += "DUMBBELL"
                    "Cable" -> result += "CABLE"
                    "Band", "Resistance band" -> result += "RESISTANCE_BAND"
                    "Machine" -> result += "MACHINE"
                    "Kettlebell" -> result += "KETTLEBELL"
                    else -> Unit // tag ambig: ignorat
                }
            }
        }
        else -> result += SEED_EQUIPMENT_ALL
    }
    return result
}

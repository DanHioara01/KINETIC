package com.example.kinetic.shared

/**
 * UI strings — moved from app LanguageManager.kt (F1 batch 2).
 * class Strings + the ro/en/ru language maps + pure translators are platform-free.
 * Language persistence (SharedPreferences) stays in the app module;
 * iOS will use its own storage via the same stringsFor() entry point.
 */
class Strings(m: Map<String, String>) {
    /** Harta brută a acestei limbi (folosită de re-localizarea mesajelor la afișare). */
    val raw: Map<String, String> = m
        val dashboard: String = m["dashboard"] ?: ""
        val acasa: String = m["acasa"] ?: ""
        val navFeed: String = m["navFeed"] ?: "Feed"
        val navStats: String = m["navStats"] ?: "Stats"
        val navTrain: String = m["navTrain"] ?: "Train"
        val navHydro: String = m["navHydro"] ?: "Hydro"
        val navAthlete: String = m["navAthlete"] ?: "Athlete"
        val tabJournal: String = m["tabJournal"] ?: "Journal"
        val tabRecipes: String = m["tabRecipes"] ?: "Recipes"
        val tabMetabolic: String = m["tabMetabolic"] ?: "Metabolic"
        val workouts: String = m["workouts"] ?: ""
        val stats: String = m["stats"] ?: ""
        val waterIntake: String = m["waterIntake"] ?: ""
        val everyDay: String = m["everyDay"] ?: ""
        val reminder: String = m["reminder"] ?: ""
        val waterGoal: String = m["waterGoal"] ?: ""
        val addWater: String = m["addWater"] ?: ""
        val height: String = m["height"] ?: ""
        val personalInfo: String = m["personalInfo"] ?: ""
        val ml: String = m["ml"] ?: ""
        val weeklyHistory: String = m["weeklyHistory"] ?: ""
        val tips: String = m["tips"] ?: ""
        val customMl: String = m["customMl"] ?: ""
        val average: String = m["average"] ?: ""
        val longestSession: String = m["longestSession"] ?: "Longest session"
        val activeDays: String = m["activeDays"] ?: "Active days"
        val statsMax: String = m["statsMax"] ?: "Max"
        val statsVol: String = m["statsVol"] ?: "Vol"
        val statsNew: String = m["statsNew"] ?: "New"
        val minShort: String = m["minShort"] ?: "min"
        val challengeTitle: String = m["challengeTitle"] ?: "Challenge of the Week"
        val challengeLogReps: String = m["challengeLogReps"] ?: "Log reps"
        val challengeLeaderboard: String = m["challengeLeaderboard"] ?: "Leaderboard"
        val challengeDaysLeft: String = m["challengeDaysLeft"] ?: "days left"
        val challengeComplete: String = m["challengeComplete"] ?: "Complete!"
        val challengeExPushup: String = m["challengeExPushup"] ?: "Push-Ups"
        val challengeExSquat: String = m["challengeExSquat"] ?: "Squats"
        val challengeExPullup: String = m["challengeExPullup"] ?: "Pull-Ups"
        val challengeParticipate: String = m["challengeParticipate"] ?: "Join"
        val challengeEnrolled: String = m["challengeEnrolled"] ?: "In the challenge"
        val challengePaceAhead: String = m["challengePaceAhead"] ?: "Ahead of pace"
        val challengePaceOn: String = m["challengePaceOn"] ?: "On pace"
        val challengePaceBehind: String = m["challengePaceBehind"] ?: "Behind pace"
        val challengeToGo: String = m["challengeToGo"] ?: "to go"
        val challengeBonus: String = m["challengeBonus"] ?: "bonus"
        val challengeLive: String = m["challengeLive"] ?: "LIVE"
        val challengeNoStreak: String = m["challengeNoStreak"] ?: "no streak yet"
        val challengeEnds: String = m["challengeEnds"] ?: "Ends"
        val aiCountReps: String = m["aiCountReps"] ?: "Count reps"
        val aiStarting: String = m["aiStarting"] ?: "Starting camera and AI model..."
        val aiDown: String = m["aiDown"] ?: "Go down"
        val aiUp: String = m["aiUp"] ?: "Push up"
        val aiFrame: String = m["aiFrame"] ?: "Get in frame"
        val aiReady: String = m["aiReady"] ?: "Ready to count"
        val aiSave: String = m["aiSave"] ?: "Save"
        val aiNoCamera: String = m["aiNoCamera"] ?: "No camera available"
        val aiNoPermission: String = m["aiNoPermission"] ?: "Camera permission denied"
        val aiHintFooter: String = m["aiHintFooter"] ?: "Reps are counted automatically."
        val challengeTeam: String = m["challengeTeam"] ?: "WEEKLY TEAM CHALLENGE"
        val target: String = m["target"] ?: ""
        val waterTip1: String = m["waterTip1"] ?: ""
        val waterTip2: String = m["waterTip2"] ?: ""
        val templates: String = m["templates"] ?: ""
        val recovery: String = m["recovery"] ?: ""
        val friends: String = m["friends"] ?: ""
        val leaderboard: String = m["leaderboard"] ?: ""
        val all: String = m["all"] ?: ""
        val language: String = m["language"] ?: ""
        val units: String = m["units"] ?: ""
        val logout: String = m["logout"] ?: ""
        val login: String = m["login"] ?: ""
        val signUp: String = m["signUp"] ?: ""
        val email: String = m["email"] ?: ""
        val password: String = m["password"] ?: ""
        val forgotPassword: String = m["forgotPassword"] ?: ""
        val rememberMe: String = m["rememberMe"] ?: "Remember me"
        val loginAsGuest: String = m["loginAsGuest"] ?: ""
        val goalStrength: String = m["goalStrength"] ?: ""
        val goalMass: String = m["goalMass"] ?: ""
        val goalWeightLoss: String = m["goalWeightLoss"] ?: ""
        val goalMaintenance: String = m["goalMaintenance"] ?: ""
        val selectGoal: String = m["selectGoal"] ?: ""
        val stepOf: String = m["stepOf"] ?: ""
        val whatsYourAge: String = m["whatsYourAge"] ?: ""
        val whatsYourGender: String = m["whatsYourGender"] ?: ""
        val male: String = m["male"] ?: ""
        val female: String = m["female"] ?: ""
        val whatsYourActivityLevel: String = m["whatsYourActivityLevel"] ?: ""
        val sedentary: String = m["sedentary"] ?: ""
        val sedentaryDesc: String = m["sedentaryDesc"] ?: ""
        val active: String = m["active"] ?: ""
        val activeDesc: String = m["activeDesc"] ?: ""
        val veryActive: String = m["veryActive"] ?: ""
        val veryActiveDesc: String = m["veryActiveDesc"] ?: ""
        val remaining: String = m["remaining"] ?: ""
        val whatsYourExperience: String = m["whatsYourExperience"] ?: ""
        val beginnerLabel: String = m["beginnerLabel"] ?: ""
        val beginnerDesc: String = m["beginnerDesc"] ?: ""
        val intermediateLabel: String = m["intermediateLabel"] ?: ""
        val intermediateDesc: String = m["intermediateDesc"] ?: ""
        val advancedLabel: String = m["advancedLabel"] ?: ""
        val advancedDesc: String = m["advancedDesc"] ?: ""
        val whatEquipment: String = m["whatEquipment"] ?: ""
        val homeNoEquip: String = m["homeNoEquip"] ?: ""
        val homeNoEquipDesc: String = m["homeNoEquipDesc"] ?: ""
        val homeDumbbells: String = m["homeDumbbells"] ?: ""
        val homeDumbbellsDesc: String = m["homeDumbbellsDesc"] ?: ""
        val fullGym: String = m["fullGym"] ?: ""
        val fullGymDesc: String = m["fullGymDesc"] ?: ""
        val customEquip: String = m["customEquip"] ?: ""
        val customEquipDesc: String = m["customEquipDesc"] ?: ""
        val customPickHint: String = m["customPickHint"] ?: ""
        val bloc: String = m["bloc"] ?: ""
        val warmupDynamic: String = m["warmupDynamic"] ?: ""
        val targetLoad: String = m["targetLoad"] ?: ""
        val durationLabel: String = m["durationLabel"] ?: ""
        val restLabel: String = m["restLabel"] ?: ""
        val protocol: String = m["protocol"] ?: ""
        val intensityLabel: String = m["intensityLabel"] ?: ""
        val muscleLoadDist: String = m["muscleLoadDist"] ?: ""
        val todaysTargets: String = m["todaysTargets"] ?: "Today's targets"
        val optimized: String = m["optimized"] ?: ""
        val startSession: String = m["startSession"] ?: ""
        val readyState: String = m["readyState"] ?: ""
        val tiredState: String = m["tiredState"] ?: ""
        val formGuideTitle: String = m["formGuideTitle"] ?: ""
        val executedLabel: String = m["executedLabel"] ?: ""
        val postTitle: String = m["postTitle"] ?: ""
        val postBody: String = m["postBody"] ?: ""
        val waterAmount: String = m["waterAmount"] ?: ""
        val proteinAmount: String = m["proteinAmount"] ?: ""
        val spotifyTitle: String = m["spotifyTitle"] ?: ""
        val spotifySub: String = m["spotifySub"] ?: ""
        val profileGoalLabel: String = m["profileGoalLabel"] ?: "Goal"
        val profileExperienceLabel: String = m["profileExperienceLabel"] ?: "Experience"
        val profileEquipmentLabel: String = m["profileEquipmentLabel"] ?: "Equipment"
        val trainingFrequency: String = m["trainingFrequency"] ?: ""
        val sessionsPerWeek: String = m["sessionsPerWeek"] ?: ""
        val selectTrainingDays: String = m["selectTrainingDays"] ?: ""
        val monday: String = m["monday"] ?: ""
        val tuesday: String = m["tuesday"] ?: ""
        val wednesday: String = m["wednesday"] ?: ""
        val thursday: String = m["thursday"] ?: ""
        val friday: String = m["friday"] ?: ""
        val saturday: String = m["saturday"] ?: ""
        val sunday: String = m["sunday"] ?: ""
        val physicalLimitations: String = m["physicalLimitations"] ?: ""
        val physicalLimitationsPlaceholder: String = m["physicalLimitationsPlaceholder"] ?: ""
        val whichMuscleGroups: String = m["whichMuscleGroups"] ?: ""
        val selectAtLeastOne: String = m["selectAtLeastOne"] ?: ""
        val next: String = m["next"] ?: ""
        val skip: String = m["skip"] ?: ""
        val finish: String = m["finish"] ?: ""
        val back: String = m["back"] ?: ""
        /** „Back" ca grupă de mușchi (spatele) — diferit de „back" = navigare („înapoi"). */
        val backMuscle: String = m["backMuscle"] ?: m["back"] ?: ""
        val profileSetup: String = m["profileSetup"] ?: ""
        val enterName: String = m["enterName"] ?: ""
        val pickPhoto: String = m["pickPhoto"] ?: ""
        val saveProfile: String = m["saveProfile"] ?: ""
        val saveExercise: String = m["saveExercise"] ?: ""
        val chest: String = m["chest"] ?: ""
        val shoulders: String = m["shoulders"] ?: ""
        val arms: String = m["arms"] ?: ""
        val biceps: String = m["biceps"] ?: ""
        val triceps: String = m["triceps"] ?: ""
        val legs: String = m["legs"] ?: ""
        val thighs: String = m["thighs"] ?: ""
        val glutes: String = m["glutes"] ?: ""
        val calves: String = m["calves"] ?: ""
        val core: String = m["core"] ?: ""
        val cardio: String = m["cardio"] ?: ""
        val fullBody: String = m["fullBody"] ?: ""
        val pleaseSelectOption: String = m["pleaseSelectOption"] ?: ""
        val sets: String = m["sets"] ?: ""
        val reps: String = m["reps"] ?: ""
        val weight: String = m["weight"] ?: ""
        val startWorkout: String = m["startWorkout"] ?: ""
        val nextExercise: String = m["nextExercise"] ?: ""
        val notes: String = m["notes"] ?: ""
        val cancel: String = m["cancel"] ?: ""
        val confirm: String = m["confirm"] ?: ""
        val delete: String = m["delete"] ?: ""
        val edit: String = m["edit"] ?: ""
        val search: String = m["search"] ?: ""
        val noDataYet: String = m["noDataYet"] ?: ""
        val sendRequest: String = m["sendRequest"] ?: ""
        val accept: String = m["accept"] ?: ""
        val reject: String = m["reject"] ?: ""
        val removeFriend: String = m["removeFriend"] ?: ""
        val noFriends: String = m["noFriends"] ?: ""
        val searchUsers: String = m["searchUsers"] ?: ""
        val searchByNameOrId: String = m["searchByNameOrId"] ?: ""
        val incomingRequests: String = m["incomingRequests"] ?: ""
        val yourFriends: String = m["yourFriends"] ?: ""
        val friendRequestSent: String = m["friendRequestSent"] ?: ""
        val feedEmpty: String = m["feedEmpty"] ?: ""
        val workoutCompleted: String = m["workoutCompleted"] ?: ""
        val setSaved: String = m["setSaved"] ?: ""
        val streakLabel: String = m["streakLabel"] ?: ""
        val bestStreak: String = m["bestStreak"] ?: ""
        val badges: String = m["badges"] ?: ""
        val kg: String = m["kg"] ?: ""
        val xp: String = m["xp"] ?: ""
        val max: String = m["max"] ?: ""
        val ok: String = m["ok"] ?: ""
        val lv: String = m["lv"] ?: ""
        val lbs: String = m["lbs"] ?: ""
        val exportCsv: String = m["exportCsv"] ?: ""
        val importCsv: String = m["importCsv"] ?: ""
        val subscription: String = m["subscription"] ?: ""
        val premium: String = m["premium"] ?: ""
        val subscribe: String = m["subscribe"] ?: ""
        val error: String = m["error"] ?: ""
        val retry: String = m["retry"] ?: ""
        val recoveryInfo: String = m["recoveryInfo"] ?: ""
        val recommendedRecovery: String = m["recommendedRecovery"] ?: ""
        val progressChart: String = m["progressChart"] ?: ""
        val weightProgression: String = m["weightProgression"] ?: ""
        val calendarView: String = m["calendarView"] ?: ""
        val allGroups: String = m["allGroups"] ?: ""
        val friendRequestNotificationTitle: String = m["friendRequestNotificationTitle"] ?: ""
        val friendRequestNotificationText: String = m["friendRequestNotificationText"] ?: ""
        val selectLanguage: String = m["selectLanguage"] ?: ""
        val workoutsLabel: String = m["workoutsLabel"] ?: ""
        val currentStreakLabel: String = m["currentStreakLabel"] ?: ""
        val bestStreakLabel: String = m["bestStreakLabel"] ?: ""
        val days: String = m["days"] ?: ""
        val deleteAccount: String = m["deleteAccount"] ?: ""
    val exportData: String = m["exportData"] ?: ""
    val syncSaved: String = m["syncSaved"] ?: ""
    val syncSyncing: String = m["syncSyncing"] ?: ""
    val syncOffline: String = m["syncOffline"] ?: ""
    val syncError: String = m["syncError"] ?: ""
    val suggestedWeight: String = m["suggestedWeight"] ?: ""
    val whyThis: String = m["whyThis"] ?: ""
    val applySuggestion: String = m["applySuggestion"] ?: ""
    val whyTopRangeEasy: String = m["whyTopRangeEasy"] ?: ""
    val whyHighRpe: String = m["whyHighRpe"] ?: ""
    val whyAddReps: String = m["whyAddReps"] ?: ""
    val whyTooHeavy: String = m["whyTooHeavy"] ?: ""
    val whyStalled: String = m["whyStalled"] ?: ""
    val whyBuildReps: String = m["whyBuildReps"] ?: ""
    val whyTopRangeNoRpe: String = m["whyTopRangeNoRpe"] ?: ""
    val portionLabel: String = m["portionLabel"] ?: ""
    val favoriteMeals: String = m["favoriteMeals"] ?: ""
    val saveAsFavorite: String = m["saveAsFavorite"] ?: ""
        val exerciseHistory: String = m["exerciseHistory"] ?: ""
        val favorite: String = m["favorite"] ?: ""
        val savedExercises: String = m["savedExercises"] ?: ""
        val noFavorites: String = m["noFavorites"] ?: ""
        val tapStarToSave: String = m["tapStarToSave"] ?: ""
        val removeFavorite: String = m["removeFavorite"] ?: ""
        val howToGet: String = m["howToGet"] ?: ""
        val addSet: String = m["addSet"] ?: ""
        val estimatedOneRm: String = m["estimatedOneRm"] ?: ""
        val nextSetSuggestion: String = m["nextSetSuggestion"] ?: ""
        val setTypeWarmup: String = m["setTypeWarmup"] ?: ""
        val setTypeWorking: String = m["setTypeWorking"] ?: ""
        val setTypeDrop: String = m["setTypeDrop"] ?: ""
        val setTypeAmrap: String = m["setTypeAmrap"] ?: ""
        val setTypePaused: String = m["setTypePaused"] ?: ""
        val setTypeTempo: String = m["setTypeTempo"] ?: ""
        val rpeLabel: String = m["rpeLabel"] ?: ""
        val messages: String = m["messages"] ?: "Messages"
        val noMessagesYet: String = m["noMessagesYet"] ?: "No messages yet"
        val noUnreadMessages: String = m["noUnreadMessages"] ?: "No unread messages"
        val noReadMessages: String = m["noReadMessages"] ?: "No read messages"
        val msgJustNow: String = m["msgJustNow"] ?: "Just now"
        val msgMinutesAgo: String = m["msgMinutesAgo"] ?: "%d min ago"
        val msgHoursAgo: String = m["msgHoursAgo"] ?: "%d h ago"
        val msgDaysAgo: String = m["msgDaysAgo"] ?: "%d days ago"
        val msgYesterday: String = m["msgYesterday"] ?: "Yesterday"
        val msgEarlier: String = m["msgEarlier"] ?: "Earlier"
        val msgUnreadCount: String = m["msgUnreadCount"] ?: "%d unread"
        val msgFilterAll: String = m["msgFilterAll"] ?: "All"
        val msgFilterUnread: String = m["msgFilterUnread"] ?: "Unread"
        val msgFilterRead: String = m["msgFilterRead"] ?: "Read"
        val msgEmptySubtitle: String = m["msgEmptySubtitle"] ?: "Your inbox is empty"
        val msgClearAllConfirm: String = m["msgClearAllConfirm"] ?: "Delete all messages?"
        val msgViewStats: String = m["msgViewStats"] ?: "View stats"
        val msgStartWorkout: String = m["msgStartWorkout"] ?: "Start workout"
        val msgMarkRead: String = m["msgMarkRead"] ?: "Mark read"
        val workoutPlans: String = m["workoutPlans"] ?: "Workout Plans"
        val noWorkoutPlans: String = m["noWorkoutPlans"] ?: "No plans yet"
        val createYourFirstPlan: String = m["createYourFirstPlan"] ?: "Create your first workout plan"
        val searchAllExercises: String = m["searchAllExercises"] ?: "Search all exercises"
        val results: String = m["results"] ?: "results"
        val workoutDeleted: String = m["workoutDeleted"] ?: "Workout deleted"
        val createPlan: String = m["createPlan"] ?: "Create Plan"
        val planName: String = m["planName"] ?: "Plan Name"
        val planDescription: String = m["planDescription"] ?: "Description"
        val daysPerWeek: String = m["daysPerWeek"] ?: "Days / week"
        val addExercise: String = m["addExercise"] ?: "Add Exercise"
        val sharePlan: String = m["sharePlan"] ?: "Share Plan"
        val sharedWithYou: String = m["sharedWithYou"] ?: "Shared with you"
        val planShared: String = m["planShared"] ?: "wants to share a workout plan with you"
        val importPlan: String = m["importPlan"] ?: "Import Plan"
        val noPlansYet: String = m["noPlansYet"] ?: "No plans yet"
        val createFirstPlan: String = m["createFirstPlan"] ?: "Create your first workout plan"
        val messageDeleted: String = m["messageDeleted"] ?: ""
        val markAllRead: String = m["markAllRead"] ?: "Mark all read"
        val clearAll: String = m["clearAll"] ?: "Clear all"
        val notificationDeleted: String = m["notificationDeleted"] ?: "Notification deleted"
        val exerciseNotes: String = m["exerciseNotes"] ?: ""
        val saveNotes: String = m["saveNotes"] ?: ""
        val volume: String = m["volume"] ?: ""
        val maxWeight: String = m["maxWeight"] ?: ""
        val maxReps: String = m["maxReps"] ?: ""
        val maxSet: String = m["maxSet"] ?: ""
        val today: String = m["today"] ?: ""
        val thisWeek: String = m["thisWeek"] ?: ""
        val thisMonth: String = m["thisMonth"] ?: ""
        val totalVolumeLabel: String = m["totalVolumeLabel"] ?: ""
        val guest: String = m["guest"] ?: ""
        val loginWithGoogle: String = m["loginWithGoogle"] ?: ""
        val loginWithFacebook: String = m["loginWithFacebook"] ?: ""
        val close: String = m["close"] ?: ""
        val profile: String = m["profile"] ?: ""
        val appTagline: String = m["appTagline"] ?: ""
        val or: String = m["or"] ?: ""
        val dark: String = m["dark"] ?: ""
        val light: String = m["light"] ?: ""
        val system: String = m["system"] ?: ""
        val selectTheme: String = m["selectTheme"] ?: ""
        val settingsAndMore: String = m["settingsAndMore"] ?: ""
        val muscleGroups: String = m["muscleGroups"] ?: ""
        val features: String = m["features"] ?: ""
        val activity: String = m["activity"] ?: ""
        val tools: String = m["tools"] ?: ""
        val englishUS: String = m["englishUS"] ?: ""
        val romana: String = m["romana"] ?: ""
        val russkiy: String = m["russkiy"] ?: ""
        val ukrainska: String = m["ukrainska"] ?: ""
        val francais: String = m["francais"] ?: ""
        val deutsch: String = m["deutsch"] ?: ""
        val espanol: String = m["espanol"] ?: ""
        val italiano: String = m["italiano"] ?: ""
        val turkce: String = m["turkce"] ?: ""
        val portugues: String = m["portugues"] ?: ""
        val polski: String = m["polski"] ?: ""
        val add: String = m["add"] ?: ""
        val demoExercise: String = m["demoExercise"] ?: ""
        val prAndVolume: String = m["prAndVolume"] ?: ""
        val start: String = m["start"] ?: ""
        val noSavedSetsYet: String = m["noSavedSetsYet"] ?: ""
        val lastTime: String = m["lastTime"] ?: "last time"
        val setDone: String = m["setDone"] ?: "Set done"
        val editSet: String = m["editSet"] ?: ""
        val exercises: String = m["exercises"] ?: ""
        val recovered: String = m["recovered"] ?: ""
        val almostRecovered: String = m["almostRecovered"] ?: ""
        val moderate: String = m["moderate"] ?: ""
        val tired: String = m["tired"] ?: ""
        val exhausted: String = m["exhausted"] ?: ""
        val fatigue: String = m["fatigue"] ?: ""
        val chooseMuscleGroup: String = m["chooseMuscleGroup"] ?: ""
        val noExercisesFound: String = m["noExercisesFound"] ?: ""
        val tryDifferentFilter: String = m["tryDifferentFilter"] ?: ""
        val voiceSearch: String = m["voiceSearch"] ?: ""
        val voiceSearchError: String = m["voiceSearchError"] ?: ""
        val monthlyProgress: String = m["monthlyProgress"] ?: ""
        val completeWorkoutsToSee: String = m["completeWorkoutsToSee"] ?: ""
        val jan: String = m["jan"] ?: ""
        val feb: String = m["feb"] ?: ""
        val mar: String = m["mar"] ?: ""
        val apr: String = m["apr"] ?: ""
        val may: String = m["may"] ?: ""
        val jun: String = m["jun"] ?: ""
        val jul: String = m["jul"] ?: ""
        val aug: String = m["aug"] ?: ""
        val sep: String = m["sep"] ?: ""
        val oct: String = m["oct"] ?: ""
        val nov: String = m["nov"] ?: ""
        val dec: String = m["dec"] ?: ""
        val mon: String = m["mon"] ?: ""
        val tue: String = m["tue"] ?: ""
        val wed: String = m["wed"] ?: ""
        val thu: String = m["thu"] ?: ""
        val fri: String = m["fri"] ?: ""
        val sat: String = m["sat"] ?: ""
        val sun: String = m["sun"] ?: ""
        val noWorkouts: String = m["noWorkouts"] ?: ""
        val monthlyDetails: String = m["monthlyDetails"] ?: ""
        val month: String = m["month"] ?: ""
        val subscribeNow: String = m["subscribeNow"] ?: ""
        val premiumFeature: String = m["premiumFeature"] ?: ""
        val subscribersOnly: String = m["subscribersOnly"] ?: ""
        val choosePlan: String = m["choosePlan"] ?: ""
        val youAreSubscribed: String = m["youAreSubscribed"] ?: ""
        val unlockPremiumTitle: String = m["unlockPremiumTitle"] ?: ""
        val unlockPremiumSubtitle: String = m["unlockPremiumSubtitle"] ?: ""
        val freePlan: String = m["freePlan"] ?: ""
        val permanentPlan: String = m["permanentPlan"] ?: ""
        val lifetimeAccess: String = m["lifetimeAccess"] ?: ""
        val restorePurchase: String = m["restorePurchase"] ?: ""
        val watchAdToUnlock: String = m["watchAdToUnlock"] ?: ""
        val unlockedForMinutes: String = m["unlockedForMinutes"] ?: ""
        val currentPlan: String = m["currentPlan"] ?: ""
        val bestValue: String = m["bestValue"] ?: ""
        val mostPopular: String = m["mostPopular"] ?: ""
        val perMonth: String = m["perMonth"] ?: ""
        val perYear: String = m["perYear"] ?: ""
        val oneTimePayment: String = m["oneTimePayment"] ?: ""
        val upgradeToUnlock: String = m["upgradeToUnlock"] ?: ""
        val buyNow: String = m["buyNow"] ?: ""
        val free: String = m["free"] ?: ""
        val purchaseSuccess: String = m["purchaseSuccess"] ?: ""
        val purchaseFailed: String = m["purchaseFailed"] ?: ""
        val purchaseCancelled: String = m["purchaseCancelled"] ?: ""
        val restoreSuccess: String = m["restoreSuccess"] ?: ""
        val noPurchasesToRestore: String = m["noPurchasesToRestore"] ?: ""
        val adUnlockSuccess: String = m["adUnlockSuccess"] ?: ""
        val adNotReady: String = m["adNotReady"] ?: ""
        val dailyAdLimitReached: String = m["dailyAdLimitReached"] ?: ""
        val cancelAnytime: String = m["cancelAnytime"] ?: ""
        val workoutAnalytics: String = m["workoutAnalytics"] ?: ""
        val muscleRecovery: String = m["muscleRecovery"] ?: ""
        val waterReminderTitle: String = m["waterReminderTitle"] ?: ""
        val waterReminderText: String = m["waterReminderText"] ?: ""
        val selectTime: String = m["selectTime"] ?: ""
        val forearms: String = m["forearms"] ?: ""
        val neckAndTraps: String = m["neckAndTraps"] ?: ""
        val welcome: String = m["welcome"] ?: ""
        val athlete: String = m["athlete"] ?: ""
        val biometricTracking: String = m["biometricTracking"] ?: ""
        val addMeasurement: String = m["addMeasurement"] ?: ""
        val bodyFat: String = m["bodyFat"] ?: ""
        val waistCirc: String = m["waistCirc"] ?: ""
        val hipsCirc: String = m["hipsCirc"] ?: ""
        val thighsCirc: String = m["thighsCirc"] ?: ""
        val chestCirc: String = m["chestCirc"] ?: ""
        val armsCirc: String = m["armsCirc"] ?: ""
        val noMeasurements: String = m["noMeasurements"] ?: ""
        val weeksAgo: String = m["weeksAgo"] ?: ""
        val cm: String = m["cm"] ?: ""
        val percent: String = m["percent"] ?: ""
        val deleteMeasurement: String = m["deleteMeasurement"] ?: ""
        val biometricHistory: String = m["biometricHistory"] ?: ""
        val weightChart: String = m["weightChart"] ?: ""
        val bodyFatChart: String = m["bodyFatChart"] ?: ""
        val circumferenceChart: String = m["circumferenceChart"] ?: ""
        val biometricReminderTitle: String = m["biometricReminderTitle"] ?: ""
        val biometricReminderText: String = m["biometricReminderText"] ?: ""
        val streakChannelName: String = m["streakChannelName"] ?: ""
        val streakReminderTitle: String = m["streakReminderTitle"] ?: ""
        val streakReminderText: String = m["streakReminderText"] ?: ""
        val welcomeSoundLabel: String = m["welcomeSoundLabel"] ?: ""
        val foodJournal: String = m["foodJournal"] ?: ""
        val dailyIntake: String = m["dailyIntake"] ?: ""
        val bio: String = m["bio"] ?: ""
        val currentPassword: String = m["currentPassword"] ?: ""
        val newPassword: String = m["newPassword"] ?: ""
        val confirmNewPassword: String = m["confirmNewPassword"] ?: ""
        val changeLabel: String = m["changeLabel"] ?: ""
        val currentPasswordRequired: String = m["currentPasswordRequired"] ?: ""
        val passwordTooShort: String = m["passwordTooShort"] ?: ""
        val enterPasswordToConfirm: String = m["enterPasswordToConfirm"] ?: ""
        val passwordRequiredToDelete: String = m["passwordRequiredToDelete"] ?: ""
        val lowLabel: String = m["lowLabel"] ?: ""
        val highLabel: String = m["highLabel"] ?: ""
        val newChat: String = m["newChat"] ?: ""
        val serverSettings: String = m["serverSettings"] ?: ""
        val deloadWhyTitle: String = m["deloadWhyTitle"] ?: ""
        val deloadWhyBody: String = m["deloadWhyBody"] ?: ""
        val deloadDuration: String = m["deloadDuration"] ?: ""
        val deload1Week: String = m["deload1Week"] ?: ""
        val deload2Weeks: String = m["deload2Weeks"] ?: ""
        val deloadReduction: String = m["deloadReduction"] ?: ""
        val deloadCompound: String = m["deloadCompound"] ?: ""
        val deloadNoHistory: String = m["deloadNoHistory"] ?: ""
        val editRestDay: String = m["editRestDay"] ?: ""
        val deloadDayOf: String = m["deloadDayOf"] ?: ""

        // ── Rest & Deload hub (Yoga / Stretch / Walk / Breathe / Sleep / Plan) ──
        val restHubSubtitle: String = m["restHubSubtitle"] ?: "Yoga, stretch, breathe and sleep — active recovery for today"
        val restBreathe: String = m["restBreathe"] ?: "Breathe"
        val boxBreathing: String = m["boxBreathing"] ?: "Box breathing 4-4-4"
        val restInhale: String = m["restInhale"] ?: "Inhale"
        val restHold: String = m["restHold"] ?: "Hold"
        val restExhale: String = m["restExhale"] ?: "Exhale"
        val restCycle: String = m["restCycle"] ?: "Cycle"
        val restCycles: String = m["restCycles"] ?: "cycles"
        val restYoga: String = m["restYoga"] ?: "Yoga"
        val restStretch: String = m["restStretch"] ?: "Stretch"
        val restSleep: String = m["restSleep"] ?: "Sleep"
        val restPlan: String = m["restPlan"] ?: "Plan"
        val restGuided: String = m["restGuided"] ?: "guided"
        val remainingLabel: String = m["remainingLabel"] ?: "left"
        val planSubtitle: String = m["planSubtitle"] ?: "Deload week · -50% volume · rest days"
        val sleepSubtitle: String = m["sleepSubtitle"] ?: "Last night from your watch"
        val sleepLastNight: String = m["sleepLastNight"] ?: "Last night"
        val sleepStages: String = m["sleepStages"] ?: "Stages"
        val sleepDeep: String = m["sleepDeep"] ?: "Deep"
        val sleepRem: String = m["sleepRem"] ?: "REM"
        val sleepLight: String = m["sleepLight"] ?: "Light"
        val sleepAwake: String = m["sleepAwake"] ?: "Awake"
        val sleepGoal: String = m["sleepGoal"] ?: "Sleep goal"
        val sleepLoading: String = m["sleepLoading"] ?: "Reading last night…"
        val sleepNoData: String = m["sleepNoData"] ?: "No sleep session found. Open your watch app and sync it with Health Connect."
        val sleepUnavailable: String = m["sleepUnavailable"] ?: "Health Connect isn't available on this device."
        val sleepUpdateRequired: String = m["sleepUpdateRequired"] ?: "Update Health Connect to read sleep data."
        val sleepOpenStore: String = m["sleepOpenStore"] ?: "Open Play Store"
        val sleepInstallHealthConnect: String = m["sleepInstallHealthConnect"] ?: "Install Health Connect"
        val sleepPermissionHint: String = m["sleepPermissionHint"] ?: "Allow sleep access to see how last night went and when you fell asleep."
        val sleepConnect: String = m["sleepConnect"] ?: "Connect Health Connect"
        val sleepRefresh: String = m["sleepRefresh"] ?: "Refresh"
        val sleepAdviceShort: String = m["sleepAdviceShort"] ?: "Under 6 hours — treat today as a recovery day: light yoga and breathing."
        val sleepAdviceOk: String = m["sleepAdviceOk"] ?: "Decent night — keep today's intensity moderate."
        val sleepAdviceGood: String = m["sleepAdviceGood"] ?: "Solid night — you can train as planned."
        val sessionComplete: String = m["sessionComplete"] ?: "Session complete"
        val breatheHint: String = m["breatheHint"] ?: "Follow the circle: inhale as it grows, exhale as it shrinks"
        val nextRestDayShort: String = m["nextRestDayShort"] ?: "Next rest"
        val gpsSearching: String = m["gpsSearching"] ?: ""
        val gpsError: String = m["gpsError"] ?: ""
        val running: String = m["running"] ?: ""
        val cycling: String = m["cycling"] ?: ""
        val walking: String = m["walking"] ?: ""
        val routePoints: String = m["routePoints"] ?: ""
        val paused: String = m["paused"] ?: ""
        val steps: String = m["steps"] ?: ""
        val timerFinished: String = m["timerFinished"] ?: ""
        val timeToStartNextSet: String = m["timeToStartNextSet"] ?: ""
        val scan: String = m["scan"] ?: ""
        val scanBarcode: String = m["scanBarcode"] ?: "Scan barcode"
        val scanFoodAi: String = m["scanFoodAi"] ?: "Scan food with AI"
        val scanning: String = m["scanning"] ?: ""
        val scanBarcodeHelp: String = m["scanBarcodeHelp"] ?: ""
        val noFoodEntries: String = m["noFoodEntries"] ?: ""
        val todaysMacros: String = m["todaysMacros"] ?: ""
        val caloriesLabel: String = m["caloriesLabel"] ?: ""
        val stepsLabel: String = m["stepsLabel"] ?: ""
        val activeTimeLabel: String = m["activeTimeLabel"] ?: ""
        val proteinLabel: String = m["proteinLabel"] ?: ""
        val carbsLabel: String = m["carbsLabel"] ?: ""
        val fatLabel: String = m["fatLabel"] ?: ""
        val breakfast: String = m["breakfast"] ?: ""
        val lunch: String = m["lunch"] ?: ""
        val dinner: String = m["dinner"] ?: ""
        val snack: String = m["snack"] ?: ""
        val drinks: String = m["drinks"] ?: ""
        val selectMealType: String = m["selectMealType"] ?: ""
        val foodName: String = m["foodName"] ?: ""
        val brandLabel: String = m["brandLabel"] ?: ""
        val fiber: String = m["fiber"] ?: ""
        val searchFood: String = m["searchFood"] ?: ""
        val foodSearchHint: String = m["foodSearchHint"] ?: ""
        val quantity: String = m["quantity"] ?: ""
        val gramsShort: String = m["gramsShort"] ?: "g"
        val piecesShort: String = m["piecesShort"] ?: "pcs"
        val addToJournal: String = m["addToJournal"] ?: ""
        val manualEntryMode: String = m["manualEntryMode"] ?: ""
        val noFoodFound: String = m["noFoodFound"] ?: ""
        val enterManually: String = m["enterManually"] ?: ""
        val per100g: String = m["per100g"] ?: "per 100g"
        val perPiece: String = m["perPiece"] ?: "per piece"
        val aiTrainer: String = m["aiTrainer"] ?: ""
        val aiTrainerWelcome: String = m["aiTrainerWelcome"] ?: ""
        val aiTrainerHistory: String = m["aiTrainerHistory"] ?: ""
        val noHistoryYet: String = m["noHistoryYet"] ?: ""
        val current: String = m["current"] ?: ""
        val aiTrainerHint: String = m["aiTrainerHint"] ?: ""
        // Hint flotant de la bucla AI Trainer (app open): scurt, prietenos.
        val aiBubbleHint: String = m["aiBubbleHint"] ?: ""
        val askAiTrainer: String = m["askAiTrainer"] ?: ""
        val aiSuggestion1: String = m["aiSuggestion1"] ?: ""
        val aiSuggestion2: String = m["aiSuggestion2"] ?: ""
        val aiSuggestion3: String = m["aiSuggestion3"] ?: ""
        val aiSuggestion4: String = m["aiSuggestion4"] ?: ""
        val mottoMessages: List<String> = listOf(
            m["motto1"] ?: "", m["motto2"] ?: "", m["motto3"] ?: "", m["motto4"] ?: "",
            m["motto5"] ?: "", m["motto6"] ?: "", m["motto7"] ?: "", m["motto8"] ?: "",
            m["motto9"] ?: "", m["motto10"] ?: "", m["motto11"] ?: "", m["motto12"] ?: "",
            m["motto13"] ?: "", m["motto14"] ?: "", m["motto15"] ?: "", m["motto16"] ?: "",
            m["motto17"] ?: "", m["motto18"] ?: "", m["motto19"] ?: "", m["motto20"] ?: ""
        )
        val goodMorning: String = m["goodMorning"] ?: ""
        val goodAfternoon: String = m["goodAfternoon"] ?: ""
        val goodEvening: String = m["goodEvening"] ?: ""
        val readyForTraining: String = m["readyForTraining"] ?: ""
        val daysConsecutive: String = m["daysConsecutive"] ?: ""
        val todaysWorkout: String = m["todaysWorkout"] ?: ""
        val seeTodaysExercises: String = m["seeTodaysExercises"] ?: "See today's exercises"
        val todayYouRest: String = m["todayYouRest"] ?: ""
        val restDayMessage: String = m["restDayMessage"] ?: ""
        val restDayTip: String = m["restDayTip"] ?: ""
        val dayLabel: String = m["dayLabel"] ?: ""
        val ofCycle: String = m["ofCycle"] ?: ""
        val howDoYouFeel: String = m["howDoYouFeel"] ?: ""
        val moodTiredSubtitle: String = m["moodTiredSubtitle"] ?: "Take it easy today"
        val moodNormalSubtitle: String = m["moodNormalSubtitle"] ?: "Keep your rhythm"
        val moodEnergeticSubtitle: String = m["moodEnergeticSubtitle"] ?: "Power day"
        val tiredLabel: String = m["tiredLabel"] ?: ""
        val normalLabel: String = m["normalLabel"] ?: ""
        val energeticLabel: String = m["energeticLabel"] ?: ""
        val prTargetLabel: String = m["prTargetLabel"] ?: ""
        val moodTiredTitle: String = m["moodTiredTitle"] ?: ""
        val moodTiredBody: String = m["moodTiredBody"] ?: ""
        val moodEnergicTitle: String = m["moodEnergicTitle"] ?: ""
        val moodEnergicBody: String = m["moodEnergicBody"] ?: ""
        val moodRestSubtitle: String = m["moodRestSubtitle"] ?: "Rest day — today's workout stays the same"
        val moodRestTitle: String = m["moodRestTitle"] ?: "Recovery"
        val moodRestBody: String = m["moodRestBody"] ?: ""
        val moodDeloadTitle: String = m["moodDeloadTitle"] ?: "Several low-energy days"
        val moodDeloadBody: String = m["moodDeloadBody"] ?: ""
        val moodSwipeHint: String = m["moodSwipeHint"] ?: "Swipe for more tips"
        val technicalTip: String = m["technicalTip"] ?: ""
        val weeklySummary: String = m["weeklySummary"] ?: "Weekly Summary"
        val lastWeekLabel: String = m["lastWeekLabel"] ?: "last week"
        val goalLabel: String = m["goalLabel"] ?: "Goal Tip"
        val volumeLabel: String = m["volumeLabel"] ?: "Volume"
        val topExerciseLabel: String = m["topExerciseLabel"] ?: "Top Exercise"
        val nutritionLabel: String = m["nutritionLabel"] ?: "Nutrition"
        val motivationLabel: String = m["motivationLabel"] ?: "Motivation"
        val gpsCardioMap: String = m["gpsCardioMap"] ?: ""
        val startTracking: String = m["startTracking"] ?: ""
        // ── Provocări lunare ──
        val monthlyChallengesTitle: String = m["monthlyChallengesTitle"] ?: "Provocari lunare"
        val monthlyChallengesSubtitle: String = m["monthlyChallengesSubtitle"] ?: "5 provocari noi in fiecare luna"
        val challengeStrengthTitle: String = m["challengeStrengthTitle"] ?: "Forta (Push/Pull/Legs)"
        val challengeStrengthDesc: String = m["challengeStrengthDesc"] ?: "Alege un split (Push, Pull sau Legs) si acumuleaza 1000 de repetari in 30 de zile."
        val challengeHypertrophyTitle: String = m["challengeHypertrophyTitle"] ?: "30 Days Challenge - Hypertrophy & Volume"
        val challengeHypertrophyDesc: String = m["challengeHypertrophyDesc"] ?: "Completeaza antrenamente de hipertrofie 30 de zile la rand."
        val challengeCardioEnduranceTitle: String = m["challengeCardioEnduranceTitle"] ?: "30 Days Challenge - Cardio & Endurance"
        val challengeCardioEnduranceDesc: String = m["challengeCardioEnduranceDesc"] ?: "Completeaza 30 de zile de cardio (minim 20 min/zi)."
        val challengeStepsTitle: String = m["challengeStepsTitle"] ?: "10.000 pasi zilnic"
        val challengeStepsDesc: String = m["challengeStepsDesc"] ?: "Mentine o medie de minimum 10.000 de pasi in fiecare zi timp de 30 de zile."
        val challengeKmTitle: String = m["challengeKmTitle"] ?: "100 km intr-o luna"
        val challengeKmDesc: String = m["challengeKmDesc"] ?: "Parcurge 100 de kilometri prin alergare sau mers alert in 30 de zile."
        val joinChallenge: String = m["joinChallenge"] ?: "Join"
        val enrolledChallenge: String = m["enrolledChallenge"] ?: "Inscris"
        val chooseSplit: String = m["chooseSplit"] ?: "Alege split-ul"
        val startCamera: String = m["startCamera"] ?: "Porneste Camera AI"
        val addManual: String = m["addManual"] ?: "Adauga manual"
        val syncSteps: String = m["syncSteps"] ?: "Sincronizeaza pasii"
        val syncKm: String = m["syncKm"] ?: "Sincronizeaza km"
        val challengeCalendar: String = m["challengeCalendar"] ?: "Calendar"
        val verifiedAI: String = m["verifiedAI"] ?: "Verificat AI"
        val viewAllChallenges: String = m["viewAllChallenges"] ?: "Vezi toate provocarile"
        val contact: String = m["contact"] ?: "Contact"
        val contactInfo: String = m["contactInfo"] ?: "Information"
        val contactSendMessage: String = m["contactSendMessage"] ?: "Send a message"
        val contactName: String = m["contactName"] ?: "Name"
        val contactMessage: String = m["contactMessage"] ?: "Message"
        val contactSend: String = m["contactSend"] ?: "Send"
        val contactMessageSent: String = m["contactMessageSent"] ?: "Message sent"
        val contactThankYou: String = m["contactThankYou"] ?: "Thank you! We will contact you soon."
        val contactNameRequired: String = m["contactNameRequired"] ?: "Name is required."
        val contactEmailInvalid: String = m["contactEmailInvalid"] ?: "Invalid e-mail."
        val contactMessageMin: String = m["contactMessageMin"] ?: "Minimum 10 characters."
        val friendProfileTitle: String = m["friendProfileTitle"] ?: "Profile"
        val chatEmpty: String = m["chatEmpty"] ?: "No messages yet. Say hi! 👋"
        val chatTitle: String = m["chatTitle"] ?: "Chat"
        val typeMessage: String = m["typeMessage"] ?: "Type a message..."
        val send: String = m["send"] ?: "Send"
        val lastActivity: String = m["lastActivity"] ?: "Last active"
        val totalVolume: String = m["totalVolume"] ?: "Total volume"
        val inviteToChallenge: String = m["inviteToChallenge"] ?: "Challenge"
        val inviteChallengeMessage: String = m["inviteChallengeMessage"] ?: "🏆 I challenge you to {challenge}!"
        val removeFriendConfirmTitle: String = m["removeFriendConfirmTitle"] ?: "Remove friend?"
        val removeFriendConfirmText: String = m["removeFriendConfirmText"] ?: "This will remove {name} from your friends."
        val youLabel: String = m["youLabel"] ?: "You"
        val noChallengeRanking: String = m["noChallengeRanking"] ?: "You are not both in a challenge this month."
        val chatNotificationTitle: String = m["chatNotificationTitle"] ?: "New message"
        val chatNotificationText: String = m["chatNotificationText"] ?: "{name} sent you a message."
        val readLabel: String = m["readLabel"] ?: "Read"
        val servingLabel: String = m["servingLabel"] ?: "SERVING"
        val drinkLabel: String = m["drinkLabel"] ?: "Drink"
        val rhythmLabel: String = m["rhythmLabel"] ?: "Rhythm"
        val glassEveryHourTip: String = m["glassEveryHourTip"] ?: "A glass every hour helps you stay on track."
        // ── Card poster provocări lunare ──
        val challengeLabel: String = m["challengeLabel"] ?: "CHALLENGE"
        val challenge30Days: String = m["challenge30Days"] ?: "30 DAYS"
        val challengeMembersIn: String = m["challengeMembersIn"] ?: "members already in"
        val challengeCommunity: String = m["challengeCommunity"] ?: "Build with the community"
        val challengeJoin: String = m["challengeJoin"] ?: "JOIN"
        val challengeJoined: String = m["challengeJoined"] ?: "JOINED"
        val challengeProgram: String = m["challengeProgram"] ?: "Program"
        val challengeMembersWord: String = m["challengeMembersWord"] ?: "members"
        val challengeDayWord: String = m["challengeDayWord"] ?: "Day"
        val challengeRepsWord: String = m["challengeRepsWord"] ?: "reps"
        val challengeDaysWord: String = m["challengeDaysWord"] ?: "days"
        val challengeStepsWord: String = m["challengeStepsWord"] ?: "steps"
        val challengeKmWord: String = m["challengeKmWord"] ?: "km"
        val challengeSecWord: String = m["challengeSecWord"] ?: "sec"
        // Titluri
        val chStrengthTitle: String = m["chStrengthTitle"] ?: "Strength Triad"
        val chHypertrophyTitle: String = m["chHypertrophyTitle"] ?: "Hypertrophy & Volume"
        val chCardioTitle: String = m["chCardioTitle"] ?: "Cardio & Endurance"
        val chSquatsTitle: String = m["chSquatsTitle"] ?: "Squats & Strength"
        val chCoreTitle: String = m["chCoreTitle"] ?: "Core & Control"
        // Tagline (roșu)
        val chStrengthTagline: String = m["chStrengthTagline"] ?: "Show up. Level up."
        val chHypertrophyTagline: String = m["chHypertrophyTagline"] ?: "Hypertrophy & Volume"
        val chCardioTagline: String = m["chCardioTagline"] ?: "Cardio & Endurance"
        val chSquatsTagline: String = m["chSquatsTagline"] ?: "Squats & Strength"
        val chCoreTagline: String = m["chCoreTagline"] ?: "Core & Control"
        // Descrieri
        val chStrengthDesc: String = m["chStrengthDesc"] ?: "Push your limits. Build consistency. One workout at a time."
        val chHypertrophyDesc: String = m["chHypertrophyDesc"] ?: "Train with intent. Build muscle. Make every set count."
        val chCardioDesc: String = m["chCardioDesc"] ?: "Push your pace. Build endurance. Go further every day."
        val chSquatsDesc: String = m["chSquatsDesc"] ?: "Build your base. Find your strength. Make every rep count."
        val chCoreDesc: String = m["chCoreDesc"] ?: "Own your movement. Build stability. Get stronger from the center."
        // Features 01 / 02 / 03
        val chStrengthF1: String = m["chStrengthF1"] ?: "Daily workouts"
        val chStrengthF2: String = m["chStrengthF2"] ?: "Bodyweight training"
        val chStrengthF3: String = m["chStrengthF3"] ?: "All levels"
        val chHypertrophyF1: String = m["chHypertrophyF1"] ?: "Progressive overload"
        val chHypertrophyF2: String = m["chHypertrophyF2"] ?: "Training volume"
        val chHypertrophyF3: String = m["chHypertrophyF3"] ?: "Smart recovery"
        val chCardioF1: String = m["chCardioF1"] ?: "Steady progress"
        val chCardioF2: String = m["chCardioF2"] ?: "Interval training"
        val chCardioF3: String = m["chCardioF3"] ?: "Active recovery"
        val chSquatsF1: String = m["chSquatsF1"] ?: "Perfect your form"
        val chSquatsF2: String = m["chSquatsF2"] ?: "Daily progress"
        val chSquatsF3: String = m["chSquatsF3"] ?: "Stronger lower body"
        val chCoreF1: String = m["chCoreF1"] ?: "Core stability"
        val chCoreF2: String = m["chCoreF2"] ?: "Controlled movement"
        val chCoreF3: String = m["chCoreF3"] ?: "Total strength"
        // Footer
        val chStrengthFooter: String = m["chStrengthFooter"] ?: "30 days. One stronger you."
        val chHypertrophyFooter: String = m["chHypertrophyFooter"] ?: "30 days. More volume. Stronger habits."
        val chCardioFooter: String = m["chCardioFooter"] ?: "30 days. More stamina. Stronger habits."
        val chSquatsFooter: String = m["chSquatsFooter"] ?: "30 days. Deeper squats. Stronger habits."
        val chCoreFooter: String = m["chCoreFooter"] ?: "30 days. More control. Stronger habits."
        val leaderboardRank: String = m["leaderboardRank"] ?: "#"
        val leaderboardYou: String = m["leaderboardYou"] ?: "You"
        val leaderboardMembers: String = m["leaderboardMembers"] ?: "participants"
        val leaderboardEmpty: String = m["leaderboardEmpty"] ?: "No participants yet"
        val leaderboardFriends: String = m["leaderboardFriends"] ?: "Friends"
        val leaderboardAll: String = m["leaderboardAll"] ?: "Everyone"
        val viewLeaderboard: String = m["viewLeaderboard"] ?: "View leaderboard"
        val challengeStreakWord: String = m["challengeStreakWord"] ?: "streak"
        // Program
        val progTriadTitle: String = m["progTriadTitle"] ?: "Strength Triad"
        val progTriadDesc: String = m["progTriadDesc"] ?: "1,000 push-ups, 500 dips and 300 pull-ups in 30 days. Split the reps however you like."
        val progPyramidTitle: String = m["progPyramidTitle"] ?: "14-day pyramid"
        val progPyramidDesc: String = m["progPyramidDesc"] ?: "Day 1: 10 reps. Add 5 each day until you reach 75 on day 14."
        val progPlankTitle: String = m["progPlankTitle"] ?: "5-minute plank"
        val progPlankDesc: String = m["progPlankDesc"] ?: "Start with 45 seconds and add 10 seconds daily until you reach 5 minutes."
        val progTest100Title: String = m["progTest100Title"] ?: "The 100 test"
        val progTest100Desc: String = m["progTest100Desc"] ?: "100 reps a day for 21 days, in as many sets as you need."
        val progGvtTitle: String = m["progGvtTitle"] ?: "10x10 week"
        val progGvtDesc: String = m["progGvtDesc"] ?: "7 days: 10 sets x 10 reps at 60% of your max, one muscle group per day."
        val progDropSetTitle: String = m["progDropSetTitle"] ?: "Extreme drop set"
        val progDropSetDesc: String = m["progDropSetDesc"] ?: "Final exercise: 3 consecutive weight drops with no rest."
        val progLinearTitle: String = m["progLinearTitle"] ?: "Linear progression"
        val progLinearDesc: String = m["progLinearDesc"] ?: "Add 2.5 kg each week to three chosen compound lifts."
        val progStepsTitle: String = m["progStepsTitle"] ?: "10,000 steps daily"
        val progStepsDesc: String = m["progStepsDesc"] ?: "At least 10,000 steps every day, 30 days without missing one."
        val prog100kmTitle: String = m["prog100kmTitle"] ?: "100 km in a month"
        val prog100kmDesc: String = m["prog100kmDesc"] ?: "Running or brisk walking: 100 km in 30 days (about 3.3 km a day)."
        val progTabataTitle: String = m["progTabataTitle"] ?: "Daily Tabata"
        val progTabataDesc: String = m["progTabataDesc"] ?: "14 days: 8 rounds of 20 seconds max effort and 10 seconds rest."
        val progSquatPyramidTitle: String = m["progSquatPyramidTitle"] ?: "14-day pyramid"
        val progSquatPyramidDesc: String = m["progSquatPyramidDesc"] ?: "Squats: 10 reps on day 1, +5 each day until 75 on day 14."
        val progSquatTestTitle: String = m["progSquatTestTitle"] ?: "The 100 test"
        val progSquatTestDesc: String = m["progSquatTestDesc"] ?: "100 squats a day for 21 days, in as many sets as you need."
        val progFormTitle: String = m["progFormTitle"] ?: "Perfect form"
        val progFormDesc: String = m["progFormDesc"] ?: "Controlled tempo, full range and knees tracking over your toes."
        val progCoreStabilityTitle: String = m["progCoreStabilityTitle"] ?: "Core stability"
        val progCoreStabilityDesc: String = m["progCoreStabilityDesc"] ?: "Dead bug, bird dog and hollow hold: 3 sets of each, daily."
        val progCoreControlTitle: String = m["progCoreControlTitle"] ?: "Control & breathing"
        val progCoreControlDesc: String = m["progCoreControlDesc"] ?: "Slow movement, braced core and controlled breathing on every rep."
        val pauseTracking: String = m["pauseTracking"] ?: ""
        val resumeTracking: String = m["resumeTracking"] ?: ""
        val distance: String = m["distance"] ?: ""
        val pace: String = m["pace"] ?: ""
        val avgSpeed: String = m["avgSpeed"] ?: "Avg speed"
        val avgPace: String = m["avgPace"] ?: "Avg pace"
        val metricsLabel: String = m["metricsLabel"] ?: "Metrics"
        val pulse: String = m["pulse"] ?: "Pulse"
        val heartRateMin: String = m["heartRateMin"] ?: "Min"
        val heartRateMax: String = m["heartRateMax"] ?: "Max"
        val connectWatch: String = m["connectWatch"] ?: "Connect watch"
        val connectWatchHint: String = m["connectWatchHint"] ?: "Heart rate is measured only when a watch is connected through Health Connect."
        val noHeartRateData: String = m["noHeartRateData"] ?: "No heart rate data yet."
        val speed: String = m["speed"] ?: ""
        val duration: String = m["duration"] ?: ""
        val savedRoutes: String = m["savedRoutes"] ?: ""
        val noSavedRoutes: String = m["noSavedRoutes"] ?: ""
        val routeName: String = m["routeName"] ?: ""
        val saveRoute: String = m["saveRoute"] ?: ""
        val deleteRoute: String = m["deleteRoute"] ?: ""
        val locationPermissionRequired: String = m["locationPermissionRequired"] ?: ""
        val gpsDisabledTitle: String = m["gpsDisabledTitle"] ?: ""
        val gpsDisabledMessage: String = m["gpsDisabledMessage"] ?: ""
        val openSettings: String = m["openSettings"] ?: ""
        val restDaysTitle: String = m["restDaysTitle"] ?: ""
        val restDaysSubtitle: String = m["restDaysSubtitle"] ?: ""
        val deloadWeek: String = m["deloadWeek"] ?: ""
        val recoverySchedule: String = m["recoverySchedule"] ?: ""
        val stretching: String = m["stretching"] ?: ""
        val lightYoga: String = m["lightYoga"] ?: ""
        val foamRolling: String = m["foamRolling"] ?: ""
        val nextRestDay: String = m["nextRestDay"] ?: ""
        val muscleNeedsRest: String = m["muscleNeedsRest"] ?: ""
        val deloadInfo: String = m["deloadInfo"] ?: ""
        val suggestedActivities: String = m["suggestedActivities"] ?: ""
        val activeRecovery: String = m["activeRecovery"] ?: ""
        val lightWalk: String = m["lightWalk"] ?: ""
        val save: String = m["save"] ?: ""
        val allGood: String = m["allGood"] ?: ""
        val alreadyHaveAccount: String = m["alreadyHaveAccount"] ?: ""
        val autoDeloadEnabled: String = m["autoDeloadEnabled"] ?: ""
        val avgRecovery: String = m["avgRecovery"] ?: ""
        val caloriesBurned: String = m["caloriesBurned"] ?: ""
        val confirmPassword: String = m["confirmPassword"] ?: ""
        val createAccountTitle: String = m["createAccountTitle"] ?: ""
        val deloadActive: String = m["deloadActive"] ?: ""
        val deloadHistory: String = m["deloadHistory"] ?: ""
        val deloadInterval: String = m["deloadInterval"] ?: ""
        val deloadNewValue: String = m["deloadNewValue"] ?: ""
        val deloadNormalValue: String = m["deloadNormalValue"] ?: ""
        val deloadPreview: String = m["deloadPreview"] ?: ""
        val deloadPreviewSubtitle: String = m["deloadPreviewSubtitle"] ?: ""
        val deloadActiveThisWeek: String = m["deloadActiveThisWeek"] ?: ""
        val recommendedForYou: String = m["recommendedForYou"] ?: ""
        val tapToSchedule: String = m["tapToSchedule"] ?: ""
        val dontHaveAccount: String = m["dontHaveAccount"] ?: ""
        val emailError: String = m["emailError"] ?: ""
        val endDeload: String = m["endDeload"] ?: ""
        val foamRollingDescription: String = m["foamRollingDescription"] ?: ""
        val heightCm: String = m["heightCm"] ?: ""
        val lissDescription: String = m["lissDescription"] ?: ""
        val loginInstead: String = m["loginInstead"] ?: ""
        val musclesTiredCount: String = m["musclesTiredCount"] ?: ""
        val nameError: String = m["nameError"] ?: ""
        val nameField: String = m["nameField"] ?: ""
        val optional: String = m["optional"] ?: ""
        val passwordError: String = m["passwordError"] ?: ""
        val passwordMismatch: String = m["passwordMismatch"] ?: ""
        val passwordStrengthMedium: String = m["passwordStrengthMedium"] ?: ""
        val passwordStrengthStrong: String = m["passwordStrengthStrong"] ?: ""
        val passwordStrengthWeak: String = m["passwordStrengthWeak"] ?: ""
        val privacyPolicyLink: String = m["privacyPolicyLink"] ?: ""
        val recoveryTargeted: String = m["recoveryTargeted"] ?: ""
        val startDeload: String = m["startDeload"] ?: ""
        val stretchingDescription: String = m["stretchingDescription"] ?: ""
        val warmupStretch: String = m["warmupStretch"] ?: ""
        val cooldownStretch: String = m["cooldownStretch"] ?: ""
        val termsAndConditions: String = m["termsAndConditions"] ?: ""
        val termsPrefix: String = m["termsPrefix"] ?: ""
        val timeForDeload: String = m["timeForDeload"] ?: ""
        val deloadReasonAuto: String = m["deloadReasonAuto"] ?: ""
        val deloadReasonGeneral: String = m["deloadReasonGeneral"] ?: ""
        val deloadDueBanner: String = m["deloadDueBanner"] ?: ""
        val weeks: String = m["weeks"] ?: ""
        val weeksSinceLastDeload: String = m["weeksSinceLastDeload"] ?: ""
        val weightKg: String = m["weightKg"] ?: ""
        val yogaDescription: String = m["yogaDescription"] ?: ""
        val mostTrained: String = m["mostTrained" ] ?: ""
        val allExercises: String = m["allExercises"] ?: ""
        val vsPrevious: String = m["vsPrevious"] ?: ""
        val sessions: String = m["sessions"] ?: ""
        val weightKgLabel: String = m["weightKgLabel"] ?: ""
        val repsLabel: String = m["repsLabel"] ?: ""
        val estimated1rm: String = m["estimated1rm"] ?: ""
        val intensityZones: String = m["intensityZones"] ?: ""
        val zoneStrength: String = m["zoneStrength"] ?: ""
        val zoneStrengthHypertrophy: String = m["zoneStrengthHypertrophy"] ?: ""
        val zoneHypertrophy: String = m["zoneHypertrophy"] ?: ""
        val zoneHypertrophyEndurance: String = m["zoneHypertrophyEndurance"] ?: ""
        val zoneEndurance: String = m["zoneEndurance"] ?: ""
        val weeklyTab: String = m["weeklyTab"] ?: ""
        val pbsTab: String = m["pbsTab"] ?: ""
        val keepTraining: String = m["keepTraining"] ?: ""
        val plateCalculatorTitle: String = m["plateCalculatorTitle"] ?: ""
        val strengthTools: String = m["strengthTools"] ?: "Strength Lab"
        val menu: String = m["menu"] ?: ""
        val history: String = m["history"] ?: ""
        val deleteChat: String = m["deleteChat"] ?: ""
        val bodyAnatomy: String = m["bodyAnatomy"] ?: ""
        val leaveEmptyIfAuthDisabled: String = m["leaveEmptyIfAuthDisabled"] ?: ""
        val foodNamePlaceholder: String = m["foodNamePlaceholder"] ?: ""
        val brandPlaceholder: String = m["brandPlaceholder"] ?: ""
        val backendServerAddress: String = m["backendServerAddress"] ?: ""
        val aiApiKeyOptional: String = m["aiApiKeyOptional"] ?: ""
        val leaveEmptyForDefaultServer: String = m["leaveEmptyForDefaultServer"] ?: ""
        val kcal: String = m["kcal"] ?: ""
        val deleteAccountWarning: String = m["deleteAccountWarning"] ?: ""
        val yes: String = m["yes"] ?: ""
        val no: String = m["no"] ?: ""
        val setStepGoal: String = m["setStepGoal"] ?: ""
        val enterDailyStepGoal: String = m["enterDailyStepGoal"] ?: ""
        val floatingWindow: String = m["floatingWindow"] ?: ""
        val float: String = m["float"] ?: ""
        val clear: String = m["clear"] ?: ""
        val decrease: String = m["decrease"] ?: ""
        val increase: String = m["increase"] ?: ""
        val exercise: String = m["exercise"] ?: ""
        val top: String = m["top"] ?: ""
        val play: String = m["play"] ?: ""
        val reset: String = m["reset"] ?: ""
        val selected: String = m["selected"] ?: ""
        val loadingPlaylists: String = m["loadingPlaylists"] ?: ""
        val failedToLoadPlaylists: String = m["failedToLoadPlaylists"] ?: ""
        val noPlaylistsFound: String = m["noPlaylistsFound"] ?: ""
        val createPlaylistFirst: String = m["createPlaylistFirst"] ?: ""
        val authenticationFailed: String = m["authenticationFailed"] ?: ""
        val unknownError: String = m["unknownError"] ?: ""
        val selectPlaylist: String = m["selectPlaylist"] ?: ""
        val choosePlaylist: String = m["choosePlaylist"] ?: ""
        val tracks: String = m["tracks"] ?: ""
        val connectToSpotify: String = m["connectToSpotify"] ?: ""
        val spotifyAccessDescription: String = m["spotifyAccessDescription"] ?: ""
        val loginWithSpotify: String = m["loginWithSpotify"] ?: ""
        val spotifyRedirectInfo: String = m["spotifyRedirectInfo"] ?: ""
        val navy: String = m["navy"] ?: ""
        val bmi: String = m["bmi"] ?: ""
        val exportBackup: String = m["exportBackup"] ?: ""
        val targetWeightLabel: String = m["targetWeightLabel"] ?: ""
        val barWeightLabel: String = m["barWeightLabel"] ?: ""
        val lbsKg: String = m["lbsKg"] ?: ""
        val platesPerSide: String = m["platesPerSide"] ?: ""
        val plateUnit: String = m["plateUnit"] ?: ""
        val eachSide: String = m["eachSide"] ?: ""
        val total: String = m["total"] ?: ""
        val weightTooLight: String = m["weightTooLight"] ?: ""
        val plateCalcNote: String = m["plateCalcNote"] ?: ""
        val oneRmCalcNote: String = m["oneRmCalcNote"] ?: ""
        val gender: String = m["gender"] ?: ""
        val age: String = m["age"] ?: ""
        val method: String = m["method"] ?: ""
        val waistCm: String = m["waistCm"] ?: ""
        val neckCm: String = m["neckCm"] ?: ""
        val hipsCm: String = m["hipsCm"] ?: ""
        val estimatedBodyFat: String = m["estimatedBodyFat"] ?: ""
        val navyMethodInfo: String = m["navyMethodInfo"] ?: ""
        val bodyFatCalculator: String = m["bodyFatCalculator"] ?: ""
        val newPRs: String = m["newPRs"] ?: ""
        val exerciseBreakdown: String = m["exerciseBreakdown"] ?: ""
        val done: String = m["done"] ?: ""
        val weightGoal: String = m["weightGoal"] ?: ""
        val currentWeight: String = m["currentWeight"] ?: ""
        val deadline: String = m["deadline"] ?: ""
        val goalDetails: String = m["goalDetails"] ?: ""
        val startWeight: String = m["startWeight"] ?: ""
        val targetWeight: String = m["targetWeight"] ?: ""
        val noActiveGoal: String = m["noActiveGoal"] ?: ""
        val setGoalToTrack: String = m["setGoalToTrack"] ?: ""
        val setGoal: String = m["setGoal"] ?: ""
        val pastGoals: String = m["pastGoals"] ?: ""
        val calculate: String = m["calculate"] ?: ""
        val weightEvolution: String = m["weightEvolution"] ?: ""
        val measurements: String = m["measurements"] ?: ""
        val startedOn: String = m["startedOn"] ?: ""
        val editGoal: String = m["editGoal"] ?: ""
        val equipDumbbells: String = m["equipDumbbells"] ?: ""
        val equipBarbell: String = m["equipBarbell"] ?: ""
        val equipMachine: String = m["equipMachine"] ?: ""
        val equipCable: String = m["equipCable"] ?: ""
        val equipBodyweight: String = m["equipBodyweight"] ?: ""
        val equipEZBar: String = m["equipEZBar"] ?: ""
        val equipSmithMachine: String = m["equipSmithMachine"] ?: ""
        val equipKettlebell: String = m["equipKettlebell"] ?: ""
        val equipStabilityBall: String = m["equipStabilityBall"] ?: ""
        val equipSledMachine: String = m["equipSledMachine"] ?: ""
        val equipBand: String = m["equipBand"] ?: ""
        val energizeLabel: String = m["energizeLabel"] ?: ""
        val performLabel: String = m["performLabel"] ?: ""
        val pushItLabel: String = m["pushItLabel"] ?: ""
        val openSpotifyLabel: String = m["openSpotifyLabel"] ?: ""
        val tapToPlayLabel: String = m["tapToPlayLabel"] ?: ""
        val startingWorkoutLabel: String = m["startingWorkoutLabel"] ?: ""
        val signUpSuccessMessage: String = m["signUpSuccessMessage"] ?: ""
        val trainingSectionLabel: String = m["trainingSectionLabel"] ?: "Training"
        val account: String = m["account"] ?: "Account"
        val socialSectionLabel: String = m["socialSectionLabel"] ?: "Social"
        val dailySectionLabel: String = m["dailySectionLabel"] ?: "Daily"
        val frequencyLabel: String = m["frequencyLabel"] ?: "Frequency"
        val xPerWeek: String = m["xPerWeek"] ?: "x / week"
        val editProfile: String = m["editProfile"] ?: "Edit Profile"
        val memberSince: String = m["memberSince"] ?: "Member since"
        val changePassword: String = m["changePassword"] ?: "Change Password"
        val updateTitle: String = m["updateTitle"] ?: "New version available"
        val updateMessage: String = m["updateMessage"] ?: "Kinetic %s has been released. You have v%s installed.\n\nTap to download the new APK."
        val updateDownload: String = m["updateDownload"] ?: "Download"
        val updateLater: String = m["updateLater"] ?: "Later"
        val stop: String = m["stop"] ?: ""
        val openApp: String = m["openApp"] ?: ""
        val goal: String = m["goal"] ?: ""
        val stepGoalChannel: String = m["stepGoalChannel"] ?: ""
        val stepGoalTitle: String = m["stepGoalTitle"] ?: ""
        val stepGoalText: String = m["stepGoalText"] ?: ""
        val stepGoalBig: String = m["stepGoalBig"] ?: ""
        val stepGoalKeepGoing: String = m["stepGoalKeepGoing"] ?: ""
        val gpsChannelName: String = m["gpsChannelName"] ?: ""
        val restTimerChannelName: String = m["restTimerChannelName"] ?: ""
        val restTimerDoneTitle: String = m["restTimerDoneTitle"] ?: ""
        val restTimerDoneText: String = m["restTimerDoneText"] ?: ""
        val waterChannelName: String = m["waterChannelName"] ?: ""
        val dailyAgendaTitle: String = m["dailyAgendaTitle"] ?: ""
        val dailyAgendaChannelName: String = m["dailyAgendaChannelName"] ?: ""
        val biometricChannelName: String = m["biometricChannelName"] ?: ""
        val friendChannelName: String = m["friendChannelName"] ?: ""
        val kineticChannelName: String = m["kineticChannelName"] ?: ""
        val friendAcceptedTitle: String = m["friendAcceptedTitle"] ?: ""
        val friendAcceptedText: String = m["friendAcceptedText"] ?: ""
        val challengeWonTitle: String = m["challengeWonTitle"] ?: ""
        val challengeWonText: String = m["challengeWonText"] ?: ""
        val syncCompleteTitle: String = m["syncCompleteTitle"] ?: ""
        val syncCompleteText: String = m["syncCompleteText"] ?: ""
        val syncFailedTitle: String = m["syncFailedTitle"] ?: ""
        val syncFailedText: String = m["syncFailedText"] ?: ""
        val updateAvailableTitle: String = m["updateAvailableTitle"] ?: ""
        val updateAvailableText: String = m["updateAvailableText"] ?: ""
        val streakTitle: String = m["streakTitle"] ?: ""
        val streakText: String = m["streakText"] ?: ""
        val newPrTitle: String = m["newPrTitle"] ?: ""
        val newPrText: String = m["newPrText"] ?: ""
        val restDayMsgTitle: String = m["restDayMsgTitle"] ?: ""
        val restDayMsgText: String = m["restDayMsgText"] ?: ""
        val planSharedTitle: String = m["planSharedTitle"] ?: ""
        val planSharedText: String = m["planSharedText"] ?: ""
        val seedWelcomeTitle: String = m["seedWelcomeTitle"] ?: ""
        val seedWelcomeText: String = m["seedWelcomeText"] ?: ""
        val seedHydrationTitle: String = m["seedHydrationTitle"] ?: ""
        val seedHydrationText: String = m["seedHydrationText"] ?: ""
        val seedInboxTitle: String = m["seedInboxTitle"] ?: ""
        val seedInboxText: String = m["seedInboxText"] ?: ""
        val oneRmCalculator: String = m["oneRmCalculator"] ?: ""
        val plusGoal: String = m["plusGoal"] ?: ""
        val tierFree: String = m["tierFree"] ?: ""
        val tierPro: String = m["tierPro"] ?: ""
        val tierProPlus: String = m["tierProPlus"] ?: ""
        val tierLifetime: String = m["tierLifetime"] ?: ""
        val goalComplete: String = m["goalComplete"] ?: ""
        val waterStreak: String = m["waterStreak"] ?: ""
        val ofGoal: String = m["ofGoal"] ?: ""
        val editWaterGoal: String = m["editWaterGoal"] ?: ""
        val newWaterGoal: String = m["newWaterGoal"] ?: ""
        val undo: String = m["undo"] ?: ""
        val workoutReminderTitle: String = m["workoutReminderTitle"] ?: ""
        val workoutReminderBody: String = m["workoutReminderBody"] ?: ""
        val workoutReminderText: String = m["workoutReminderText"] ?: ""
        val workoutChannelName: String = m["workoutChannelName"] ?: ""
        val weeklySummaryTitle: String = m["weeklySummaryTitle"] ?: ""
        val weeklySummaryText: String = m["weeklySummaryText"] ?: ""
        val weeklySummaryChannelName: String = m["weeklySummaryChannelName"] ?: ""
        val goalProgressTitle: String = m["goalProgressTitle"] ?: ""
        val goalProgressText: String = m["goalProgressText"] ?: ""
        val goalProgressChannelName: String = m["goalProgressChannelName"] ?: ""
        val achievementTitle: String = m["achievementTitle"] ?: ""
        val achievementText: String = m["achievementText"] ?: ""
        val achievementChannelName: String = m["achievementChannelName"] ?: ""
        val tutorialTitle: String = m["tutorialTitle"] ?: "Welcome to Kinetic"
        val tutorialSkip: String = m["tutorialSkip"] ?: "Skip"
        val tutorialNext: String = m["tutorialNext"] ?: "Next"
        val tutorialDone: String = m["tutorialDone"] ?: "Got it!"
        val tutorialPage1Title: String = m["tutorialPage1Title"] ?: "Dashboard Rings"
        val tutorialPage1Desc: String = m["tutorialPage1Desc"] ?: "Track your daily progress with activity rings. Steps, calories, and workout completion at a glance."
        val tutorialPage2Title: String = m["tutorialPage2Title"] ?: "Start a Workout"
        val tutorialPage2Desc: String = m["tutorialPage2Desc"] ?: "Choose from 1,300+ exercises. Track sets, reps, and weights with smart rest timers."
        val tutorialPage3Title: String = m["tutorialPage3Title"] ?: "Muscle Groups"
        val tutorialPage3Desc: String = m["tutorialPage3Desc"] ?: "Visualize which muscles you've trained and which need recovery. Balanced progress guaranteed."
        val tutorialPage4Title: String = m["tutorialPage4Title"] ?: "Recovery Tracking"
        val tutorialPage4Desc: String = m["tutorialPage4Desc"] ?: "Monitor muscle recovery over 72 hours. Know when you're ready to train again."
        val tutorialPage5Title: String = m["tutorialPage5Title"] ?: "Stats & Progress"
        val tutorialPage5Desc: String = m["tutorialPage5Desc"] ?: "Watch your strength grow over time with detailed charts, personal records, and streaks."
        val tutAnn1: String = m["tutAnn1"] ?: "Activity rings — steps, calories, workout"
        val tutAnn2: String = m["tutAnn2"] ?: "Fitness assistant tips"
        val tutAnn3: String = m["tutAnn3"] ?: "Exercise list with sets, reps, weight"
        val tutAnn4: String = m["tutAnn4"] ?: "Save sets with one tap"
        val tutAnn5: String = m["tutAnn5"] ?: "Volume and personal records"
        val tutAnn6: String = m["tutAnn6"] ?: "Weekly summary and streaks"
        val tutorialCtaTitle: String = m["tutorialCtaTitle"] ?: "Ready for your first workout?"
        val tutorialCtaDesc: String = m["tutorialCtaDesc"] ?: "Your workout is already prepared. Press Start and begin."
        val help: String = m["help"] ?: "Help"
        val journalOf: String = m["journalOf"] ?: "of"
        val journalMeals: String = m["journalMeals"] ?: "meals"
        val journalReached: String = m["journalReached"] ?: "reached"
        val aiInsightProteinLow: String = m["aiInsightProteinLow"] ?: ""
        val aiInsightOnTrack: String = m["aiInsightOnTrack"] ?: ""
        val aiInsightOverCalories: String = m["aiInsightOverCalories"] ?: ""
        val aiInsightTitle: String = m["aiInsightTitle"] ?: "Kinetic AI Insight"
        val metabolicCalculator: String = m["metabolicCalculator"] ?: "Metabolic Calculator"
        val waterDailyHeader: String = m["waterDailyHeader"] ?: "Daily Hydration"
        val waterNextGlass: String = m["waterNextGlass"] ?: "Next glass"
        val waterNextGlassNone: String = m["waterNextGlassNone"] ?: "On track — keep it up!"
        val waterQuickRefuel: String = m["waterQuickRefuel"] ?: "Quick refuel"
        val waterGlass: String = m["waterGlass"] ?: "Glass"
        val waterSportsBottle: String = m["waterSportsBottle"] ?: "Sports bottle"
        val waterBigShaker: String = m["waterBigShaker"] ?: "Big shaker"
        val waterCustomAmount: String = customMl.ifBlank { "Custom amount" }
        val waterHourlyLog: String = m["waterHourlyLog"] ?: "Hourly log"
        val waterLogEntries: String = m["waterLogEntries"] ?: "entries"
        val waterExportLog: String = m["waterExportLog"] ?: "Export log"
        val waterLast7Days: String = m["waterLast7Days"] ?: "Last 7 days"
        val waterSeeAll: String = m["waterSeeAll"] ?: "See all"
        val waterShowLess: String = m["waterShowLess"] ?: "Show less"
        val waterStreakShort: String = m["waterStreakShort"] ?: "Streak"
        val waterAvgShort: String = m["waterAvgShort"] ?: "7d average"
        val waterBestShort: String = m["waterBestShort"] ?: "Best"
        val waterExportToast: String = m["waterExportToast"] ?: "Log exported to Downloads/Kinetic_Hydration_Log.csv"
        val waterExportError: String = m["waterExportError"] ?: "Export failed"
        val waterCtxGeneral: String = m["waterCtxGeneral"] ?: "General hydration"
        val waterCtxMorningActivation: String = m["waterCtxMorningActivation"] ?: "Morning activation"
        val waterCtxPreWorkout: String = m["waterCtxPreWorkout"] ?: "Pre-workout"
        val waterCtxPostWorkout: String = m["waterCtxPostWorkout"] ?: "Post-workout"
        val waterCtxWorkout: String = m["waterCtxWorkout"] ?: "Mid-workout"
        val waterCtxMeal: String = m["waterCtxMeal"] ?: "With meal"
        val waterCtxDeskBreak: String = m["waterCtxDeskBreak"] ?: "Desk break"
        val waterCtxEvening: String = m["waterCtxEvening"] ?: "Evening hydration"
        val waterCtxEarlyAm: String = m["waterCtxEarlyAm"] ?: "Night hydration"
        val waterStageOptimal: String = m["waterStageOptimal"] ?: "OPTIMAL HYDRATION STAGE"
        val waterStageLow: String = m["waterStageLow"] ?: "HYDRATION STAGE: LOW"
        val waterStageMid: String = m["waterStageMid"] ?: "MODERATE HYDRATION STAGE"
        val waterSmartReminders: String = m["waterSmartReminders"] ?: "Smart notifications every 90 min"
        val kineticSystem: String = m["kineticSystem"] ?: "Kinetic system"
        val metabolicAiEngine: String = m["metabolicAiEngine"] ?: "CALIBRATED AI · DUAL-FORMULA ENGINE"
        val metabolicProfile: String = m["metabolicProfile"] ?: "Biometric Profile"
        val metabolicDualKatch: String = m["metabolicDualKatch"] ?: "Dual-formula active (Katch)"
        val metabolicMale: String = m["metabolicMale"] ?: "Male"
        val metabolicFemale: String = m["metabolicFemale"] ?: "Female"
        val metabolicAge: String = m["metabolicAge"] ?: "AGE"
        val metabolicYears: String = m["metabolicYears"] ?: "yrs"
        val metabolicHeight: String = m["metabolicHeight"] ?: "HEIGHT"
        val metabolicWeight: String = m["metabolicWeight"] ?: "WEIGHT"
        val metabolicBodyFat: String = m["metabolicBodyFat"] ?: "BODY FAT PERCENTAGE"
        val metabolicTapKatch: String = m["metabolicTapKatch"] ?: "Tap to activate Katch-McArdle"
        val metabolicActivityLevel: String = m["metabolicActivityLevel"] ?: "Weekly Activity Level"
        val metabolicPal: String = m["metabolicPal"] ?: "PAL MULTIPLIER"
        val metabolicLightly: String = m["metabolicLightly"] ?: "Lightly Active"
        val metabolicModerate: String = m["metabolicModerate"] ?: "Moderate"
        val metabolicIntense: String = m["metabolicIntense"] ?: "Intense"
        val metabolicBmrVsTotal: String = m["metabolicBmrVsTotal"] ?: "BASE VS TOTAL METABOLISM"
        val metabolicHybrid: String = m["metabolicHybrid"] ?: "HYBRID CALC"
        val metabolicTdeeBurn: String = m["metabolicTdeeBurn"] ?: "TDEE BURN"
        val metabolicKcalPerDay: String = m["metabolicKcalPerDay"] ?: "kcal / day"
        val metabolicBmrVital: String = m["metabolicBmrVital"] ?: "VITAL BMR"
        val metabolicBmrVitalDesc: String = m["metabolicBmrVitalDesc"] ?: "Minimum consumption at rest"
        val metabolicActivityTef: String = m["metabolicActivityTef"] ?: "ACTIVITY & TEF"
        val metabolicActivityTefDesc: String = m["metabolicActivityTefDesc"] ?: "Workouts + digestion"
        val metabolicGoalTarget: String = m["metabolicGoalTarget"] ?: "Goal & Target"
        val metabolicSelected: String = m["metabolicSelected"] ?: "SELECTED:"
        val metabolicGoalRecomp: String = m["metabolicGoalRecomp"] ?: "Recomp"
        val metabolicGoalRecompDesc: String = m["metabolicGoalRecompDesc"] ?: "-350 kcal · slow loss / tone"
        val metabolicGoalLoss: String = m["metabolicGoalLoss"] ?: "Moderate fat-loss"
        val metabolicGoalLossDesc: String = m["metabolicGoalLossDesc"] ?: "-500 kcal · minimal catabolism balance"
        val metabolicGoalMaint: String = m["metabolicGoalMaint"] ?: "Maintenance"
        val metabolicGoalMaintDesc: String = m["metabolicGoalMaintDesc"] ?: "±0 kcal · isocaloric balance"
        val metabolicGoalMass: String = m["metabolicGoalMass"] ?: "Lean bulk"
        val metabolicGoalMassDesc: String = m["metabolicGoalMassDesc"] ?: "+250 kcal · clean mass surplus"
        val metabolicGoalStrength: String = m["metabolicGoalStrength"] ?: "Strength"
        val metabolicGoalStrengthDesc: String = m["metabolicGoalStrengthDesc"] ?: "+150 kcal · neural performance"
        val metabolicDailyTarget: String = m["metabolicDailyTarget"] ?: "KINETIC DAILY TARGET"
        val metabolicMacros: String = m["metabolicMacros"] ?: "Macronutrient Split"
        val metabolicMacrosDesc: String = m["metabolicMacrosDesc"] ?: "Muscle protection & energy"
        val metabolicProtein: String = m["metabolicProtein"] ?: "PROTEIN"
        val metabolicCarbs: String = m["metabolicCarbs"] ?: "CARBS"
        val metabolicFat: String = m["metabolicFat"] ?: "FAT"
        val metabolicOfKcal: String = m["metabolicOfKcal"] ?: "%.0f%% of kcal"
        val metabolicAiTitle: String = m["metabolicAiTitle"] ?: "Kinetic AI Engine Recommendation"
        val metabolicAiLoss: String = m["metabolicAiLoss"] ?: "With your weekly sessions, a 500 kcal deficit preserves strength and speeds up fatty-acid oxidation without thyroid suppression."
        val metabolicAiRecomp: String = m["metabolicAiRecomp"] ?: "A mild 350 kcal deficit supports recomposition: protein at 2.0 g/kg protects muscle mass while fat drops."
        val metabolicAiMaint: String = m["metabolicAiMaint"] ?: "Isocaloric maintenance consolidates neural adaptations. Targets for maximum strength and optimal recovery."
        val metabolicAiMass: String = m["metabolicAiMass"] ?: "A clean 250 kcal surplus limits fat gain. Carbs around workouts fuel growth."
        val metabolicAiStrength: String = m["metabolicAiStrength"] ?: "A slight surplus for performance: carbs before intense sessions and evenly spread protein for protein synthesis."
        val metabolicApplied: String = m["metabolicApplied"] ?: "Applied ✓ targets in Food Journal"
        val metabolicApply: String = m["metabolicApply"] ?: "Apply new targets in Food Journal"
        val metabolicRecalc: String = m["metabolicRecalc"] ?: "Recalculate with sensors (Health Connect)"
        val historyAll: String = m["historyAll"] ?: "All"
        val historyLast7: String = m["historyLast7"] ?: "7 days"
        val historyLast30: String = m["historyLast30"] ?: "30 days"
        val historyLast90: String = m["historyLast90"] ?: "90 days"
        val recipeTitle: String = m["recipeTitle"] ?: "Recipes"
        val recipeSearchHint: String = m["recipeSearchHint"] ?: "Search by name or ingredient…"
        val recipeFilterAll: String = m["recipeFilterAll"] ?: "All"
        val recipeFilterProtein: String = m["recipeFilterProtein"] ?: "High protein"
        val recipeFilterQuick: String = m["recipeFilterQuick"] ?: "< 30 min"
        val recipeFilterEasy: String = m["recipeFilterEasy"] ?: "Easy"
        val recipeMyIngredientsHint: String = m["recipeMyIngredientsHint"] ?: "My ingredients (comma separated)…"
        val recipeMatch: String = m["recipeMatch"] ?: "matches"
        val recipeNoResults: String = m["recipeNoResults"] ?: "No recipes found."
        val recipeNew: String = m["recipeNew"] ?: "New recipe"
        val recipeIngredients: String = m["recipeIngredients"] ?: "Ingredients"
        val recipeSteps: String = m["recipeSteps"] ?: "Preparation"
        val recipeWatchVideo: String = m["recipeWatchVideo"] ?: "Watch video"
        val recipeServings: String = m["recipeServings"] ?: "servings"
        val recipePerServing: String = m["recipePerServing"] ?: "Values for the selected servings."
        val recipeMealHint: String = m["recipeMealHint"] ?: "Journal meal"
        val recipeAddToJournal: String = m["recipeAddToJournal"] ?: "Add to journal"
        val recipeLogged: String = m["recipeLogged"] ?: "Added to journal ✓"
        val recipeDeleteTitle: String = m["recipeDeleteTitle"] ?: "Delete recipe?"
        val recipeNameHint: String = m["recipeNameHint"] ?: "Recipe name"
        val recipePrepHint: String = m["recipePrepHint"] ?: "Time (min)"
        val recipeDifficulty: String = m["recipeDifficulty"] ?: "Difficulty"
        val recipeDiffEasy: String = m["recipeDiffEasy"] ?: "Easy"
        val recipeDiffMedium: String = m["recipeDiffMedium"] ?: "Medium"
        val recipeDiffHard: String = m["recipeDiffHard"] ?: "Hard"
        val recipeVideoHint: String = m["recipeVideoHint"] ?: "Video link (optional)"
        val recipeSelectImage: String = m["recipeSelectImage"] ?: "Choose image"
        val recipeIngredientName: String = m["recipeIngredientName"] ?: "Ingredient"
        val recipeAddIngredient: String = m["recipeAddIngredient"] ?: "Add ingredient"
        val recipeSave: String = m["recipeSave"] ?: "Save"
        val recipeStepsHint: String = m["recipeStepsHint"] ?: "Preparation steps (one per line)"
        val recipeTemplateSaved: String = m["recipeTemplateSaved"] ?: "Template saved ✓"
        val recipeKcal: String = m["recipeKcal"] ?: "kcal"
        val mealPostWorkout: String = m["mealPostWorkout"] ?: "Post-workout"

        // ── Ecranul de sesiune (exercițiu / stretching) ──
        val strengthSession: String = m["strengthSession"] ?: "STRENGTH SESSION"
        val stretchSession: String = m["stretchSession"] ?: "MOBILITY SESSION"
        val setLog: String = m["setLog"] ?: "SET LOG"
        val betweenSets: String = m["betweenSets"] ?: "BETWEEN SETS"
        val restTimerLabel: String = m["restTimerLabel"] ?: "Rest timer"
        val focusOnForm: String = m["focusOnForm"] ?: "FOCUS ON FORM"
        val emptySetTitle: String = m["emptySetTitle"] ?: "Your first set starts here"
        val emptySetSubtitle: String = m["emptySetSubtitle"] ?: "Log your weight and reps to track your progress."
        val viewHistory: String = m["viewHistory"] ?: "View history"
        val viewRecordsVolume: String = m["viewRecordsVolume"] ?: "View records & volume"
        val exerciseHistoryDesc: String = m["exerciseHistoryDesc"] ?: "Review past sessions and logged sets."
        val prsVolumeDesc: String = m["prsVolumeDesc"] ?: "Track personal records and total training volume."
        val footerStrength: String = m["footerStrength"] ?: "Build strength. One set at a time."
        val footerStretch: String = m["footerStretch"] ?: "Move well. Breathe deep. Recover faster."
        // ── Rank / XP ──
        val rankUpTitle: String = m["rankUpTitle"] ?: "Rank Up!"
        val rankUpSubtitle: String = m["rankUpSubtitle"] ?: "You reached a new rank: %s"
        val rankUpBody: String = m["rankUpBody"] ?: "Keep training to advance further."
        val rankUpButton: String = m["rankUpButton"] ?: "Continue"
        val xpEarned: String = m["xpEarned"] ?: "+%d XP earned!"
        val holdLabel: String = m["holdLabel"] ?: "HOLD"
        val holdTime: String = m["holdTime"] ?: "Hold time"
        val instructions: String = m["instructions"] ?: "HOW TO"
        val editRestDuration: String = m["editRestDuration"] ?: "Rest duration"
        val restDurationHint: String = m["restDurationHint"] ?: "Seconds"
        val stretchLabel: String = m["stretchLabel"] ?: "STRETCHING"
        val sideLabel: String = m["sideLabel"] ?: "SIDE"
        val bothSides: String = m["bothSides"] ?: "BOTH SIDES"

    // ══ AI Trainer: chips-uri cu răspuns local instant + șabloanele lor (%s = valoare) ══
    val aiChipWater: String = m["aiChipWater"] ?: "How much water do I have left?"
    val aiChipCalories: String = m["aiChipCalories"] ?: "How many calories do I have left?"
    val aiChipSteps: String = m["aiChipSteps"] ?: "How many steps today?"
    val aiChipRecovery: String = m["aiChipRecovery"] ?: "How is my recovery?"
    val aiChipTomorrow: String = m["aiChipTomorrow"] ?: "What's tomorrow's workout?"
    val aiAnsWater: String = m["aiAnsWater"] ?: "You've drunk %s of %s ml. %s ml left — about %s glasses of 250 ml."
    val aiAnsWaterDone: String = m["aiAnsWaterDone"] ?: "Water goal reached: %s of %s ml. Bravo!"
    val aiAnsCalories: String = m["aiAnsCalories"] ?: "You've eaten %s of %s kcal. %s kcal left."
    val aiAnsCaloriesDone: String = m["aiAnsCaloriesDone"] ?: "Today's %s kcal goal is reached."
    val aiAnsProtein: String = m["aiAnsProtein"] ?: "Protein: %s g of %s g. %s g left."
    val aiAnsProteinDone: String = m["aiAnsProteinDone"] ?: "Protein goal reached: %s g."
    val aiAnsSteps: String = m["aiAnsSteps"] ?: "Steps today: %s of %s. %s left."
    val aiAnsStepsDone: String = m["aiAnsStepsDone"] ?: "Steps goal reached: %s. Bravo!"
    val aiAnsRecovery: String = m["aiAnsRecovery"] ?: "Average recovery: %s%%."
    val aiAnsRecoveryTired: String = m["aiAnsRecoveryTired"] ?: "Tired groups: %s."
    val aiAnsRecoveryFresh: String = m["aiAnsRecoveryFresh"] ?: "All muscle groups are fully recovered."
    val aiAnsDeload: String = m["aiAnsDeload"] ?: "You're in a deload week."
    val aiAnsTomorrowRest: String = m["aiAnsTomorrowRest"] ?: "Tomorrow is a rest day."
    val aiAnsTomorrowTrain: String = m["aiAnsTomorrowTrain"] ?: "Tomorrow: %s."
    val aiAnsNoData: String = m["aiAnsNoData"] ?: "I have no recorded data for that."
    val aiAnsTodayRest: String = m["aiAnsTodayRest"] ?: "Today is a rest day — let your muscles recover."
    val aiAnsTodayTrain: String = m["aiAnsTodayTrain"] ?: "Today you train: %s."
    val aiAnsWeek: String = m["aiAnsWeek"] ?: "This week: %s of %s planned workouts done."
    val aiAnsStreak: String = m["aiAnsStreak"] ?: "Current workout streak: %s days."
    val aiAnsSleep: String = m["aiAnsSleep"] ?: "Last night you slept %sh %sm."
    val aiAnsSleepUnknown: String = m["aiAnsSleepUnknown"] ?: "I don't have sleep data (Health Connect is not connected)."
    }
    /** Limbile suportate: română, engleză, rusă. Orice alt cod cade pe română. */
    val STRINGS by lazy {
        mapOf(
            "ro" to createRo(),
            "en" to createEn(),
            "ru" to createRu(),
        )
    }

    val SUPPORTED_LANGUAGES = listOf("ro", "en", "ru")

    fun stringsFor(lang: String): Strings = STRINGS[lang] ?: STRINGS["ro"]!!

    private fun createRo() = Strings(enRaw() + mapOf(
         "strengthSession" to "SESIUNE DE FORTĂ", "stretchSession" to "SESIUNE DE MOBILITATE",
         "setLog" to "JURNAL SERII", "betweenSets" to "ÎNTRE SERII", "restTimerLabel" to "Pauză",
         "focusOnForm" to "FOCUS PE TEHNICĂ", "emptySetTitle" to "Prima serie începe aici",
         "emptySetSubtitle" to "Notează greutatea și repetările pentru a-ți urmări progresul.",
         "viewHistory" to "Vezi istoricul", "viewRecordsVolume" to "Vezi recordurile și volumul",
         "exerciseHistoryDesc" to "Revizuiește sesiunile trecute și seriile salvate.",
         "prsVolumeDesc" to "Urmărește recordurile personale și volumul total de antrenament.",
         "footerStrength" to "Construiește forță. O serie pe rând.",
         "footerStretch" to "Mișcă-te bine. Respiră adânc. Recuperează mai repede.",
         "holdLabel" to "MENȚINE", "holdTime" to "Durata menținerii", "instructions" to "CUM SE EXECUTĂ",
         "editRestDuration" to "Durata pauzei", "restDurationHint" to "Secunde",
         "stretchLabel" to "STRETCHING", "sideLabel" to "PARTEA", "bothSides" to "AMBELE PĂRȚI",
         "lastTime" to "ultima dată", "setDone" to "Gata setul",
         "stop" to "Oprire", "restTimerChannelName" to "Pauza antrenament", "restTimerDoneTitle" to "Pauza s-a terminat", "restTimerDoneText" to "Timpul pentru urmatoarea serie.", "openApp" to "Deschide aplicația", "goal" to "Obiectiv", "stepGoalChannel" to "Obiectiv pași", "stepGoalTitle" to "🏆 Obiectiv de pași atins!", "stepGoalText" to "Felicitări! Ai atins %d pași!", "stepGoalBig" to "Felicitări! Ai atins obiectivul de %d pași!", "stepGoalKeepGoing" to "Continuă tot așa!", "gpsChannelName" to "Urmărire GPS", "waterChannelName" to "Memento apă", "biometricChannelName" to "Memento măsurători", "friendChannelName" to "Cereri de prietenie", "kineticChannelName" to "Notificări Kinetic", "friendAcceptedTitle" to "Cerere de prietenie acceptată", "friendAcceptedText" to "__NAME__ ți-a acceptat cererea de prietenie!", "challengeWonTitle" to "Provocare câștigată! 🏆", "challengeWonText" to "Ai câștigat provocarea săptămânii la __EXERCISE__!", "oneRmCalculator" to "Calculator 1RM", "plusGoal" to "+ Obiectiv", "tierFree" to "GRATUIT", "tierPro" to "PRO", "tierProPlus" to "PRO+", "tierLifetime" to "PERMANENT",
         "dashboard" to "Panou",  "acasa" to "Acasă", "navFeed" to "Acasă", "navStats" to "Statistici", "navTrain" to "Antrenament", "navHydro" to "Apă", "navAthlete" to "Profil", "tabJournal" to "Jurnal", "tabRecipes" to "Rețete", "tabMetabolic" to "Metabolic", "workouts" to "Antrenamente", "stats" to "Statistici", "waterIntake" to "Apa", "waterGoal" to "Obiectiv apă", "addWater" to "Adaugă apă",  "height" to "Înălțime", "personalInfo" to "Informații personale",  "ml" to "ml", "templates" to "Șabloane", "recovery" to "Recuperare",
              "everyDay" to "În fiecare zi", "reminder" to "Memento",
            "weeklyHistory" to "Istoric săptămânal", "tips" to "Sfaturi", "customMl" to "ml personalizat", "average" to "Medie", "longestSession" to "Cea mai lungă ședință", "activeDays" to "Zile active", "challengeTitle" to "Provocarea săptămânii", "challengeLogReps" to "Loghează repetări", "challengeParticipate" to "Participă", "challengeEnrolled" to "Înscris în provocare", "challengePaceAhead" to "Înaintea ritmului", "challengePaceOn" to "În ritm", "challengePaceBehind" to "În urma ritmului", "challengeToGo" to "rămase", "challengeBonus" to "bonus", "challengeLive" to "LIVE", "challengeNoStreak" to "deocamdată fără streak", "challengeEnds" to "Se termină", "aiCountReps" to "Numără repetări", "aiStarting" to "Se pornește camera și modelul AI...", "aiDown" to "Coboară", "aiUp" to "Ridică-te", "aiFrame" to "Poziționează-te în cadru", "aiReady" to "Gata de numărat", "aiSave" to "Salvează", "aiNoCamera" to "Nicio cameră disponibilă", "aiNoPermission" to "Permisiune cameră refuzată", "aiHintFooter" to "Repetițiile se numără automat din mișcare — salvează la final ca să le adaugi în provocare.", "challengeTeam" to "PROVOCARE DE ECHIPĂ SĂPTĂMÂNALĂ", "challengeLeaderboard" to "Clasament", "challengeDaysLeft" to "zile rămase", "challengeComplete" to "Completat!", "challengeExPushup" to "Flotări", "challengeExSquat" to "Genuflexiuni", "challengeExPullup" to "Tracțiuni", "target" to "Țintă",
            "waterTip1" to "Bea 250ml la fiecare 30 min în timpul antrenamentului.", "waterTip2" to "Dimineața: 500ml la trezire pentru metabolism activ.", 
          "friends" to "Prieteni", "leaderboard" to "Clasament", "all" to "Toți",
         "language" to "Limbă", "units" to "Unități", "logout" to "Deconectare",
        "login" to "Autentificare", "signUp" to "Înregistrare", "email" to "Email", "password" to "Parolă",
        "forgotPassword" to "Ați uitat parola?", "rememberMe" to "Ține-mă minte", 
        "loginAsGuest" to "Conectare ca oaspete", 
         "goalStrength" to "Forță", "goalMass" to "Masă musculară",
        "goalWeightLoss" to "Slăbit", "goalMaintenance" to "Menținere",         "selectGoal" to "Selectați obiectivul",
        "stepOf" to "Pasul %d din 7", "whatsYourAge" to "Ce varsta ai?",
        "whatsYourGender" to "Ce gen ai?", "male" to "Barbat", "female" to "Femeie",
        "whatsYourActivityLevel" to "Ce nivel de activitate ai?", "sedentary" to "Sedentar",
        "sedentaryDesc" to "Lucru de birou, putina miscare", "active" to "Activ",
        "activeDesc" to "Antrenament + activitate zilnica", "very_active" to "Foarte activ",
        "veryActive" to "Foarte activ", "veryActiveDesc" to "Antrenament intens + munca fizica",
        "remaining" to "ramase", 
        "whatsYourExperience" to "Ce nivel de experienta ai?",
        "beginnerLabel" to "Începător", "beginnerDesc" to "0-1 ani de antrenament",
        "intermediateLabel" to "Intermediar", "intermediateDesc" to "1-3 ani de antrenament consecvent",
        "advancedLabel" to "Avansat", "advancedDesc" to "3+ ani de antrenament serios",
        "whatEquipment" to "Ce echipament ai?",
        "homeNoEquip" to "Acasă - Fără echipament", "homeNoEquipDesc" to "Exerciții doar cu greutatea corpului",
        "homeDumbbells" to "Acasă - Gantere/Benzi", "homeDumbbellsDesc" to "Echipament de bază pentru acasă",
        "fullGym" to "Sală completă", "fullGymDesc" to "Acces complet la sală", "customEquip" to "Personalizat", "customEquipDesc" to "Alege exact ce echipament ai", "customPickHint" to "Alege cel puțin un echipament", "bloc" to "Bloc", "warmupDynamic" to "Încălzire Dinamică", "targetLoad" to "Sarcina țintă", "durationLabel" to "Durata", "restLabel" to "Repaus", "protocol" to "Protocol", "todaysTargets" to "Țintele de azi", "intensityLabel" to "Intensitate", "muscleLoadDist" to "Distribuție sarcină musculară", "optimized" to "Optimizat", "startSession" to "Începe sesiunea", "readyState" to "Pregătit", "tiredState" to "Obosit", "formGuideTitle" to "Ghid de formă", "executedLabel" to "Executate", "postTitle" to "Protocol post-antrenament", "postBody" to "Recuperare imediată recomandată", "waterAmount" to "+650ml apă", "proteinAmount" to "25g izolat proteic", "spotifyTitle" to "Antrenament Mix", "spotifySub" to "Sincronizat Spotify • 140 BPM",
        "profileGoalLabel" to "Obiectiv", "profileExperienceLabel" to "Experiență", "profileEquipmentLabel" to "Echipament",
        "trainingFrequency" to "Frecvența de antrenament", "sessionsPerWeek" to "Ședințe pe săptămână",
        "selectTrainingDays" to "Selectează zilele de antrenament",
        "monday" to "Luni", "tuesday" to "Marți", "wednesday" to "Miercuri", "thursday" to "Joi",
        "friday" to "Vineri", "saturday" to "Sâmbătă", "sunday" to "Duminică",
        "physicalLimitations" to "Limitări fizice sau accidentări?",
        "physicalLimitationsPlaceholder" to "ex. dureri de genunchi, probleme de spate (sau lasă gol)",
        "whichMuscleGroups" to "Ce grupe musculare?", "selectAtLeastOne" to "Pasul 7 din 7 - selecteaza cel putin una",
        "next" to "Următorul", "skip" to "Sari", "finish" to "Termină", "back" to "Spate",
        "backMuscle" to "Spate",
        "profileSetup" to "Setare profil", "enterName" to "Introduceți numele", "pickPhoto" to "Alegeți o fotografie",
        "saveProfile" to "Salvați profilul", "saveExercise" to "Salvează exercițiul", "chest" to "Piept", "shoulders" to "Umeri", "arms" to "Brațe", "biceps" to "Biceps", "triceps" to "Triceps",
        "legs" to "Picioare", "thighs" to "Coapse", "glutes" to "Fese", "calves" to "Gâmbi", "core" to "Abdomen", "cardio" to "Cardio", "fullBody" to "Full Body", "pleaseSelectOption" to "Selectează cel puțin o opțiune", "sets" to "Serie", "reps" to "Repetări",
        "weight" to "Greutate",  
        "startWorkout" to "Începe", "nextExercise" to "Următorul exercițiu", "notes" to "Notițe", "cancel" to "Anulează", "confirm" to "Confirmă",
        "delete" to "Șterge", "edit" to "Editează", "search" to "Caută", "noDataYet" to "Nu există date încă",
         "sendRequest" to "Trimite cerere", "accept" to "Acceptă",
        "reject" to "Respinge", "removeFriend" to "Elimină prieten", "noFriends" to "Niciun prieten",
        "searchUsers" to "Caută utilizatori", 
        "searchByNameOrId" to "Caută după nume sau ID", "incomingRequests" to "Cereri primite",
         "yourFriends" to "Prietenii tăi",
         "friendRequestSent" to "Cererea a fost trimisă",
         "feedEmpty" to "Fluxul este gol", 
         "workoutCompleted" to "Antrenament completat!",
         "setSaved" to "Set salvat!",
        "streakLabel" to "Șirul curent", "bestStreak" to "Cel mai bun șir", "badges" to "Distincții",
          "kg" to "kg", "lbs" to "lbs",
          "xp" to "XP",
          "max" to "Max", "ok" to "OK", "lv" to "NV",
         "exportCsv" to "Exportă CSV", "importCsv" to "Importă CSV",
        "subscription" to "Abonament", "premium" to "Premium", 
         "subscribe" to "Abonează-te", 
          "error" to "Eroare", "retry" to "Reîncearcă",
         "recoveryInfo" to "Informații recuperare",
        "recommendedRecovery" to "Recuperare recomandată", 
         "progressChart" to "Grafic progres",
         "weightProgression" to "Progresie greutate",
        "calendarView" to "Vezi calendar",  
        "allGroups" to "Toate", 
        "friendRequestNotificationTitle" to "Cerere de prietenie",
        "friendRequestNotificationText" to "v-a trimis o cerere de prietenie!",
        "selectLanguage" to "Selectați limba",  
        "workoutsLabel" to "Antrenamente", 
        "currentStreakLabel" to "Șir curent", "bestStreakLabel" to "Cel mai bun șir",
         "days" to "zile",  
          "add" to "Adaugă", "demoExercise" to "DEMO EXERCIȚIU",  "prAndVolume" to "PR-uri și volum", "start" to "Start",  "noSavedSetsYet" to "Nu există seturi salvate încă.", "editSet" to "Editează set",  "exercises" to "exerciții", "recovered" to "Recuperat", "almostRecovered" to "Aproape recuperat", "moderate" to "Moderat", "tired" to "Obosit", "exhausted" to "Epuizat", "fatigue" to "oboseală", "chooseMuscleGroup" to "Alege grupa musculară",  "noExercisesFound" to "Nu s-au găsit exerciții", "tryDifferentFilter" to "Încearcă un alt filtru sau caută după nume", "voiceSearch" to "Căutare vocală",  "voiceSearchError" to "Nu s-a putut recunoaște vocea",
        "monthlyProgress" to "Progres lunar", "completeWorkoutsToSee" to "Completează antrenamente pentru a vedea progresul", "jan" to "Ian", "feb" to "Feb", "mar" to "Mar", "apr" to "Apr", "may" to "Mai", "jun" to "Iun", "jul" to "Iul", "aug" to "Aug", "sep" to "Sep", "oct" to "Oct", "nov" to "Noi", "dec" to "Dec", "monthlyDetails" to "Detalii lunare", "month" to "Lună", "mon" to "Lu", "tue" to "Ma", "wed" to "Mi", "thu" to "Jo", "fri" to "Vi", "sat" to "Sâ", "sun" to "Du", "noWorkouts" to "Niciun antrenament în această zi", 
         "subscribeNow" to "Abonează-te acum", "premiumFeature" to "Funcție Premium", "subscribersOnly" to "\$feature este disponibil doar pentru abonați", "choosePlan" to "Alege un plan", "youAreSubscribed" to "Ești abonat!", "muscleRecovery" to "Recuperare musculară",  "waterReminderTitle" to "Timpul să bei apă!", "dailyAgendaTitle" to "Agenda de azi", "dailyAgendaChannelName" to "Agendă zilnică", "waterReminderText" to "Hidratează-te! Este timpul să bei un pahar cu apă.",   "selectTime" to "Selectează ora", "forearms" to "Antebrate", "neckAndTraps" to "Gât & Trapezi", "welcome" to "Bun venit", "athlete" to "Sportiv",
        "unlockPremiumTitle" to "Deblochează Kinetic Premium", "unlockPremiumSubtitle" to "Accesează toate funcțiile avansate", "freePlan" to "Gratuit",   "permanentPlan" to "Plan permanent", "lifetimeAccess" to "Acces permanent", "restorePurchase" to "Restaurează achiziția", "watchAdToUnlock" to "Vizionează o reclamă (deblocare 30 min)", "unlockedForMinutes" to "Deblocat: %s rămase",  "currentPlan" to "Plan curent", "bestValue" to "Cea mai bună valoare", "mostPopular" to "Cel mai popular", "perMonth" to "/lună", "perYear" to "/an", "oneTimePayment" to "plată unică", "upgradeToUnlock" to "Fă upgrade pentru deblocare", "buyNow" to "Cumpără", "free" to "Gratuit", "purchaseSuccess" to "Achiziție reușită! Bun venit în Premium.", "purchaseFailed" to "Achiziția a eșuat", "purchaseCancelled" to "Achiziție anulată", "restoreSuccess" to "Achiziții restaurate", "noPurchasesToRestore" to "Nicio achiziție de restaurat", "adUnlockSuccess" to "Funcție deblocată 30 de minute!", "adNotReady" to "Reclama nu este gata. Încearcă din nou.", "dailyAdLimitReached" to "Ai atins limita zilnică de deblocări", "cancelAnytime" to "Anulează oricând din Google Play", "workoutAnalytics" to "Analiză antrenamente",
        "biometricTracking" to "Monitorizare biometrică",  "addMeasurement" to "Adaugă măsurătoare", "bodyFat" to "Grăsime corporală", "waistCirc" to "Talie", "hipsCirc" to "Solduri", "thighsCirc" to "Coapse", "chestCirc" to "Piept", "armsCirc" to "Brațe",  "noMeasurements" to "Nicio măsurătoare încă",    "weeksAgo" to "săptămâni în urmă", "cm" to "cm", "percent" to "%", "deleteMeasurement" to "Șterge măsurătoarea", "biometricHistory" to "Istoric măsurători", "weightChart" to "Grafic greutate", "bodyFatChart" to "Grafic grăsime corporală", "circumferenceChart" to "Grafic circumferințe",   "biometricReminderTitle" to "Timpul pentru măsurători!", "biometricReminderText" to "Nu uita să îți înregistrezi măsurătorile corporale săptămânale.",  "streakChannelName" to "Memento serie", "streakReminderTitle" to "Nu uita să te antrenezi!", "streakReminderText" to "Antrenează-te astăzi pentru a-ți menține seria!",  "welcomeSoundLabel" to "Sunet de întâmpinare",
        "foodJournal" to "Jurnal alimentar",    "scan" to "Scanează", "scanBarcode" to "Scanează cod", "scanFoodAi" to "Scanează mâncarea cu AI", "scanning" to "Se scanează...", "scanBarcodeHelp" to "Asigură-te că Google Play Services este instalat și updatat", "noFoodEntries" to "Nicio intrare alimentară încă", "todaysMacros" to "Macronutrienții de azi", "stepsLabel" to "Pași", "activeTimeLabel" to "Timp activ", "caloriesLabel" to "Calorii", "proteinLabel" to "Proteine", "carbsLabel" to "Carbo", "fatLabel" to "Grăsimi", "breakfast" to "Mic dejun", "lunch" to "Prânz", "dinner" to "Cină", "snack" to "Gustare", "drinks" to "Băuturi", "mealPostWorkout" to "Post-antrenament", "selectMealType" to "Selectează tipul mesei",  "foodName" to "Nume aliment", "brandLabel" to "Marcă",     "fiber" to "Fibre", "searchFood" to "Caută un aliment", "foodSearchHint" to "Ex: ou, pui, orez", "quantity" to "Cantitate", "gramsShort" to "g", "piecesShort" to "buc", "addToJournal" to "Adaugă în jurnal", "manualEntryMode" to "Introdu manual", "noFoodFound" to "Alimentul nu e în listă", "enterManually" to "Introdu alimentul manual", "per100g" to "per 100g", "perPiece" to "per bucată",
        "aiTrainer" to "Antrenor AI", "aiTrainerWelcome" to "Salut! Sunt antrenorul tău AI", "aiTrainerHint" to "Întreabă-mă orice despre antrenamente, nutriție sau progres", "aiTrainerHistory" to "Istoric conversații", "noHistoryYet" to "Nu există istoric", "current" to "Actual", "askAiTrainer" to "Întreabă antrenorul...", "aiSuggestion1" to "Ce antrenament îmi recomanzi azi?", "aiSuggestion2" to "Cum pot să sporesc volumul?", "aiSuggestion3" to "Am nevoie de o zi de odihnă?", "aiSuggestion4" to "Cum să ies din platou?",
         "aiChipWater" to "Câtă apă mai am de băut?", "aiChipCalories" to "Câte calorii mai am?", "aiChipSteps" to "Câți pași am făcut azi?", "aiChipRecovery" to "Cum e recuperarea?", "aiChipTomorrow" to "Ce antrenament am mâine?",
         "aiAnsWater" to "Ai băut %s din %s ml. Mai ai %s ml — cam %s pahare de 250 ml.", "aiAnsWaterDone" to "Ai atins ținta de apă: %s din %s ml. Bravo!", "aiAnsCalories" to "Ai consumat %s din %s kcal. Mai ai %s kcal.", "aiAnsCaloriesDone" to "Ai atins ținta de %s kcal pentru azi.", "aiAnsProtein" to "Proteină: %s g din %s g. Mai ai %s g.", "aiAnsProteinDone" to "Ținta de proteină e atinsă: %s g.", "aiAnsSteps" to "Pași azi: %s din %s. Mai ai %s pași.", "aiAnsStepsDone" to "Ai atins ținta de pași: %s. Bravo!", "aiAnsRecovery" to "Recuperare medie: %s%%.", "aiAnsRecoveryTired" to "Grupe obosite: %s.", "aiAnsRecoveryFresh" to "Toate grupele musculare sunt refăcute.", "aiAnsDeload" to "Ești în săptămâna de deload.", "aiAnsTomorrowRest" to "Mâine e zi de odihnă.", "aiAnsTomorrowTrain" to "Mâine ai: %s.", "aiAnsNoData" to "Nu am date înregistrate pentru asta.",
        "aiBubbleHint" to "Sunt AI Trainer-ul tău — hai să te ajut!",
         "deleteAccount" to "Șterge contul", "exportData" to "Exportă datele mele", "syncSaved" to "Salvat pe server", "syncSyncing" to "Se sincronizează…", "syncOffline" to "Offline · se va salva", "syncError" to "Eroare de sincronizare", "suggestedWeight" to "Sugestie", "whyThis" to "De ce?", "applySuggestion" to "Aplică", "whyTopRangeEasy" to "Ai atins %d repetări cu RPE %d, cu rezervă. Creștem cu %.1f kg.", "whyHighRpe" to "RPE %d e aproape de eșec. Păstrăm greutatea până scade efortul.", "whyAddReps" to "Ești în interval. Adaugă repetări la aceeași greutate.", "whyTooHeavy" to "Sub %d repetări la RPE %d. Reducem cu %.1f kg.", "whyStalled" to "Fără progres de %d sesiuni. Deload local −10%%.", "whyBuildReps" to "Aproape de limita inferioară. Consolidăm repetările.", "whyTopRangeNoRpe" to "Ai atins %d repetări. Creștem cu %.1f kg.", "portionLabel" to "Porție", "favoriteMeals" to "Favorite", "saveAsFavorite" to "Salvează ca masă favorită",
        "exerciseHistory" to "Istoric exercițiu",  
        "favorite" to "Favorit",  "savedExercises" to "Exerciții Salvate", "noFavorites" to "Nu ai exerciții salvate încă", "tapStarToSave" to "Apasă steaua pentru a salva un exercițiu", "removeFavorite" to "Elimină de la favorite", 
        "addSet" to "Adaugă serie", "exerciseNotes" to "Notițe exercițiu", 
        "saveNotes" to "Salvează notițele", 
        "volume" to "Volum", "maxWeight" to "Greutate max", "maxReps" to "Rep max", "maxSet" to "Set max",
        "today" to "Astăzi", "thisWeek" to "Această săptămână", "thisMonth" to "Această lună",
        "totalVolumeLabel" to "Volum total",
        "guest" to "Oaspete", "loginWithGoogle" to "Conectare cu Google", "loginWithFacebook" to "Conectare cu Facebook",
        "close" to "Închide",  "profile" to "Profil",
        "appTagline" to "Antrenează-te. Progresează. Repetă.", "or" to "sau", "dark" to "Întunecat", "light" to "Luminos",
        "system" to "Sistem",  
        "selectTheme" to "Selectează tema", "settingsAndMore" to "Setări și mai multe", "workoutPlans" to "Planuri de antrenament",
        "muscleGroups" to "Grupe musculare",  "features" to "Funcții", "activity" to "Activitate", "tools" to "Instrumente", 
        "englishUS" to "Engleză", "romana" to "Română", "russkiy" to "Rusă", "ukrainska" to "Ucraineană",
        "francais" to "Franceză", "deutsch" to "Germană", "espanol" to "Spaniolă",
        "italiano" to "Italiană", "turkce" to "Turcă", "portugues" to "Portugheză", "polski" to "Poloneză",
        "motto1" to "Fiecare repetiție contează.", "motto2" to "Mai puternic decât ieri.",
        "motto3" to "Corpul tău, regulile tale.", "motto4" to "Împinge-ți limitele.",
        "motto5" to "Constanta învinge talentul.", "motto6" to "Disciplina este libertate.",
        "motto7" to "Fără scurtături.", "motto8" to "Câștigat, nu primit.",
        "motto9" to "Nu te opri când ești obosit. Oprește-te când ai terminat.", "motto10" to "Durerea de azi devine forța de mâine.",
        "motto11" to "Lucrurile mari nu vin niciodată din zona de confort.", "motto12" to "Nu devine niciodată mai ușor. Tu devii mai puternic.",
        "motto13" to "Nu trebuie să fii extrem, doar consecvent.", "motto14" to "Singura ta limită ești tu.",
        "motto15" to "Orice expert a fost cândva începător.", "motto16" to "Corpul atinge ceea ce mintea crede.",
        "motto17" to "Odihna face parte din proces, nu este dușmanul.", "motto18" to "Pașii mici din fiecare zi duc la rezultate mari.",
        "motto19" to "Antrenează-te ca și cum ți-e foame. Rămâi umil.", "motto20" to "Succesul este suma eforturilor mici repetate zilnic.",
        "goodMorning" to "Bună dimineața", "goodAfternoon" to "Bună ziua", "goodEvening" to "Bună seara", "readyForTraining" to "Gata de antrenament?",
        "daysConsecutive" to "zile consecutive", "todaysWorkout" to "Antrenamentul de azi", "seeTodaysExercises" to "Vezi exercițiile de azi",
        "todayYouRest" to "Azi te odihnești", "restDayMessage" to "Odihna este esențială pentru recuperarea musculară. Profită pentru a te reface și a te pregăti pentru următorul antrenament.",
        "restDayTip" to "Poți face întinderi ușoare sau o plimbare pentru a menține circulația sanguină.",
        "dayLabel" to "Ziua", "ofCycle" to "din ciclu",
        "howDoYouFeel" to "Cum te simți azi?", "prTargetLabel" to "ȚINTĂ PR", "moodTiredTitle" to "ȘEDINȚĂ UȘOARĂ", "moodTiredBody" to "Te simți obosit — am scăzut o serie la fiecare exercițiu, ca să rămâi constant.", "moodEnergicTitle" to "ZI ENERGICĂ", "moodEnergicBody" to "Ai o serie în plus la fiecare exercițiu. Ținta de PR e marcată pe un exercițiu de mai jos.",  "tiredLabel" to "Obosit", "normalLabel" to "Normal", "energeticLabel" to "Energic", "moodRestSubtitle" to "Zi de repaus — antrenamentul de azi rămâne neschimbat", "moodRestTitle" to "Recuperare", "moodRestBody" to "Somn 7-9 h și mobilitate ușoară azi. Starea ta rămâne în istoric și contează pentru sugestia de deload.", "moodDeloadTitle" to "Mai multe zile cu energie scăzută", "moodDeloadBody" to "Oboseala se repetă de câteva zile. Ia în calcul o săptămână de deload — volum redus, aceleași mișcări.", "moodSwipeHint" to "Glisează pentru mai multe sfaturi",
         "moodTiredSubtitle" to "Azi mergi mai ușor", "moodNormalSubtitle" to "Păstrează ritmul", "moodEnergeticSubtitle" to "Zi de putere",
         "technicalTip" to "Sfat tehnic",
        "weeklySummary" to "Rezumat săptămânal", "lastWeekLabel" to "săpt. trecută",
        "goalLabel" to "Sfat obiectiv", "volumeLabel" to "Volum", "topExerciseLabel" to "Top exercițiu",
        "nutritionLabel" to "Nutriție", "motivationLabel" to "Motivație",
        "gpsCardioMap" to "Cardio", "startTracking" to "Pornește urmărirea", 
        "chatTitle" to "Chat",
        "friendProfileTitle" to "Profil",
        "chatEmpty" to "Niciun mesaj încă. Salută-l! 👋",
        "typeMessage" to "Scrie un mesaj...",
        "send" to "Trimite",
        "lastActivity" to "Ultima activitate",
        "totalVolume" to "Volum total",
        "inviteToChallenge" to "Provocă",
        "inviteChallengeMessage" to "🏆 Te provoc la {challenge}!",
        "removeFriendConfirmTitle" to "Elimini prietenul?",
        "removeFriendConfirmText" to "Îl vei elimina pe {name} din lista de prieteni.",
        "youLabel" to "Tu",
        "noChallengeRanking" to "Nu sunteți amândoi într-o provocare luna aceasta.",
        "chatNotificationTitle" to "Mesaj nou",
        "chatNotificationText" to "{name} ți-a trimis un mesaj.",
        "readLabel" to "Citit",
        "contactInfo" to "Informații",
        "contactSendMessage" to "Trimite un mesaj",
        "contactName" to "Nume",
        "contactMessage" to "Mesaj",
        "contactSend" to "Trimite",
        "contactMessageSent" to "Mesaj trimis",
        "contactThankYou" to "Mulțumim! Te contactăm în curând.",
        "contactNameRequired" to "Numele este obligatoriu.",
        "contactEmailInvalid" to "E-mail invalid.",
        "contactMessageMin" to "Minim 10 caractere.",
        "contact" to "Contact",
        "servingLabel" to "PORȚIE",
        "drinkLabel" to "Bea",
        "rhythmLabel" to "Ritm",
        "glassEveryHourTip" to "Un pahar pe oră te ajută să rămâi pe drumul bun.",
"gpsCardioMap" to "Cardio", "startTracking" to "Pornește urmărirea", 
        "monthlyChallengesTitle" to "Provocari lunare", "monthlyChallengesSubtitle" to "5 provocari noi in fiecare luna",
        "challengeStrengthTitle" to "Forta (Push/Pull/Legs)", "challengeStrengthDesc" to "Alege un split (Push, Pull sau Legs) si acumuleaza 1000 de repetari in 30 de zile.",
        "challengeHypertrophyTitle" to "30 Days Challenge - Hypertrofie & Volum", "challengeHypertrophyDesc" to "Completeaza antrenamente de hipertrofie 30 de zile la rand.",
        "challengeCardioEnduranceTitle" to "30 Days Challenge - Cardio & Rezistenta", "challengeCardioEnduranceDesc" to "Completeaza 30 de zile de cardio (minim 20 min/zi).",
        "challengeStepsTitle" to "10.000 pasi zilnic", "challengeStepsDesc" to "Mentine o medie de minimum 10.000 de pasi in fiecare zi timp de 30 de zile.",
        "challengeKmTitle" to "100 km intr-o luna", "challengeKmDesc" to "Parcurge 100 de kilometri prin alergare sau mers alert in 30 de zile.",
        "joinChallenge" to "Inscrie-te", "enrolledChallenge" to "Inscris", "chooseSplit" to "Alege split-ul",
        "startCamera" to "Porneste Camera AI", "addManual" to "Adauga manual", "syncSteps" to "Sincronizeaza pasii", "syncKm" to "Sincronizeaza km",
        "challengeCalendar" to "Calendar", "verifiedAI" to "Verificat AI", "viewAllChallenges" to "Vezi toate provocarile",         "pauseTracking" to "Pauză", "resumeTracking" to "Continuă",
        "challengeLabel" to "PROVOCARE",
        "challenge30Days" to "30 ZILE",
        "challengeMembersIn" to "membri deja înscriși",
        "challengeCommunity" to "Construiește cu comunitatea",
        "challengeJoin" to "ÎNSCRIE-TE",
        "challengeJoined" to "ÎNSCRIS",
        "challengeProgram" to "Program",
        "challengeMembersWord" to "membri",
        "challengeDayWord" to "Ziua",
        "challengeRepsWord" to "repetări",
        "challengeDaysWord" to "zile",
        "challengeStepsWord" to "pași",
        "challengeKmWord" to "km",
        "challengeSecWord" to "sec",
        "chStrengthTitle" to "Triada Forței",
        "chHypertrophyTitle" to "Hipertrofie & Volum",
        "chCardioTitle" to "Cardio & Rezistență",
        "chSquatsTitle" to "Genuflexiuni & Forță",
        "chCoreTitle" to "Core & Control",
        "chStrengthTagline" to "Prezent. Nivel superior.",
        "chHypertrophyTagline" to "Hipertrofie & Volum",
        "chCardioTagline" to "Cardio & Rezistență",
        "chSquatsTagline" to "Genuflexiuni & Forță",
        "chCoreTagline" to "Core & Control",
        "chStrengthDesc" to "Depășește-ți limitele. Construiește consecvență. Un antrenament pe rând.",
        "chHypertrophyDesc" to "Antrenează-te cu intenție. Construiește masă musculară. Fiecare serie contează.",
        "chCardioDesc" to "Crește ritmul. Construiește rezistență. Mergi mai departe în fiecare zi.",
        "chSquatsDesc" to "Construiește-ți baza. Găsește-ți forța. Fiecare repetare contează.",
        "chCoreDesc" to "Stăpânește-ți mișcarea. Construiește stabilitate. Devino mai puternic din centru.",
        "chStrengthF1" to "Antrenamente zilnice",
        "chStrengthF2" to "Antrenament cu greutatea corpului",
        "chStrengthF3" to "Toate nivelurile",
        "chHypertrophyF1" to "Suprasolicitare progresivă",
        "chHypertrophyF2" to "Volum de antrenament",
        "chHypertrophyF3" to "Recuperare inteligentă",
        "chCardioF1" to "Progres constant",
        "chCardioF2" to "Antrenament pe intervale",
        "chCardioF3" to "Recuperare activă",
        "chSquatsF1" to "Formă perfectă",
        "chSquatsF2" to "Progres zilnic",
        "chSquatsF3" to "Partea inferioară mai puternică",
        "chCoreF1" to "Stabilitate core",
        "chCoreF2" to "Mișcare controlată",
        "chCoreF3" to "Forță totală",
        "chStrengthFooter" to "30 de zile. O versiune mai puternică a ta.",
        "chHypertrophyFooter" to "30 de zile. Mai mult volum. Obiceiuri mai puternice.",
        "chCardioFooter" to "30 de zile. Mai multă rezistență. Obiceiuri mai puternice.",
        "chSquatsFooter" to "30 de zile. Genuflexiuni mai adânci. Obiceiuri mai puternice.",
        "chCoreFooter" to "30 de zile. Mai mult control. Obiceiuri mai puternice.",
        "challengeLeaderboard" to "Clasament",
        "leaderboardRank" to "#",
        "leaderboardYou" to "Tu",
        "leaderboardMembers" to "participanți",
        "leaderboardEmpty" to "Niciun participant încă",
        "leaderboardFriends" to "Prieteni",
        "leaderboardAll" to "Toți",
        "viewLeaderboard" to "Vezi clasament",
        "challengeStreakWord" to "serie",
        "progTriadTitle" to "Triada Forței",
        "progTriadDesc" to "1.000 flotări, 500 dips și 300 tracțiuni în 30 de zile. Împarți repetările cum vrei.",
        "progPyramidTitle" to "Piramida de 14 zile",
        "progPyramidDesc" to "Ziua 1: 10 repetări. Crești cu 5 pe zi până la 75 în ziua 14.",
        "progPlankTitle" to "Plank 5 minute",
        "progPlankDesc" to "Începi cu 45 de secunde și adaugi 10 secunde zilnic până la 5 minute.",
        "progTest100Title" to "Testul 100",
        "progTest100Desc" to "100 de repetări pe zi timp de 21 de zile, în câte serii vrei.",
        "progGvtTitle" to "Săptămâna 10x10",
        "progGvtDesc" to "7 zile: 10 serii x 10 repetări la 60% din maxim, o grupă musculară pe zi.",
        "progDropSetTitle" to "Drop Set Extrem",
        "progDropSetDesc" to "Ultimul exercițiu: 3 scăderi consecutive de greutate, fără pauză.",
        "progLinearTitle" to "Progresie liniară",
        "progLinearDesc" to "Crești cu 2,5 kg pe săptămână la 3 exerciții compuse alese.",
        "progStepsTitle" to "10.000 de pași zilnic",
        "progStepsDesc" to "Minimum 10.000 de pași în fiecare zi, 30 de zile fără nicio zi ratată.",
        "prog100kmTitle" to "100 km într-o lună",
        "prog100kmDesc" to "Alergare sau mers alert: 100 km în 30 de zile (aproximativ 3,3 km pe zi).",
        "progTabataTitle" to "Tabata zilnic",
        "progTabataDesc" to "14 zile: 8 runde de 20 secunde efort maxim și 10 secunde pauză.",
        "progSquatPyramidTitle" to "Piramida de 14 zile",
        "progSquatPyramidDesc" to "Genuflexiuni: 10 repetări în ziua 1, +5 pe zi până la 75 în ziua 14.",
        "progSquatTestTitle" to "Testul 100",
        "progSquatTestDesc" to "100 de genuflexiuni pe zi timp de 21 de zile, în câte serii vrei.",
        "progFormTitle" to "Formă perfectă",
        "progFormDesc" to "Tempo controlat, amplitudine completă și genunchi aliniați cu vârfurile.",
        "progCoreStabilityTitle" to "Stabilitate core",
        "progCoreStabilityDesc" to "Dead bug, bird dog și hollow hold: 3 serii din fiecare, zilnic.",
        "progCoreControlTitle" to "Control & respirație",
        "progCoreControlDesc" to "Mișcări lente, abdomen încordat și respirație controlată la fiecare repetare.",
        "distance" to "Distanță", "pace" to "Ritm", "speed" to "Viteză", "duration" to "Durată",
        "avgSpeed" to "Viteză medie", "avgPace" to "Ritm mediu", "metricsLabel" to "Indicatori",
        "pulse" to "Puls", "heartRateMin" to "Minim", "heartRateMax" to "Maxim",
        "connectWatch" to "Conectează ceasul",
        "connectWatchHint" to "Pulsul este măsurat doar dacă aplicația este conectată la un ceas prin Health Connect.",
        "noHeartRateData" to "Nu există date despre puls încă.",
        "savedRoutes" to "Rute salvate", "noSavedRoutes" to "Nicio rută salvată încă",
        "routeName" to "Nume rută", "saveRoute" to "Salvează ruta", "deleteRoute" to "Șterge ruta",
        "locationPermissionRequired" to "Permisiunea de locație este necesară",
        "restDaysTitle" to "Zile de odihnă & Deload", "restDaysSubtitle" to "Recuperare programată, întinderi, yoga ușoară",
        "restHubSubtitle" to "Yoga, întinderi, respirație și somn — recuperare activă pentru azi",
        "restBreathe" to "Respiră", "boxBreathing" to "Respirație pe casetă 4-4-4",
        "restInhale" to "Inspiră", "restHold" to "Ține", "restExhale" to "Expiră",
        "restCycle" to "Ciclu", "restCycles" to "cicluri",
        "restYoga" to "Yoga", "restStretch" to "Întinderi", "restSleep" to "Somn",
        "restPlan" to "Plan", "restGuided" to "ghidată", "remainingLabel" to "rămase", "aiAnsTodayRest" to "Azi e zi de odihnă — lasă mușchii să se refacă.", "aiAnsTodayTrain" to "Azi antrenezi: %s.", "aiAnsWeek" to "Săptămâna asta: %s din %s antrenamente planificate făcute.", "aiAnsStreak" to "Serie curentă: %s zile.", "aiAnsSleep" to "Noaptea trecută ai dormit %sh %sm.", "aiAnsSleepUnknown" to "Nu am date despre somn (Health Connect nu e conectat).",
        "planSubtitle" to "Săptămâna de deload · -50% volum · zile de odihnă",
        "sleepSubtitle" to "Somnul nopții trecute de pe ceas",
        "sleepLastNight" to "Noaptea trecută",
        "sleepStages" to "Faze",
        "sleepDeep" to "Profund", "sleepRem" to "REM", "sleepLight" to "Ușor", "sleepAwake" to "Treaz",
        "sleepGoal" to "Țintă de somn",
        "sleepLoading" to "Citesc noaptea trecută…",
        "sleepNoData" to "Nu am găsit o sesiune de somn. Deschide aplicația ceasului și sincronizeaz-o cu Health Connect.",
        "sleepUnavailable" to "Health Connect nu este disponibil pe acest dispozitiv.",
        "sleepUpdateRequired" to "Actualizează Health Connect pentru a citi datele de somn.",
        "sleepOpenStore" to "Deschide Play Store",
        "sleepInstallHealthConnect" to "Instalează Health Connect",
        "sleepPermissionHint" to "Permite accesul la somn ca să vezi cum a fost noaptea trecută și când ai adormit.",
        "sleepConnect" to "Conectează Health Connect",
        "sleepRefresh" to "Reîncarcă",
        "sleepAdviceShort" to "Sub 6 ore — tratează ziua ca recuperare: yoga ușoară și respirație.",
        "sleepAdviceOk" to "Noapte decentă — menține intensitatea moderată azi.",
        "sleepAdviceGood" to "Noapte bună — poți antrena conform planului.",
        "sessionComplete" to "Sesiune completă",
        "breatheHint" to "Urmărește cercul: inspiră când crește, expiră când scade",
        "nextRestDayShort" to "Următoarea pauză",
        "deloadWeek" to "Săptămâna de deload", "recoverySchedule" to "Program recuperare",
        "stretching" to "Întinderi", "lightYoga" to "Yoga ușoară", "foamRolling" to "Foam rolling",
         "nextRestDay" to "Următoarea zi de odihnă",
        "muscleNeedsRest" to "Mușchiul are nevoie de odihnă", 
        "deloadInfo" to "Informații deload", "suggestedActivities" to "Activități sugerate",
        
        "activeRecovery" to "Recuperare activă", "lightWalk" to "Plimbare ușoară",
        "save" to "Salvează",
        "allGood" to "Totul e bine", "alreadyHaveAccount" to "Ai deja cont?", "autoDeloadEnabled" to "Deload automat activat",
        "avgRecovery" to "Recuperare medie", "caloriesBurned" to "Calorii arse", "confirmPassword" to "Confirmă parola",
        "createAccountTitle" to "Creează cont", "deloadActive" to "Deload activ", "deloadHistory" to "Istoric deload",
        "deloadInterval" to "Interval deload", "deloadNewValue" to "Valoare nouă", "deloadNormalValue" to "Valoare normală",
        "deloadPreview" to "Previzualizare deload", "deloadPreviewSubtitle" to "Vezi planul redus pentru următorul deload", "deloadActiveThisWeek" to "Deload activ săptămâna aceasta",         "recommendedForYou" to "Recomandat pentru tine", "tapToSchedule" to "Apasă pentru a programa", "dontHaveAccount" to "Nu ai cont?", "emailError" to "Email invalid",
        "endDeload" to "Încheie deload", "foamRollingDescription" to "Eliberează tensiunea musculară cu role de spumă",
        "heightCm" to "Înălțime (cm)", "lissDescription" to "Cardio ușor pentru recuperare activă",
        "loginInstead" to "Conectează-te în schimb", "musclesTiredCount" to "mușchi obosiți",
        "nameError" to "Numele este obligatoriu", "nameField" to "Nume", "optional" to "Opțional",
        "passwordError" to "Parola trebuie să aibă minimum 8 caractere", "passwordMismatch" to "Parolele nu se potrivesc",
        "passwordStrengthMedium" to "Medie", "passwordStrengthStrong" to "Puternică", "passwordStrengthWeak" to "Slabă",
        "privacyPolicyLink" to "Politică de confidențialitate", "recoveryTargeted" to "Recuperare țintită",
         "startDeload" to "Începe deload", "stretchingDescription" to "Îmbunătățește flexibilitatea și mobilitatea", "warmupStretch" to "Întindere de încălzire", "cooldownStretch" to "Întindere de răgaz",
        "termsAndConditions" to "Termeni și Condiții", "termsPrefix" to "Prin continuare, ești de acord cu",
        "timeForDeload" to "E timpul pentru deload", "weeks" to "săptămâni",
        "deloadReasonAuto" to "E timpul pentru deload",
        "deloadReasonGeneral" to "Deload general",
        "deloadDueBanner" to "Redu volumul în această săptămână pentru recuperare completă",
        "dailyIntake" to "Aport zilnic",
        "bio" to "Bio",
        "currentPassword" to "Parola curentă",
        "newPassword" to "Parolă nouă",
        "confirmNewPassword" to "Confirmă parola nouă",
        "changeLabel" to "Schimbă",
        "currentPasswordRequired" to "Parola curentă este obligatorie",
        "passwordTooShort" to "Parola nouă trebuie să aibă cel puțin 8 caractere",
        "enterPasswordToConfirm" to "Introdu parola pentru a confirma",
        "passwordRequiredToDelete" to "Parola este obligatorie pentru ștergerea contului",
        "lowLabel" to "Scăzut",
        "highLabel" to "Ridicat",
        "newChat" to "Conversație nouă",
        "serverSettings" to "Setări server",
        "deloadWhyTitle" to "De ce deload?",
        "deloadWhyBody" to "Antrenamentul intens timp de %d săptămâni acumulează oboseală. O săptămână de deload reduce volumul, ca mușchii să se recupereze complet și să revii mai puternic.",
        "deloadDuration" to "Durată",
        "deload1Week" to "1 săptămână",
        "deload2Weeks" to "2 săptămâni",
        "deloadReduction" to "Reducere",
        "deloadCompound" to "CMP",
        "deloadNoHistory" to "Niciun deload încă. După ce completezi o săptămână de deload, aceasta va apărea aici cu progresul de recuperare.",
        "editRestDay" to "Editează ziua de odihnă",
        "deloadDayOf" to "Ziua %d din %d",
        "gpsSearching" to "Caut semnal GPS...",
        "gpsError" to "Eroare GPS",
        "running" to "Alergare",
        "cycling" to "Ciclism",
        "walking" to "Mers pe jos",
        "routePoints" to "Puncte",
        "paused" to "Pauză", "estimatedOneRm" to "1RM estimat", "nextSetSuggestion" to "Setul următor", "setTypeWarmup" to "Încălzire", "setTypeWorking" to "Lucru", "setTypeDrop" to "Drop", "setTypeAmrap" to "AMRAP", "setTypePaused" to "Pauză", "setTypeTempo" to "Tempo", "rpeLabel" to "RPE",  "messages" to "Mesaje", "noMessagesYet" to "Niciun mesaj", "noUnreadMessages" to "Niciun mesaj necitit", "noReadMessages" to "Niciun mesaj citit", "searchAllExercises" to "Cauta toate exercitiile", "results" to "rezultate", "workoutDeleted" to "Antrenamentul a fost sters", "messageDeleted" to "Notificarea a fost stearsa", "markAllRead" to "Marcheaza tot citit", "clearAll" to "Sterge tot", "notificationDeleted" to "Notificarea a fost stearsa",           
         
        
        
        
        
        
        
        
        
        "steps" to "pași",
        "timerFinished" to "Timpul a expirat!",
        "timeToStartNextSet" to "Gata pentru următoarea serie!", "restTimerChannelName" to "Cronometru pauză", "restTimerDoneTitle" to "Pauza s-a terminat!", "restTimerDoneText" to "Gata pentru următoarea serie!",
        "weeksSinceLastDeload" to "Săptămâni de la ultimul deload", "weightKg" to "Greutate (kg)",
        "yogaDescription" to "Relaxare și mobilitate prin yoga ușoară",
        "mostTrained" to "Cel mai exersat",
        "allExercises" to "Toate exercițiile",
        "vsPrevious" to "vs anterioară",
        "sessions" to "ședințe",
        "gpsDisabledTitle" to "GPS dezactivat",
        "gpsDisabledMessage" to "Activează GPS-ul din setările telefonului pentru a putea urmări ruta în timp real.",
        "openSettings" to "Deschide setările",
         "weightKgLabel" to "Greutate (kg)", "repsLabel" to "Reps",
        "estimated1rm" to "1RM estimat", "intensityZones" to "Zone de intensitate",
        "zoneStrength" to "Forță (1-2 reps)", "zoneStrengthHypertrophy" to "Forță-Hipertrofie (3-5 reps)",
        "zoneHypertrophy" to "Hipertrofie (6-8 reps)", "zoneHypertrophyEndurance" to "Hipertrofie-Anduranță (10-12 reps)",
        "zoneEndurance" to "Anduranță (15+ reps)", 
        "totalVolumeLabel" to "Volum total", "muscleGroups" to "Grupe musculare", "weeklyTab" to "Săptămânal",
         "pbsTab" to "PB-uri", "statsMax" to "Max", "statsVol" to "Vol", "statsNew" to "Nou", "minShort" to "min",
        "keepTraining" to "Continuă antrenamentul pentru a-ți depăși recordurile!",
        "plateCalculatorTitle" to "Calculator discuri", "strengthTools" to "Laborator de forță", "targetWeightLabel" to "Greutate țintă",
        "menu" to "Meniu",
        "foodNamePlaceholder" to "Ex: Piept de pui", "brandPlaceholder" to "Ex: Farm Foods", "backendServerAddress" to "Adresa serverului backend:", "aiApiKeyOptional" to "Cheie API AI Trainer (opțional):", "leaveEmptyForDefaultServer" to "Lasă gol pentru URL-ul implicit al serverului. Cheia API e necesară doar dacă serverul are autentificare activată.", "kcal" to "KCAL", "deleteAccountWarning" to "Această acțiune este permanentă și nu poate fi anulată. Toate datele tale vor fi șterse.", "yes" to "DA", "no" to "NU", "setStepGoal" to "Setează obiectivul de pași", "enterDailyStepGoal" to "Introdu obiectivul tău zilnic de pași",
        "history" to "Istoric", "deleteChat" to "Șterge chatul", "bodyAnatomy" to "Anatomia corpului", "leaveEmptyIfAuthDisabled" to "Lasă gol dacă autentificarea este dezactivată", "floatingWindow" to "Fereastră plutitoare", "float" to "Plutitoare", "clear" to "Șterge", "decrease" to "Scade", "increase" to "Crește", "exercise" to "Exercițiu", "top" to "TOP", "play" to "Redare", "reset" to "Resetează", "selected" to "Selectat", "loadingPlaylists" to "Se încarcă playlisturile...", "failedToLoadPlaylists" to "Nu s-au putut încărca playlisturile", "noPlaylistsFound" to "Nu s-au găsit playlisturi", "createPlaylistFirst" to "Creează mai întâi un playlist pe Spotify", "authenticationFailed" to "Autentificare eșuată", "unknownError" to "Eroare necunoscută", "selectPlaylist" to "Selectează playlistul", "choosePlaylist" to "Alege un playlist pentru antrenamentul tău", "tracks" to "piese", "connectToSpotify" to "Conectează-te la Spotify", "spotifyAccessDescription" to "Accesează playlisturile tale și setează coloana sonoră perfectă pentru antrenament", "loginWithSpotify" to "Autentificare cu Spotify", "spotifyRedirectInfo" to "Vei fi redirecționat către Spotify pentru autorizare", "navy" to "Navy", "bmi" to "BMI", "exportBackup" to "Exportă backup",
        "barWeightLabel" to "Greutate bară", "lbsKg" to "lbs/kg",
        "platesPerSide" to "Discuri pe fiecare parte", "plateUnit" to "disc",
        "eachSide" to "pe fiecare parte", "total" to "Total",
        "weightTooLight" to "Greutatea este prea mică pentru discuri (doar bară:",
        "plateCalcNote" to "Calculatorul de discuri calculează automat ce discuri trebuie adăugate pe bară pentru a obține greutatea totală dorită.", "oneRmCalcNote" to "Estimează maximul dintr-o repetare din orice greutate și număr de repetări și vezi zonele de antrenament pentru forță, hipertrofie și rezistență.",
        "howToGet" to "Cum să obții:",
        "gender" to "Gen", "age" to "Varsta", "method" to "Metoda", "waistCm" to "Talie (cm)", "neckCm" to "Gat (cm)", "hipsCm" to "Solduri (cm)", "estimatedBodyFat" to "Grasime corporala estimata", "navyMethodInfo" to "Metoda Marina: foloseste un fleximetru pentru a masura circumferintele",  "bodyFatCalculator" to "Calculator grasime corporala", "newPRs" to "Noi Recorduri Personale", "exerciseBreakdown" to "Detalii Exercitii", "done" to "Gata", "weightGoal" to "Obiectiv Greutate", "currentWeight" to "Greutate Curenta", "target" to "Obiectiv", "deadline" to "Termen limita", "goalDetails" to "Detalii Obiectiv", "startWeight" to "Greutate Start", "targetWeight" to "Greutate Obiectiv",  "noActiveGoal" to "Niciun obiectiv activ", "setGoalToTrack" to "Seteaza un obiectiv pentru a urmari progresul",         "setGoal" to "Seteaza Obiectiv", "pastGoals" to "Obiective Anterioare", "calculate" to "Calculeaza",
        "weightEvolution" to "Evolutie Greutate", "measurements" to "masuratori", "startedOn" to "Inceput pe", "editGoal" to "Editeaza obiectiv",
        "equipDumbbells" to "Gantere", "equipBarbell" to "Bară", "equipMachine" to "Mașină", "equipCable" to "Cablu", "equipBodyweight" to "Greutate corp", "equipEZBar" to "Bară EZ", "equipSmithMachine" to "Mașină Smith", "equipKettlebell" to "Kettlebell", "equipStabilityBall" to "Bălans stabilitate", "equipSledMachine" to "Mașină sanie", "equipBand" to "Bandă",
        "energizeLabel" to "Energizează-te",
        "performLabel" to "Performanță",
        "pushItLabel" to "Impinge",
        "openSpotifyLabel" to "Deschide Spotify",
        "tapToPlayLabel" to "Apasă pentru a asculta pe Spotify",
        "startingWorkoutLabel" to "Pornim muzica de antrenament...",
        "signUpSuccessMessage" to "Cont creat cu succes! Te rugam sa te loghezi.",
        "trainingSectionLabel" to "Antrenament", "account" to "Cont", "socialSectionLabel" to "Social", "dailySectionLabel" to "Zilnic", "frequencyLabel" to "Frecvență", "xPerWeek" to "x / săpt", "editProfile" to "Editează profilul", "memberSince" to "Membru din", "changePassword" to "Schimbă parola",
        "updateTitle" to "Versiune nouă disponibilă", "updateMessage" to "Kinetic %s a fost lansată. Ai instalată versiunea v%s.\n\nApasă pentru a descărca noul APK.",         "updateDownload" to "Descarcă", "updateLater" to "Mai târziu",
        "goalComplete" to "Obiectiv atins!", "waterStreak" to "Șir de hidratare", "waterStreakShort" to "Serie", "waterAvgShort" to "Medie 7z", "waterBestShort" to "Record",  "ofGoal" to "din obiectiv", "editWaterGoal" to "Editează obiectivul de apă", "newWaterGoal" to "Nou obiectiv (ml)",
        "undo" to "Anulează",
        "workoutReminderTitle" to "Antrenamentul de azi",
        "workoutReminderBody" to "E timpul să construiești forță. Concentrează-te pe __GROUPS__ astăzi. Depune efort maxim la fiecare serie și depășește-ți recordurile personale.",
        "workoutReminderText" to "Astăzi e ziua de antrenament! Pregătește-te!", "syncCompleteTitle" to "Sincronizare reușită", "syncCompleteText" to "Datele tale de antrenament au fost sincronizate în cloud.", "syncFailedTitle" to "Sincronizare eșuată", "syncFailedText" to "Nu am putut sincroniza datele. Verifică conexiunea la internet și încearcă din nou.", "updateAvailableTitle" to "Actualizare disponibilă", "updateAvailableText" to "Versiunea __VERSION__ e gata de instalare. Deschide setările pentru a descărca.", "streakTitle" to "__COUNT__ zile la rând!", "streakText" to "Incredibil! Ai antrenat __COUNT__ zile la rând. Continuă așa!", "newPrTitle" to "Record personal nou!", "newPrText" to "Ai ridicat __WEIGHT__ kg la __EXERCISE__. Un nou PR!", "restDayMsgTitle" to "Zi de odihnă", "restDayMsgText" to "Azi e ziua ta de odihnă. Recuperarea e la fel de importantă ca antrenamentul.", "planSharedTitle" to "Plan partajat", "planSharedText" to "Ai partajat \"__PLAN__\" cu __NAME__.", "seedWelcomeTitle" to "Bun venit la KINETIC!", "seedWelcomeText" to "Călătoria ta de fitness începe aici. Urmărește antrenamentele, stabilește obiective și doboară-ți recordurile.", "seedHydrationTitle" to "Hidratează-te", "seedHydrationText" to "Apa băută în timpul antrenamentului îmbunătățește performanța cu până la 20%. Setează un memento!", "seedInboxTitle" to "Nou: Inboxul de mesaje", "seedInboxText" to "Aici primești memento-uri de antrenament, notificări de sincronizare și alerte de realizări.",
        "workoutChannelName" to "Remindere antrenament",
        "weeklySummaryTitle" to "Rezumatul săptămânii",
        "weeklySummaryText" to "Ai antrenat de __COUNT__ ori săptămâna aceasta! Continuă!",
        "weeklySummaryChannelName" to "Rezumat săptămânal",
        "streakReminderTitle" to "Nu întrerupe seria!",
        "streakReminderText" to "Antrenează-te azi ca să îți menții seria de __STREAK__ zile!",
        "streakChannelName" to "Remindere serie",
        "goalProgressTitle" to "Progresul pașilor",
        "goalProgressText" to "Ai atins __PERCENT__% din obiectivul de pași! (__CURRENT__/__GOAL__)",
        "goalProgressChannelName" to "Progres obiectiv",
        "achievementTitle" to "Realizare deblocată!",
        "achievementText" to "Felicitări! Ai deblocat un nou badge!",
        "achievementChannelName" to "Realizări",
        "tutorialTitle" to "Bine ai venit în Kinetic",
        "tutorialSkip" to "Sari",
        "tutorialNext" to "Următorul",
        "tutorialDone" to "Am înțeles!",
        "tutorialPage1Title" to "Inelele Dashboard",
        "tutorialPage1Desc" to "Urmărește-ți progresul zilnic cu inelele de activitate. Pași, calorii și finalizarea antrenamentului la o privire.",
        "tutorialPage2Title" to "Începe un Antrenament",
        "tutorialPage2Desc" to "Alege dintre peste 1.300 de exerciții. Urmărește seturile, repetările și greutățile cu timeri de odihnă inteligenți.",
        "tutorialPage3Title" to "Grupe Musculare",
        "tutorialPage3Desc" to "Vizualizează ce mușchii ai antrenat și care au nevoie de recuperare. Progres echilibrat garantat.",
        "tutorialPage4Title" to "Urmărire Recuperare",
        "tutorialPage4Desc" to "Monitorizează recuperarea musculară pe 72 de ore. Știi când ești gata să te antrenezi din nou.",
        "tutorialPage5Title" to "Statistici și Progres",
        "tutorialPage5Desc" to "Urmărește-ți creșterea forței în timp cu grafice detaliate, recorduri personale și serii.",
        "tutAnn1" to "Inelele activității — pași, calorii, antrenament", "tutAnn2" to "Sfaturile asistentului fitness",
        "tutAnn3" to "Lista de exerciții cu serii, repetări, greutate", "tutAnn4" to "Salvează seturile cu o singură apăsare",
        "tutAnn5" to "Volum și recorduri personale", "tutAnn6" to "Rezumat săptămânal și serii",
        "tutorialCtaTitle" to "Ești gata de primul antrenament?", "tutorialCtaDesc" to "Antrenamentul tău e deja pregătit. Apasă Start și începe.",
        "help" to "Ajutor",
        "journalOf" to "din", "journalMeals" to "mese", "journalReached" to "atins",
        "aiInsightProteinLow" to "Ești cu %d g sub ținta de proteine. Recomandăm o sursă slabă în grăsimi (piept de pui, brânză cottage) în fereastra anabolică de seară.",
        "aiInsightOnTrack" to "Macro-urile sunt pe traseu pentru azi. Distribuie proteinele uniform la mesele rămase pentru sinteză proteică optimă.",
        "aiInsightOverCalories" to "Ai depășit ușor ținta calorică. O plimbare de 30 de minute sau o sesie cardio ușoară reechilibrează ziua.",
        "aiInsightTitle" to "Kinetic AI Insight",
        "metabolicCalculator" to "Calculator Metabolic",
        "waterDailyHeader" to "Hidratare Zilnică",
        "waterNextGlass" to "Următorul pahar",
        "waterNextGlassNone" to "Pe traseu — continuă așa!",
        "waterQuickRefuel" to "Alimentare Rapidă",
        "waterGlass" to "Pahar",
        "waterSportsBottle" to "Sticlă sport",
        "waterBigShaker" to "Shaker mare",
        "waterHourlyLog" to "Jurnal Orar",
        "waterLogEntries" to "înregistrări",
        "waterExportLog" to "Exportă Log",
        "waterLast7Days" to "Ultimele 7 zile", "waterSeeAll" to "Vezi tot", "waterShowLess" to "Mai puțin",
        "waterExportToast" to "Log exportat în Downloads/Kinetic_Hydration_Log.csv",
        "waterExportError" to "Export eșuat",
        "waterCtxGeneral" to "Hidratare generală",
        "waterCtxMorningActivation" to "Activare matinală",
        "waterCtxPreWorkout" to "Pre-antrenament",
        "waterCtxPostWorkout" to "Post-antrenament",
        "waterCtxWorkout" to "Antrenament în curs",
        "waterCtxMeal" to "La masă",
        "waterCtxDeskBreak" to "Pauză birou",
        "waterCtxEvening" to "Hidratare de seară",
        "waterCtxEarlyAm" to "Hidratare de noapte",
        "waterStageOptimal" to "STAGIU HIDRIC OPTIM",
        "waterStageLow" to "STAGIU HIDRIC: SCĂZUT",
        "waterStageMid" to "STAGIU HIDRIC MODERAT",
        "waterSmartReminders" to "Notificări inteligente la fiecare 90 min",
        "kineticSystem" to "Sistem Kinetic",
        "metabolicAiEngine" to "AI CALIBRAT · DUAL-FORMULA ENGINE",
        "metabolicProfile" to "Profil Biometric",
        "metabolicDualKatch" to "Dual-formulă activă (Katch)",
        "metabolicMale" to "Masculin",
        "metabolicFemale" to "Feminin",
        "metabolicAge" to "VÂRSTĂ",
        "metabolicYears" to "ani",
        "metabolicHeight" to "ÎNĂLȚIME",
        "metabolicWeight" to "GREUTATE",
        "metabolicBodyFat" to "PROCENT GRĂSIME CORPORALĂ",
        "metabolicTapKatch" to "Tap pentru activare Katch-McArdle",
        "metabolicActivityLevel" to "Nivel Activitate Săptămânală",
        "metabolicPal" to "MULTIPLICATOR PAL",
        "metabolicLightly" to "Ușor Activ",
        "metabolicModerate" to "Moderat",
        "metabolicIntense" to "Intens",
        "metabolicBmrVsTotal" to "METABOLISMUL DE BAZĂ VS TOTAL",
        "metabolicHybrid" to "CALCUL HIBRID",
        "metabolicTdeeBurn" to "CONSUM TDEE",
        "metabolicKcalPerDay" to "kcal / zi",
        "metabolicBmrVital" to "BMR VITAL",
        "metabolicBmrVitalDesc" to "Consum minim în repaus",
        "metabolicActivityTef" to "ACTIVITATE & TEF",
        "metabolicActivityTefDesc" to "Antrenamente + digestie",
        "metabolicGoalTarget" to "Obiectiv & Țintă",
        "metabolicSelected" to "SELECTAT:",
        "metabolicGoalRecomp" to "Recompunere",
        "metabolicGoalRecompDesc" to "-350 kcal · pierdere lentă / tonus",
        "metabolicGoalLoss" to "Fat-loss moderat",
        "metabolicGoalLossDesc" to "-500 kcal · echilibru catabolism minim",
        "metabolicGoalMaint" to "Menținere",
        "metabolicGoalMaintDesc" to "±0 kcal · echilibru izocaloric",
        "metabolicGoalMass" to "Lean bulk",
        "metabolicGoalMassDesc" to "+250 kcal · surplus masă curată",
        "metabolicGoalStrength" to "Forță",
        "metabolicGoalStrengthDesc" to "+150 kcal · performanță neurală",
        "metabolicDailyTarget" to "ȚINTA ZILNICĂ KINETIC",
        "metabolicMacros" to "Distribuție Macronutrienți",
        "metabolicMacrosDesc" to "Protecție musculară & energie",
        "metabolicProtein" to "PROTEINE",
        "metabolicCarbs" to "CARBOHIDRAȚI",
        "metabolicFat" to "LIPIDE",
        "metabolicOfKcal" to "%.0f%% din kcal",
        "metabolicAiTitle" to "Kinetic AI Engine Recomandare",
        "metabolicAiLoss" to "Cu sesiile tale săptămânale, un deficit de 500 kcal păstrează forța și accelerează oxidarea acizilor grași fără supresie tiroidiană.",
        "metabolicAiRecomp" to "Deficitul ușor de 350 kcal susține recompoziția: proteinele la 2.0 g/kg protejează masa musculară în timp ce grăsimea scade.",
        "metabolicAiMaint" to "Menținerea izocalorică consolidează adaptările nervoase. Ținte pentru forță maximă și recuperare optimă.",
        "metabolicAiMass" to "Surplusul curat de 250 kcal limitează acumularea de grăsime. Carbohidrații din jurul antrenamentului alimentează creșterea.",
        "metabolicAiStrength" to "Ușor surplus pentru performanță: carbohidrați înainte de sesii intense și proteine distribuite uniform pentru sinteza proteică.",
        "metabolicApplied" to "Aplicat ✓ ținte în Jurnalul Alimentar",
        "metabolicApply" to "Aplică noile ținte în Jurnalul Alimentar",
        "metabolicRecalc" to "Recalculează cu senzorii (Health Connect)",
        "historyAll" to "Toate", "historyLast7" to "7 zile", "historyLast30" to "30 zile", "historyLast90" to "90 zile",
        "recipeTitle" to "Rețete", "recipeSearchHint" to "Caută după nume sau ingredient…",
        "recipeFilterAll" to "Toate", "recipeFilterProtein" to "High protein", "recipeFilterQuick" to "< 30 min", "recipeFilterEasy" to "Ușor",
        "recipeMyIngredientsHint" to "Ingredientele mele (separate prin virgulă)…", "recipeMatch" to "potriviri", "recipeNoResults" to "Nicio rețetă găsită.",
        "recipeNew" to "Rețetă nouă", "recipeIngredients" to "Ingrediente", "recipeSteps" to "Preparare", "recipeWatchVideo" to "Vezi video",
        "recipeServings" to "porții", "recipePerServing" to "Valori pentru numărul de porții selectat.", "recipeMealHint" to "Masa din jurnal",
        "recipeAddToJournal" to "Adaugă în jurnal", "recipeLogged" to "Adăugat în jurnal ✓", "recipeDeleteTitle" to "Ștergi rețeta?",
        "recipeNameHint" to "Nume rețetă", "recipePrepHint" to "Timp (min)", "recipeDifficulty" to "Dificultate",
        "recipeDiffEasy" to "Ușor", "recipeDiffMedium" to "Mediu", "recipeDiffHard" to "Greu",
        "recipeVideoHint" to "Link video (opțional)", "recipeSelectImage" to "Alege imagine",
        "recipeIngredientName" to "Ingredient", "recipeAddIngredient" to "Adaugă ingredient", "recipeSave" to "Salvează", "recipeStepsHint" to "Pași de preparare (câte unul pe linie)", "recipeTemplateSaved" to "Șablon salvat ✓", "recipeKcal" to "kcal",
        "rankUpTitle" to "Rang nou!", "rankUpSubtitle" to "Ai atins rangul: %s", "rankUpBody" to "Continuă antrenamentele pentru a avansa mai departe.", "rankUpButton" to "Continuă", "xpEarned" to "+%d XP câștigat!"
    ))

    private fun createEn() = Strings(enRaw())

    private fun enRaw(): Map<String, String> = mapOf(
         "lastTime" to "last time", "setDone" to "Set done",
         "stop" to "Stop", "openApp" to "Open App", "goal" to "Goal", "stepGoalChannel" to "Step Goal", "stepGoalTitle" to "🏆 Step Goal Reached!", "stepGoalText" to "Congratulations! You reached %d steps!", "stepGoalBig" to "Congratulations! You reached your step goal of %d steps!", "stepGoalKeepGoing" to "Keep up the great work!", "gpsChannelName" to "GPS Tracking", "restTimerChannelName" to "Rest timer", "restTimerDoneTitle" to "Rest over", "restTimerDoneText" to "Time for your next set.", "waterChannelName" to "Water Reminders", "biometricChannelName" to "Biometric Reminders", "friendChannelName" to "Friend Requests", "kineticChannelName" to "Kinetic Notifications", "friendAcceptedTitle" to "Friend Request Accepted", "friendAcceptedText" to "__NAME__ accepted your friend request!", "challengeWonTitle" to "Challenge Won! 🏆", "challengeWonText" to "You won this week's __EXERCISE__ challenge!", "oneRmCalculator" to "1RM Calculator", "plusGoal" to "+ Goal", "tierFree" to "FREE", "tierPro" to "PRO", "tierProPlus" to "PRO+", "tierLifetime" to "LIFETIME",
         "dashboard" to "Dashboard",  "acasa" to "Home", "navFeed" to "Feed", "navStats" to "Stats", "navTrain" to "Train", "navHydro" to "Hydro", "navAthlete" to "Athlete", "tabJournal" to "Journal", "tabRecipes" to "Recipes", "tabMetabolic" to "Metabolic", "workouts" to "Workouts", "stats" to "Stats", "waterIntake" to "Water Intake", "waterGoal" to "Water Goal", "addWater" to "Add Water",  "height" to "Height", "personalInfo" to "Personal Info",  "ml" to "ml", "templates" to "Templates", "recovery" to "Recovery",
              "everyDay" to "Every day", "reminder" to "Reminder",
            "weeklyHistory" to "Weekly History", "tips" to "Tips", "customMl" to "Custom ml", "average" to "Average", "longestSession" to "Longest session", "activeDays" to "Active days", "challengeTitle" to "Challenge of the Week", "challengeLogReps" to "Log reps", "challengeParticipate" to "Join", "challengeEnrolled" to "In the challenge", "challengePaceAhead" to "Ahead of pace", "challengePaceOn" to "On pace", "challengePaceBehind" to "Behind pace", "challengeToGo" to "to go", "challengeBonus" to "bonus", "challengeLive" to "LIVE", "challengeNoStreak" to "no streak yet", "challengeEnds" to "Ends", "aiCountReps" to "Count reps", "aiStarting" to "Starting camera and AI model...", "aiDown" to "Go down", "aiUp" to "Push up", "aiFrame" to "Get in frame", "aiReady" to "Ready to count", "aiSave" to "Save", "aiNoCamera" to "No camera available", "aiNoPermission" to "Camera permission denied", "aiHintFooter" to "Reps are counted automatically from your movement — save at the end to add them.", "challengeTeam" to "WEEKLY TEAM CHALLENGE", "challengeLeaderboard" to "Leaderboard", "challengeDaysLeft" to "days left", "challengeComplete" to "Complete!", "challengeExPushup" to "Push-Ups", "challengeExSquat" to "Squats", "challengeExPullup" to "Pull-Ups", "target" to "Target",
            "waterTip1" to "Drink 250ml every 30 min during workout.", "waterTip2" to "Morning: 500ml at wake up for active metabolism.", 
          "friends" to "Friends", "leaderboard" to "Leaderboard", "all" to "All",
         "language" to "Language", "units" to "Units", "logout" to "Logout",
        "login" to "Login", "signUp" to "Sign Up", "email" to "Email", "password" to "Password",
        "forgotPassword" to "Forgot password?", "rememberMe" to "Remember me", 
        "loginAsGuest" to "Login as guest", 
         "goalStrength" to "Strength", "goalMass" to "Muscle Mass",
        "goalWeightLoss" to "Weight Loss", "goalMaintenance" to "Maintenance",
        "selectGoal" to "Select your goal",
        "stepOf" to "Step %d of 7", "whatsYourAge" to "How old are you?",
        "whatsYourGender" to "What's your gender?", "male" to "Male", "female" to "Female",
        "whatsYourActivityLevel" to "What's your activity level?", "sedentary" to "Sedentary",
        "sedentaryDesc" to "Desk job, little movement", "active" to "Active",
        "activeDesc" to "Training + daily activity", "very_active" to "Very Active",
        "veryActive" to "Very Active", "veryActiveDesc" to "Intense training + physical work",
        "remaining" to "remaining", 
        "whatsYourExperience" to "What's your experience level?",
        "beginnerLabel" to "Beginner", "beginnerDesc" to "0-1 years of training",
        "intermediateLabel" to "Intermediate", "intermediateDesc" to "1-3 years of consistent training",
        "advancedLabel" to "Advanced", "advancedDesc" to "3+ years of serious training",
        "whatEquipment" to "What equipment do you have?",
        "homeNoEquip" to "Home - No Equipment", "homeNoEquipDesc" to "Bodyweight exercises only",
        "homeDumbbells" to "Home - Dumbbells/Bands", "homeDumbbellsDesc" to "Basic home equipment",
        "fullGym" to "Full Gym", "fullGymDesc" to "Complete gym access", "customEquip" to "Custom", "customEquipDesc" to "Pick exactly what you have", "customPickHint" to "Pick at least one equipment", "bloc" to "Block", "warmupDynamic" to "Dynamic Warm-up", "targetLoad" to "Target load", "durationLabel" to "Duration", "restLabel" to "Rest", "protocol" to "Protocol", "todaysTargets" to "Today's targets", "intensityLabel" to "Intensity", "muscleLoadDist" to "Muscle load distribution", "optimized" to "Optimized", "startSession" to "Start session", "readyState" to "Ready", "tiredState" to "Tired", "formGuideTitle" to "Form guide", "executedLabel" to "Completed", "postTitle" to "Post-workout protocol", "postBody" to "Recommended immediate recovery", "waterAmount" to "+650ml water", "proteinAmount" to "25g whey isolate", "spotifyTitle" to "Workout Mix", "spotifySub" to "Spotify synced • 140 BPM",
        "profileGoalLabel" to "Goal", "profileExperienceLabel" to "Experience", "profileEquipmentLabel" to "Equipment",
        "trainingFrequency" to "Training frequency", "sessionsPerWeek" to "Sessions per week",
        "selectTrainingDays" to "Select your training days",
        "monday" to "Monday", "tuesday" to "Tuesday", "wednesday" to "Wednesday", "thursday" to "Thursday",
        "friday" to "Friday", "saturday" to "Saturday", "sunday" to "Sunday",
        "physicalLimitations" to "Any physical limitations or injuries?",
        "physicalLimitationsPlaceholder" to "e.g. knee pain, back issues (or leave empty)",
        "whichMuscleGroups" to "Which muscle groups?", "selectAtLeastOne" to "Step 7 of 7 - select at least one",
        "next" to "Next", "skip" to "Skip", "finish" to "Finish",
        "back" to "Back", "backMuscle" to "Back", "profileSetup" to "Profile Setup", "enterName" to "Enter your name",
        "pickPhoto" to "Pick a photo", "saveProfile" to "Save Profile", "saveExercise" to "Save Exercise", "chest" to "Chest",
        "shoulders" to "Shoulders", "arms" to "Arms", "biceps" to "Biceps", "triceps" to "Triceps",
        "legs" to "Legs", "thighs" to "Thighs", "glutes" to "Glutes", "calves" to "Calves", "core" to "Core", "cardio" to "Cardio", "fullBody" to "Full Body",
        "pleaseSelectOption" to "Please select an option", "sets" to "Sets", "reps" to "Reps", "weight" to "Weight", 
         "startWorkout" to "Start Workout", "nextExercise" to "Next Exercise", "notes" to "Notes",
        "cancel" to "Cancel", "confirm" to "Confirm", "delete" to "Delete", "edit" to "Edit",
        "search" to "Search", "noDataYet" to "No data yet", 
        "sendRequest" to "Send Request", "accept" to "Accept", "reject" to "Reject",
        "removeFriend" to "Remove Friend", "noFriends" to "No friends yet", "searchUsers" to "Search Users",
         "searchByNameOrId" to "Search by name or ID",
        "incomingRequests" to "Incoming Requests", 
        "yourFriends" to "Your Friends", 
        "friendRequestSent" to "Request Sent",  "feedEmpty" to "Feed is empty",
           "workoutCompleted" to "Workout Complete!",
         "setSaved" to "Set saved!",
        "streakLabel" to "Current Streak", "bestStreak" to "Best Streak", "badges" to "Badges",
          "kg" to "kg", "lbs" to "lbs",
          "xp" to "XP",
          "max" to "Max", "ok" to "OK", "lv" to "LV",
         "exportCsv" to "Export CSV", "importCsv" to "Import CSV",
        "subscription" to "Subscription", "premium" to "Premium", 
         "subscribe" to "Subscribe", 
          "error" to "Error", "retry" to "Retry",
         "recoveryInfo" to "Recovery Info",
        "recommendedRecovery" to "Recommended Recovery",
        "progressChart" to "Progress Chart", 
        "weightProgression" to "Weight Progression", 
         "calendarView" to "See Calendar", 
         "allGroups" to "All", 
        "friendRequestNotificationTitle" to "Friend Request",
        "friendRequestNotificationText" to "sent you a friend request!",
        "selectLanguage" to "Select Language",  
        "workoutsLabel" to "Workouts", 
        "currentStreakLabel" to "Current Streak", "bestStreakLabel" to "Best Streak",
         "days" to "days",           "add" to "Add", "demoExercise" to "DEMO EXERCISE",  "prAndVolume" to "PRs and volume", "start" to "Start",  "noSavedSetsYet" to "No saved sets yet.", "editSet" to "Edit set",  "exercises" to "exercises", "recovered" to "Recovered", "almostRecovered" to "Almost recovered", "moderate" to "Moderate", "tired" to "Tired", "exhausted" to "Exhausted", "fatigue" to "fatigue", "chooseMuscleGroup" to "Choose muscle group",  "noExercisesFound" to "No exercises found", "tryDifferentFilter" to "Try a different filter or search by name", "voiceSearch" to "Voice search",  "voiceSearchError" to "Could not recognize voice", "estimatedOneRm" to "Est. 1RM", "nextSetSuggestion" to "Next set", "setTypeWarmup" to "Warm-up", "setTypeWorking" to "Working", "setTypeDrop" to "Drop", "setTypeAmrap" to "AMRAP", "setTypePaused" to "Paused", "setTypeTempo" to "Tempo", "rpeLabel" to "RPE",
            "messages" to "Messages", "noMessagesYet" to "No messages yet", "noUnreadMessages" to "No unread messages", "noReadMessages" to "No read messages", "msgJustNow" to "Just now", "msgMinutesAgo" to "%d min ago", "msgHoursAgo" to "%d h ago", "msgDaysAgo" to "%d days ago", "msgYesterday" to "Yesterday", "msgEarlier" to "Earlier", "msgUnreadCount" to "%d unread", "msgFilterAll" to "All", "msgFilterUnread" to "Unread", "msgFilterRead" to "Read", "msgEmptySubtitle" to "Your inbox is empty", "msgClearAllConfirm" to "Delete all messages?", "msgViewStats" to "View stats", "msgStartWorkout" to "Start workout", "msgMarkRead" to "Mark read", "messageDeleted" to "Notification deleted", "markAllRead" to "Mark all read", "clearAll" to "Clear all", "notificationDeleted" to "Notification deleted",           
        "monthlyProgress" to "Monthly progress", "completeWorkoutsToSee" to "Complete workouts to see progress", "jan" to "Jan", "feb" to "Feb", "mar" to "Mar", "apr" to "Apr", "may" to "May", "jun" to "Jun", "jul" to "Jul", "aug" to "Aug", "sep" to "Sep", "oct" to "Oct", "nov" to "Nov", "dec" to "Dec", "monthlyDetails" to "Monthly details", "month" to "Month", "mon" to "Mon", "tue" to "Tue", "wed" to "Wed", "thu" to "Thu", "fri" to "Fri", "sat" to "Sat", "sun" to "Sun", "noWorkouts" to "No workouts on this day", 
         "subscribeNow" to "Subscribe Now", "premiumFeature" to "Premium Feature", "subscribersOnly" to "\$feature is available for subscribers only", "choosePlan" to "Choose a plan", "youAreSubscribed" to "You are subscribed!", "muscleRecovery" to "Muscle Recovery",  "waterReminderTitle" to "Time to drink water!", "dailyAgendaTitle" to "Today's agenda", "dailyAgendaChannelName" to "Daily agenda", "waterReminderText" to "Stay hydrated! It's time to drink a glass of water.",   "selectTime" to "Select time", "forearms" to "Forearms", "neckAndTraps" to "Neck & Traps", "welcome" to "Welcome", "athlete" to "Athlete",
         
        
        
        
        
        
        
        
        
        "unlockPremiumTitle" to "Unlock Kinetic Premium", "unlockPremiumSubtitle" to "Get access to all advanced features", "freePlan" to "Free",   "permanentPlan" to "Lifetime Plan", "lifetimeAccess" to "Lifetime access", "restorePurchase" to "Restore purchase", "watchAdToUnlock" to "Watch an ad (unlock 30 min)", "unlockedForMinutes" to "Unlocked: %s left",  "currentPlan" to "Current plan", "bestValue" to "Best value", "mostPopular" to "Most popular", "perMonth" to "/month", "perYear" to "/year", "oneTimePayment" to "one-time payment", "upgradeToUnlock" to "Upgrade to unlock", "buyNow" to "Buy", "free" to "Free", "purchaseSuccess" to "Purchase successful! Welcome to Premium.", "purchaseFailed" to "Purchase failed", "purchaseCancelled" to "Purchase cancelled", "restoreSuccess" to "Purchases restored", "noPurchasesToRestore" to "No purchases to restore", "adUnlockSuccess" to "Feature unlocked for 30 minutes!", "adNotReady" to "Ad not ready. Please try again.", "dailyAdLimitReached" to "You've reached the daily unlock limit", "cancelAnytime" to "Cancel anytime in Google Play", "workoutAnalytics" to "Workout Analytics",
        "biometricTracking" to "Biometric Tracking",  "addMeasurement" to "Add measurement", "bodyFat" to "Body fat", "waistCirc" to "Waist", "hipsCirc" to "Hips", "thighsCirc" to "Thighs", "chestCirc" to "Chest", "armsCirc" to "Arms",  "noMeasurements" to "No measurements yet",    "weeksAgo" to "weeks ago", "cm" to "cm", "percent" to "%", "deleteMeasurement" to "Delete measurement", "biometricHistory" to "Measurement history", "weightChart" to "Weight chart", "bodyFatChart" to "Body fat chart", "circumferenceChart" to "Circumference chart",   "biometricReminderTitle" to "Time for measurements!", "biometricReminderText" to "Don't forget to log your weekly body measurements.",  "streakChannelName" to "Streak Reminders", "streakReminderTitle" to "Don't break your streak!", "streakReminderText" to "Train today to keep your streak going!",  "welcomeSoundLabel" to "Welcome Sound",
        "foodJournal" to "Food Journal",    "scan" to "Scan", "scanBarcode" to "Scan barcode", "scanFoodAi" to "Scan food with AI", "scanning" to "Scanning...", "scanBarcodeHelp" to "Make sure Google Play Services is installed and updated", "noFoodEntries" to "No food entries yet", "todaysMacros" to "Today's Macros", "stepsLabel" to "Steps", "activeTimeLabel" to "Active time", "caloriesLabel" to "Calories", "proteinLabel" to "Protein", "carbsLabel" to "Carbs", "fatLabel" to "Fat", "breakfast" to "Breakfast", "lunch" to "Lunch", "dinner" to "Dinner", "snack" to "Snack", "drinks" to "Drinks", "mealPostWorkout" to "Post-workout", "selectMealType" to "Select meal type",  "foodName" to "Food name", "brandLabel" to "Brand",     "fiber" to "Fiber", "searchFood" to "Search a food", "foodSearchHint" to "Ex: egg, chicken, rice", "quantity" to "Quantity", "gramsShort" to "g", "piecesShort" to "pcs", "addToJournal" to "Add to journal", "manualEntryMode" to "Manual entry", "noFoodFound" to "Food not found in the list", "enterManually" to "Enter the food manually", "per100g" to "per 100g", "perPiece" to "per piece",
        "aiTrainer" to "AI Trainer", "aiTrainerWelcome" to "Hi! I'm your AI trainer", "aiTrainerHint" to "Ask me anything about workouts, nutrition or progress", "aiTrainerHistory" to "Chat history", "noHistoryYet" to "No history yet", "current" to "Current", "askAiTrainer" to "Ask the trainer...", "aiSuggestion1" to "What workout do you recommend today?", "aiSuggestion2" to "How can I increase volume?", "aiSuggestion3" to "Do I need a rest day?", "aiSuggestion4" to "How do I break through a plateau?",
         "aiChipWater" to "How much water do I have left?", "aiChipCalories" to "How many calories do I have left?", "aiChipSteps" to "How many steps today?", "aiChipRecovery" to "How is my recovery?", "aiChipTomorrow" to "What's tomorrow's workout?",
         "aiAnsWater" to "You've drunk %s of %s ml. %s ml left — about %s glasses of 250 ml.", "aiAnsWaterDone" to "Water goal reached: %s of %s ml. Bravo!", "aiAnsCalories" to "You've eaten %s of %s kcal. %s kcal left.", "aiAnsCaloriesDone" to "Today's %s kcal goal is reached.", "aiAnsProtein" to "Protein: %s g of %s g. %s g left.", "aiAnsProteinDone" to "Protein goal reached: %s g.", "aiAnsSteps" to "Steps today: %s of %s. %s left.", "aiAnsStepsDone" to "Steps goal reached: %s. Bravo!", "aiAnsRecovery" to "Average recovery: %s%%.", "aiAnsRecoveryTired" to "Tired groups: %s.", "aiAnsRecoveryFresh" to "All muscle groups are fully recovered.", "aiAnsDeload" to "You're in a deload week.", "aiAnsTomorrowRest" to "Tomorrow is a rest day.", "aiAnsTomorrowTrain" to "Tomorrow: %s.", "aiAnsNoData" to "I have no recorded data for that.",
        "aiBubbleHint" to "I'm your AI Trainer — here to help!",
         "deleteAccount" to "Delete Account", "exportData" to "Export my data", "syncSaved" to "Saved to server", "syncSyncing" to "Syncing…", "syncOffline" to "Offline · will save", "syncError" to "Sync error", "suggestedWeight" to "Suggested", "whyThis" to "Why?", "applySuggestion" to "Apply", "whyTopRangeEasy" to "You hit %d reps at RPE %d with reps in reserve. We add %.1f kg.", "whyHighRpe" to "RPE %d is close to failure. Keep the weight until it feels easier.", "whyAddReps" to "You're in range. Add reps at the same weight.", "whyTooHeavy" to "Under %d reps at RPE %d. We drop %.1f kg.", "whyStalled" to "No progress for %d sessions. Local deload −10%%.", "whyBuildReps" to "Close to the lower bound. Build the reps first.", "whyTopRangeNoRpe" to "You hit %d reps. We add %.1f kg.", "portionLabel" to "Portion", "favoriteMeals" to "Favorites", "saveAsFavorite" to "Save as favorite meal",
        "exerciseHistory" to "Exercise History",  
        "favorite" to "Favorite",  "savedExercises" to "Saved Exercises", "noFavorites" to "No saved exercises yet", "tapStarToSave" to "Tap the star on any exercise to save it here", "removeFavorite" to "Remove from favorites", 
        "addSet" to "Add Set", "exerciseNotes" to "Exercise Notes", 
        "saveNotes" to "Save Notes", 
        "volume" to "Volume", "maxWeight" to "Max Weight", "maxReps" to "Max Reps", "maxSet" to "Max Set",
        "today" to "Today", "thisWeek" to "This Week", "thisMonth" to "This Month",
        "totalVolumeLabel" to "Total Volume",
        "guest" to "Guest", "loginWithGoogle" to "Sign in with Google", "loginWithFacebook" to "Sign in with Facebook",
        "close" to "Close",  "profile" to "Profile",
        "appTagline" to "Train. Progress. Repeat.", "or" to "or", "dark" to "Dark", "light" to "Light",
        "system" to "System",  
        "selectTheme" to "Select Theme", "settingsAndMore" to "Settings & More", "workoutPlans" to "Workout Plans",
        "muscleGroups" to "Muscle Groups",  "features" to "Features", "activity" to "Activity", "tools" to "Tools", 
        "englishUS" to "English", "romana" to "Romanian", "russkiy" to "Russian", "ukrainska" to "Ukrainian",
        "francais" to "French", "deutsch" to "German", "espanol" to "Spanish",
        "italiano" to "Italian", "turkce" to "Turkish", "portugues" to "Portuguese", "polski" to "Polish",
        "motto1" to "Every rep counts.", "motto2" to "Stronger than yesterday.",
        "motto3" to "Your body, your rules.", "motto4" to "Push your limits.",
        "motto5" to "Consistency beats talent.", "motto6" to "Discipline is freedom.",
        "motto7" to "No shortcuts.", "motto8" to "Earned, not given.",
        "motto9" to "Don't stop when you're tired. Stop when you're done.", "motto10" to "The pain you feel today becomes the strength you feel tomorrow.",
        "motto11" to "Great things never come from comfort zones.", "motto12" to "It never gets easier. You just get stronger.",
        "motto13" to "You don't have to be extreme, just consistent.", "motto14" to "Your only limit is you.",
        "motto15" to "Every expert was once a beginner.", "motto16" to "The body achieves what the mind believes.",
        "motto17" to "Rest is part of the process, not the enemy.", "motto18" to "Small steps every day lead to big results.",
        "motto19" to "Train like you're hungry. Stay humble.", "motto20" to "Success is the sum of small efforts repeated daily.",
        "goodMorning" to "Good morning", "goodAfternoon" to "Good afternoon", "goodEvening" to "Good evening", "readyForTraining" to "Ready for training?",
        "daysConsecutive" to "days consecutive", "todaysWorkout" to "Today's Workout", "seeTodaysExercises" to "See today's exercises",
        "todayYouRest" to "Today you rest", "restDayMessage" to "Rest is essential for muscle recovery. Take this time to recharge and prepare for your next workout.",
        "restDayTip" to "Light stretching or a walk can help maintain blood flow.",
        "dayLabel" to "Day", "ofCycle" to "of cycle",
        "howDoYouFeel" to "How do you feel?", "prTargetLabel" to "PR TARGET", "moodTiredTitle" to "LIGHTER SESSION", "moodTiredBody" to "You're tired today — I removed one set from each exercise so you can stay consistent.", "moodEnergicTitle" to "HIGH-ENERGY DAY", "moodEnergicBody" to "One extra set on every exercise. The PR target is marked on one of today's exercises.",  "tiredLabel" to "Tired", "normalLabel" to "Normal", "energeticLabel" to "Energetic", "moodRestSubtitle" to "Rest day — today's workout stays the same", "moodRestTitle" to "Recovery", "moodRestBody" to "7-9 h of sleep and light mobility today. Your mood stays in the history and feeds the deload suggestion.", "moodDeloadTitle" to "Several low-energy days", "moodDeloadBody" to "Tiredness has repeated for several days. Consider a deload week — lower volume, same movements.", "moodSwipeHint" to "Swipe for more tips",
         "moodTiredSubtitle" to "Take it easy today", "moodNormalSubtitle" to "Keep your rhythm", "moodEnergeticSubtitle" to "Power day",
         "technicalTip" to "Technical tip",
        "weeklySummary" to "Weekly Summary", "lastWeekLabel" to "last week",
        "goalLabel" to "Goal tip", "volumeLabel" to "Volume", "topExerciseLabel" to "Top exercise",
        "nutritionLabel" to "Nutrition", "motivationLabel" to "Motivation",
        "gpsCardioMap" to "Cardio", "startTracking" to "Start Tracking",
        "chatTitle" to "Chat",
        "friendProfileTitle" to "Profile",
        "chatEmpty" to "No messages yet. Say hi! 👋",
        "typeMessage" to "Type a message...",
        "send" to "Send",
        "lastActivity" to "Last active",
        "totalVolume" to "Total volume",
        "inviteToChallenge" to "Challenge",
        "inviteChallengeMessage" to "🏆 I challenge you to {challenge}!",
        "removeFriendConfirmTitle" to "Remove friend?",
        "removeFriendConfirmText" to "This will remove {name} from your friends.",
        "youLabel" to "You",
        "noChallengeRanking" to "You are not both in a challenge this month.",
        "chatNotificationTitle" to "New message",
        "chatNotificationText" to "{name} sent you a message.",
        "readLabel" to "Read",
        "contactInfo" to "Information",
        "contactSendMessage" to "Send a message",
        "contactName" to "Name",
        "contactMessage" to "Message",
        "contactSend" to "Send",
        "contactMessageSent" to "Message sent",
        "contactThankYou" to "Thank you! We will contact you soon.",
        "contactNameRequired" to "Name is required.",
        "contactEmailInvalid" to "Invalid e-mail.",
        "contactMessageMin" to "Minimum 10 characters.",
        "contact" to "Contact",
        "servingLabel" to "SERVING",
        "drinkLabel" to "Drink",
        "rhythmLabel" to "Rhythm",
        "glassEveryHourTip" to "A glass every hour helps you stay on track.",
        "monthlyChallengesTitle" to "Monthly challenges", "monthlyChallengesSubtitle" to "5 new challenges every month",
        "challengeStrengthTitle" to "Strength (Push/Pull/Legs)", "challengeStrengthDesc" to "Choose a split (Push, Pull or Legs) and accumulate 1000 reps in 30 days.",
        "challengeHypertrophyTitle" to "30 Days Challenge - Hypertrophy & Volume", "challengeHypertrophyDesc" to "Complete hypertrophy workouts for 30 days in a row.",
        "challengeCardioEnduranceTitle" to "30 Days Challenge - Cardio & Endurance", "challengeCardioEnduranceDesc" to "Complete 30 days of cardio (min 20 min/day).",
        "challengeStepsTitle" to "10,000 steps daily", "challengeStepsDesc" to "Maintain an average of at least 10,000 steps every day for 30 days.",
        "challengeKmTitle" to "100 km in a month", "challengeKmDesc" to "Cover 100 kilometers by running or brisk walking in 30 days.",
        "joinChallenge" to "Join", "enrolledChallenge" to "Enrolled", "chooseSplit" to "Choose split",
        "startCamera" to "Start AI Camera", "addManual" to "Add manually", "syncSteps" to "Sync steps", "syncKm" to "Sync km",
        "challengeCalendar" to "Calendar", "verifiedAI" to "Verified AI", "viewAllChallenges" to "View all challenges", 
        "challengeLabel" to "CHALLENGE",
        "challenge30Days" to "30 DAYS",
        "challengeMembersIn" to "members already in",
        "challengeCommunity" to "Build with the community",
        "challengeJoin" to "JOIN",
        "challengeJoined" to "JOINED",
        "challengeProgram" to "Program",
        "challengeMembersWord" to "members",
        "challengeDayWord" to "Day",
        "challengeRepsWord" to "reps",
        "challengeDaysWord" to "days",
        "challengeStepsWord" to "steps",
        "challengeKmWord" to "km",
        "challengeSecWord" to "sec",
        "chStrengthTitle" to "Strength Triad",
        "chHypertrophyTitle" to "Hypertrophy & Volume",
        "chCardioTitle" to "Cardio & Endurance",
        "chSquatsTitle" to "Squats & Strength",
        "chCoreTitle" to "Core & Control",
        "chStrengthTagline" to "Show up. Level up.",
        "chHypertrophyTagline" to "Hypertrophy & Volume",
        "chCardioTagline" to "Cardio & Endurance",
        "chSquatsTagline" to "Squats & Strength",
        "chCoreTagline" to "Core & Control",
        "chStrengthDesc" to "Push your limits. Build consistency. One workout at a time.",
        "chHypertrophyDesc" to "Train with intent. Build muscle. Make every set count.",
        "chCardioDesc" to "Push your pace. Build endurance. Go further every day.",
        "chSquatsDesc" to "Build your base. Find your strength. Make every rep count.",
        "chCoreDesc" to "Own your movement. Build stability. Get stronger from the center.",
        "chStrengthF1" to "Daily workouts",
        "chStrengthF2" to "Bodyweight training",
        "chStrengthF3" to "All levels",
        "chHypertrophyF1" to "Progressive overload",
        "chHypertrophyF2" to "Training volume",
        "chHypertrophyF3" to "Smart recovery",
        "chCardioF1" to "Steady progress",
        "chCardioF2" to "Interval training",
        "chCardioF3" to "Active recovery",
        "chSquatsF1" to "Perfect your form",
        "chSquatsF2" to "Daily progress",
        "chSquatsF3" to "Stronger lower body",
        "chCoreF1" to "Core stability",
        "chCoreF2" to "Controlled movement",
        "chCoreF3" to "Total strength",
        "chStrengthFooter" to "30 days. One stronger you.",
        "chHypertrophyFooter" to "30 days. More volume. Stronger habits.",
        "chCardioFooter" to "30 days. More stamina. Stronger habits.",
        "chSquatsFooter" to "30 days. Deeper squats. Stronger habits.",
        "chCoreFooter" to "30 days. More control. Stronger habits.",
        "challengeLeaderboard" to "Leaderboard",
        "leaderboardRank" to "#",
        "leaderboardYou" to "You",
        "leaderboardMembers" to "participants",
        "leaderboardEmpty" to "No participants yet",
        "leaderboardFriends" to "Friends",
        "leaderboardAll" to "Everyone",
        "viewLeaderboard" to "View leaderboard",
        "challengeStreakWord" to "streak",
        "progTriadTitle" to "Strength Triad",
        "progTriadDesc" to "1,000 push-ups, 500 dips and 300 pull-ups in 30 days. Split the reps however you like.",
        "progPyramidTitle" to "14-day pyramid",
        "progPyramidDesc" to "Day 1: 10 reps. Add 5 each day until you reach 75 on day 14.",
        "progPlankTitle" to "5-minute plank",
        "progPlankDesc" to "Start with 45 seconds and add 10 seconds daily until you reach 5 minutes.",
        "progTest100Title" to "The 100 test",
        "progTest100Desc" to "100 reps a day for 21 days, in as many sets as you need.",
        "progGvtTitle" to "10x10 week",
        "progGvtDesc" to "7 days: 10 sets x 10 reps at 60% of your max, one muscle group per day.",
        "progDropSetTitle" to "Extreme drop set",
        "progDropSetDesc" to "Final exercise: 3 consecutive weight drops with no rest.",
        "progLinearTitle" to "Linear progression",
        "progLinearDesc" to "Add 2.5 kg each week to three chosen compound lifts.",
        "progStepsTitle" to "10,000 steps daily",
        "progStepsDesc" to "At least 10,000 steps every day, 30 days without missing one.",
        "prog100kmTitle" to "100 km in a month",
        "prog100kmDesc" to "Running or brisk walking: 100 km in 30 days (about 3.3 km a day).",
        "progTabataTitle" to "Daily Tabata",
        "progTabataDesc" to "14 days: 8 rounds of 20 seconds max effort and 10 seconds rest.",
        "progSquatPyramidTitle" to "14-day pyramid",
        "progSquatPyramidDesc" to "Squats: 10 reps on day 1, +5 each day until 75 on day 14.",
        "progSquatTestTitle" to "The 100 test",
        "progSquatTestDesc" to "100 squats a day for 21 days, in as many sets as you need.",
        "progFormTitle" to "Perfect form",
        "progFormDesc" to "Controlled tempo, full range and knees tracking over your toes.",
        "progCoreStabilityTitle" to "Core stability",
        "progCoreStabilityDesc" to "Dead bug, bird dog and hollow hold: 3 sets of each, daily.",
        "progCoreControlTitle" to "Control & breathing",
        "progCoreControlDesc" to "Slow movement, braced core and controlled breathing on every rep.",
        "pauseTracking" to "Pause", "resumeTracking" to "Resume",
        "distance" to "Distance", "pace" to "Pace", "speed" to "Speed", "duration" to "Duration",
        "avgSpeed" to "Avg speed", "avgPace" to "Avg pace", "metricsLabel" to "Metrics",
        "pulse" to "Pulse", "heartRateMin" to "Min", "heartRateMax" to "Max",
        "connectWatch" to "Connect watch",
        "connectWatchHint" to "Heart rate is measured only when a watch is connected through Health Connect.",
        "noHeartRateData" to "No heart rate data yet.",
        "savedRoutes" to "Saved Routes", "noSavedRoutes" to "No saved routes yet",
        "routeName" to "Route Name", "saveRoute" to "Save Route", "deleteRoute" to "Delete Route",
        "locationPermissionRequired" to "Location permission is required",
        "restDaysTitle" to "Rest Days & Deload", "restDaysSubtitle" to "Auto-schedule recovery, stretching, light yoga",
        "restHubSubtitle" to "Yoga, stretch, breathe and sleep — active recovery for today",
        "restBreathe" to "Breathe", "boxBreathing" to "Box breathing 4-4-4",
        "restInhale" to "Inhale", "restHold" to "Hold", "restExhale" to "Exhale",
        "restCycle" to "Cycle", "restCycles" to "cycles",
        "restYoga" to "Yoga", "restStretch" to "Stretch", "restSleep" to "Sleep",
        "restPlan" to "Plan", "restGuided" to "guided", "remainingLabel" to "left",
        "planSubtitle" to "Deload week · -50% volume · rest days",
        "sleepSubtitle" to "Last night from your watch",
        "sleepLastNight" to "Last night",
        "sleepStages" to "Stages",
        "sleepDeep" to "Deep", "sleepRem" to "REM", "sleepLight" to "Light", "sleepAwake" to "Awake",
        "sleepGoal" to "Sleep goal",
        "sleepLoading" to "Reading last night…",
        "sleepNoData" to "No sleep session found. Open your watch app and sync it with Health Connect.",
        "sleepUnavailable" to "Health Connect isn't available on this device.",
        "sleepUpdateRequired" to "Update Health Connect to read sleep data.",
        "sleepOpenStore" to "Open Play Store",
        "sleepInstallHealthConnect" to "Install Health Connect",
        "sleepPermissionHint" to "Allow sleep access to see how last night went and when you fell asleep.",
        "sleepConnect" to "Connect Health Connect",
        "sleepRefresh" to "Refresh",
        "sleepAdviceShort" to "Under 6 hours — treat today as a recovery day: light yoga and breathing.",
        "sleepAdviceOk" to "Decent night — keep today's intensity moderate.",
        "sleepAdviceGood" to "Solid night — you can train as planned.",
        "sessionComplete" to "Session complete",
        "breatheHint" to "Follow the circle: inhale as it grows, exhale as it shrinks",
        "nextRestDayShort" to "Next rest",
        "deloadWeek" to "Deload Week", "recoverySchedule" to "Recovery Schedule",
        "stretching" to "Stretching", "lightYoga" to "Light Yoga", "foamRolling" to "Foam Rolling",
         "nextRestDay" to "Next Rest Day",
        "muscleNeedsRest" to "Muscle needs rest", 
        "deloadInfo" to "Deload Info", "suggestedActivities" to "Suggested Activities",
        
        "activeRecovery" to "Active Recovery", "lightWalk" to "Light Walk",
        "save" to "Save",
        "allGood" to "All good", "alreadyHaveAccount" to "Already have an account?", "autoDeloadEnabled" to "Auto deload enabled",
        "avgRecovery" to "Average recovery", "caloriesBurned" to "Calories burned", "confirmPassword" to "Confirm password",
        "createAccountTitle" to "Create account", "deloadActive" to "Deload active", "deloadHistory" to "Deload history",
        "deloadInterval" to "Deload interval", "deloadNewValue" to "New value", "deloadNormalValue" to "Normal value",
        "deloadPreview" to "Deload preview", "deloadPreviewSubtitle" to "See reduced plan for next deload", "deloadActiveThisWeek" to "Deload active this week",         "recommendedForYou" to "Recommended for you", "tapToSchedule" to "Tap to schedule", "dontHaveAccount" to "Don't have an account?", "emailError" to "Invalid email",
        "endDeload" to "End deload", "foamRollingDescription" to "Release muscle tension with foam rolling",
        "heightCm" to "Height (cm)", "lissDescription" to "Light cardio for active recovery",
        "loginInstead" to "Log in instead", "musclesTiredCount" to "muscles tired",
        "nameError" to "Name is required", "nameField" to "Name", "optional" to "Optional",
        "passwordError" to "Password must be at least 8 characters", "passwordMismatch" to "Passwords don't match",
        "passwordStrengthMedium" to "Medium", "passwordStrengthStrong" to "Strong", "passwordStrengthWeak" to "Weak",
        "privacyPolicyLink" to "Privacy Policy", "recoveryTargeted" to "Targeted recovery",
        "startDeload" to "Start deload",          "stretchingDescription" to "Improve flexibility and mobility", "warmupStretch" to "Warm-up Stretch", "cooldownStretch" to "Cool-down Stretch",
        "termsAndConditions" to "Terms and Conditions", "termsPrefix" to "By continuing, you agree to our",
        "timeForDeload" to "Time for deload", "weeks" to "weeks",
        "deloadReasonAuto" to "Time for deload",
        "deloadReasonGeneral" to "General deload",
        "deloadDueBanner" to "Reduce your volume this week to recover fully",
        "dailyIntake" to "Daily Intake",
        "bio" to "Bio",
        "currentPassword" to "Current Password",
        "newPassword" to "New Password",
        "confirmNewPassword" to "Confirm New Password",
        "changeLabel" to "Change",
        "currentPasswordRequired" to "Current password is required",
        "passwordTooShort" to "New password must be at least 8 characters",
        "enterPasswordToConfirm" to "Enter your password to confirm",
        "passwordRequiredToDelete" to "Password is required to delete account",
        "lowLabel" to "Low",
        "highLabel" to "High",
        "newChat" to "New Chat",
        "serverSettings" to "Server Settings",
        "deloadWhyTitle" to "Why deload?",
        "deloadWhyBody" to "Training hard for %d weeks straight builds up fatigue. A deload week lowers the volume so your muscles recover fully and you come back stronger.",
        "deloadDuration" to "Duration",
        "deload1Week" to "1 week",
        "deload2Weeks" to "2 weeks",
        "deloadReduction" to "Reduction",
        "deloadCompound" to "CMP",
        "deloadNoHistory" to "No deloads yet. Once you complete a deload week, it will show up here with your recovery progress.",
        "editRestDay" to "Edit rest day",
        "deloadDayOf" to "Day %d of %d",
        "gpsSearching" to "Searching for GPS signal...",
        "gpsError" to "GPS error",
        "running" to "Running",
        "cycling" to "Cycling",
        "walking" to "Walking",
        "routePoints" to "Points",
        "paused" to "Paused", "estimatedOneRm" to "Est. 1RM", "nextSetSuggestion" to "Next set", "setTypeWarmup" to "Warm-up", "setTypeWorking" to "Working", "setTypeDrop" to "Drop", "setTypeAmrap" to "AMRAP", "setTypePaused" to "Paused", "setTypeTempo" to "Tempo", "rpeLabel" to "RPE",
         "messages" to "Messages", "noMessagesYet" to "No messages yet", "noUnreadMessages" to "No unread messages", "noReadMessages" to "No read messages", "messageDeleted" to "Notification deleted",           
        "steps" to "Steps",
        "timerFinished" to "Time's up!",
        "timeToStartNextSet" to "Ready for your next set!", "restTimerChannelName" to "Rest timer", "restTimerDoneTitle" to "Rest finished!", "restTimerDoneText" to "Ready for your next set!",
         
        
        
        
        
        
        
        
        
        "weeksSinceLastDeload" to "Weeks since last deload", "weightKg" to "Weight (kg)",
        "yogaDescription" to "Relax and improve mobility with light yoga",  
        "mostTrained" to "Most Trained", "allExercises" to "All Exercises",
        "vsPrevious" to "vs previous", 
        "sessions" to "sessions", 
        "gpsDisabledTitle" to "GPS disabled",
        "gpsDisabledMessage" to "Enable GPS in your phone settings to track your route in real time.",
        "openSettings" to "Open Settings",
         "weightKgLabel" to "Weight (kg)", "repsLabel" to "Reps",
        "estimated1rm" to "Estimated 1RM", "intensityZones" to "Intensity Zones",
        "zoneStrength" to "Strength (1-2 reps)", "zoneStrengthHypertrophy" to "Strength-Hypertrophy (3-5 reps)",
        "zoneHypertrophy" to "Hypertrophy (6-8 reps)", "zoneHypertrophyEndurance" to "Hypertrophy-Endurance (10-12 reps)",
        "zoneEndurance" to "Endurance (15+ reps)", 
        "totalVolumeLabel" to "Total Volume", "muscleGroups" to "Muscle Groups", "weeklyTab" to "Weekly",
         "pbsTab" to "PBs", "statsMax" to "Max", "statsVol" to "Vol", "statsNew" to "New", "minShort" to "min",
        "keepTraining" to "Keep training to beat your records!",
        "plateCalculatorTitle" to "Plate Calculator", "strengthTools" to "Strength Lab", "targetWeightLabel" to "Target Weight",
        "menu" to "Menu",
        "foodNamePlaceholder" to "Ex: Chicken Breast", "brandPlaceholder" to "Ex: Farm Foods", "backendServerAddress" to "Backend server address:", "aiApiKeyOptional" to "AI Trainer API Key (optional):", "leaveEmptyForDefaultServer" to "Leave empty for default server URL. API key only needed if server has auth enabled.", "kcal" to "KCAL", "deleteAccountWarning" to "This action is permanent and cannot be undone. All your data will be deleted.", "yes" to "YES", "no" to "NO", "setStepGoal" to "Set step goal", "enterDailyStepGoal" to "Enter your daily step goal",
        "history" to "History", "deleteChat" to "Delete chat", "bodyAnatomy" to "Body anatomy", "leaveEmptyIfAuthDisabled" to "Leave empty if auth is disabled", "floatingWindow" to "Floating Window", "float" to "Float", "clear" to "Clear", "decrease" to "Decrease", "increase" to "Increase", "exercise" to "Exercise", "top" to "TOP", "play" to "Play", "reset" to "Reset", "selected" to "Selected", "loadingPlaylists" to "Loading playlists...", "failedToLoadPlaylists" to "Failed to load playlists", "noPlaylistsFound" to "No playlists found", "createPlaylistFirst" to "Create a playlist on Spotify first", "authenticationFailed" to "Authentication failed", "unknownError" to "Unknown error", "selectPlaylist" to "Select Playlist", "choosePlaylist" to "Choose a playlist for your workout", "tracks" to "tracks", "connectToSpotify" to "Connect to Spotify", "spotifyAccessDescription" to "Access your playlists and set the perfect workout soundtrack", "loginWithSpotify" to "Login with Spotify", "spotifyRedirectInfo" to "You'll be redirected to Spotify to authorize", "navy" to "Navy", "bmi" to "BMI", "exportBackup" to "Export backup",
        "barWeightLabel" to "Bar Weight", "lbsKg" to "lbs/kg",
        "platesPerSide" to "Plates per side", "plateUnit" to "plate",
        "eachSide" to "each side", "total" to "Total",
        "weightTooLight" to "Weight too light for plates (only bar:",
        "plateCalcNote" to "Plate Calculator automatically calculates which plates to add to the barbell to reach your target weight.", "oneRmCalcNote" to "Estimate your one-rep max from any weight and rep count, and see your training zones for strength, hypertrophy and endurance.",
        "howToGet" to "How to get:",
        "gender" to "Gender", "age" to "Age", "method" to "Method", "waistCm" to "Waist (cm)", "neckCm" to "Neck (cm)", "hipsCm" to "Hips (cm)", "estimatedBodyFat" to "Estimated Body Fat", "navyMethodInfo" to "Navy Method: uses a tape measure for circumferences",  "bodyFatCalculator" to "Body Fat Calculator", "newPRs" to "New PRs", "exerciseBreakdown" to "Exercise Breakdown", "done" to "Done", "weightGoal" to "Weight Goal", "currentWeight" to "Current Weight", "target" to "Target", "deadline" to "Deadline", "goalDetails" to "Goal Details", "startWeight" to "Start Weight", "targetWeight" to "Target Weight",  "noActiveGoal" to "No active goal", "setGoalToTrack" to "Set a goal to track your progress",         "setGoal" to "Set Goal", "pastGoals" to "Past Goals", "calculate" to "Calculate",
        "weightEvolution" to "Weight Evolution", "measurements" to "measurements", "startedOn" to "Started on", "editGoal" to "Edit goal",
        "equipDumbbells" to "Dumbbells", "equipBarbell" to "Barbell", "equipMachine" to "Machine", "equipCable" to "Cable", "equipBodyweight" to "Bodyweight", "equipEZBar" to "EZ Bar", "equipSmithMachine" to "Smith Machine", "equipKettlebell" to "Kettlebell", "equipStabilityBall" to "Stability Ball", "equipSledMachine" to "Sled Machine", "equipBand" to "Band",
        "energizeLabel" to "Energize",
        "performLabel" to "Perform",
        "pushItLabel" to "Push It",
        "openSpotifyLabel" to "Open Spotify",
        "tapToPlayLabel" to "Tap to play on Spotify",
        "startingWorkoutLabel" to "Starting workout music...",
        "signUpSuccessMessage" to "Account created! Please log in.",
        "trainingSectionLabel" to "Training", "account" to "Account", "socialSectionLabel" to "Social", "dailySectionLabel" to "Daily", "frequencyLabel" to "Frequency", "xPerWeek" to "x / week", "editProfile" to "Edit Profile", "memberSince" to "Member since", "changePassword" to "Change Password",
        "updateTitle" to "New version available", "updateMessage" to "Kinetic %s has been released. You have v%s installed.\n\nTap to download the new APK.",         "updateDownload" to "Download", "updateLater" to "Later",
        "goalComplete" to "Goal reached!", "waterStreak" to "Hydration streak", "waterStreakShort" to "Streak", "waterAvgShort" to "7d average", "waterBestShort" to "Best",  "ofGoal" to "of goal", "editWaterGoal" to "Edit water goal", "newWaterGoal" to "New goal (ml)",
        "undo" to "Undo",
        "workoutReminderTitle" to "Today's Workout",
        "workoutReminderBody" to "Time to build strength. Focus on __GROUPS__ today. Give maximum effort on every set and beat your personal records.",
        "workoutReminderText" to "It's workout day! Get ready!", "syncCompleteTitle" to "Sync complete", "syncCompleteText" to "Your workout data has been synced to the cloud successfully.", "syncFailedTitle" to "Sync failed", "syncFailedText" to "Could not sync your data. Check your internet connection and try again.", "updateAvailableTitle" to "Update available", "updateAvailableText" to "Version __VERSION__ is ready to install. Open settings to download.", "streakTitle" to "__COUNT__ day streak!", "streakText" to "Amazing! You've trained __COUNT__ days in a row. Keep it up!", "newPrTitle" to "New personal record!", "newPrText" to "You lifted __WEIGHT__kg on __EXERCISE__. That's a new PR!", "restDayMsgTitle" to "Rest day", "restDayMsgText" to "Today is your rest day. Recovery is just as important as training.", "planSharedTitle" to "Plan Shared", "planSharedText" to "You shared \"__PLAN__\" with __NAME__.", "seedWelcomeTitle" to "Welcome to KINETIC!", "seedWelcomeText" to "Your fitness journey starts here. Track workouts, set goals, and crush your PRs.", "seedHydrationTitle" to "Stay hydrated", "seedHydrationText" to "Drinking water during workouts improves performance by up to 20%. Set a reminder!", "seedInboxTitle" to "New: Messages inbox", "seedInboxText" to "This is your messages inbox. You will receive workout reminders, sync notifications, and achievement alerts here.",
        "workoutChannelName" to "Workout Reminders",
        "weeklySummaryTitle" to "Weekly Summary",
        "weeklySummaryText" to "You trained __COUNT__ times this week! Keep going!",
        "weeklySummaryChannelName" to "Weekly Summary",
        "streakReminderTitle" to "Don't break your streak!",
        "streakReminderText" to "Train today to maintain your __STREAK__-day streak!",
        "streakChannelName" to "Streak Reminders",
        "goalProgressTitle" to "Step Goal Progress",
        "goalProgressText" to "You've reached __PERCENT__% of your step goal! (__CURRENT__/__GOAL__)",
        "goalProgressChannelName" to "Goal Progress",
        "achievementTitle" to "Achievement Unlocked!",
        "achievementText" to "Congratulations! You've unlocked a new badge!",
        "achievementChannelName" to "Achievements",
        "tutorialTitle" to "Welcome to Kinetic",
        "tutorialSkip" to "Skip",
        "tutorialNext" to "Next",
        "tutorialDone" to "Got it!",
        "tutorialPage1Title" to "Dashboard Rings",
        "tutorialPage1Desc" to "Track your daily progress with activity rings. Steps, calories, and workout completion at a glance.",
        "tutorialPage2Title" to "Start a Workout",
        "tutorialPage2Desc" to "Choose from 1,300+ exercises. Track sets, reps, and weights with smart rest timers.",
        "tutorialPage3Title" to "Muscle Groups",
        "tutorialPage3Desc" to "Visualize which muscles you've trained and which need recovery. Balanced progress guaranteed.",
        "tutorialPage4Title" to "Recovery Tracking",
        "tutorialPage4Desc" to "Monitor muscle recovery over 72 hours. Know when you're ready to train again.",
        "tutorialPage5Title" to "Stats & Progress",
        "tutorialPage5Desc" to "Watch your strength grow over time with detailed charts, personal records, and streaks.",
        "tutAnn1" to "Activity rings — steps, calories, workout", "tutAnn2" to "Fitness assistant tips",
        "tutAnn3" to "Exercise list with sets, reps, weight", "tutAnn4" to "Save sets with one tap",
        "tutAnn5" to "Volume and personal records", "tutAnn6" to "Weekly summary and streaks",
        "tutorialCtaTitle" to "Ready for your first workout?", "tutorialCtaDesc" to "Your workout is already prepared. Press Start and begin.",
        "help" to "Help",
        "journalOf" to "of", "journalMeals" to "meals", "journalReached" to "reached",
        "aiInsightProteinLow" to "You're %d g below your protein target. We recommend a lean source (chicken breast, cottage cheese) in the evening anabolic window.",
        "aiInsightOnTrack" to "Macros are on track for today. Spread remaining protein evenly across remaining meals for optimal synthesis.",
        "aiInsightOverCalories" to "You're slightly over your calorie target. A 30-minute walk or light cardio session rebalances the day.",
        "aiInsightTitle" to "Kinetic AI Insight",
        "metabolicCalculator" to "Metabolic Calculator",
        "waterDailyHeader" to "Daily Hydration",
        "waterNextGlass" to "Next glass",
        "waterNextGlassNone" to "On track — keep it up!",
        "waterQuickRefuel" to "Quick refuel",
        "waterGlass" to "Glass",
        "waterSportsBottle" to "Sports bottle",
        "waterBigShaker" to "Big shaker",
        "waterHourlyLog" to "Hourly log",
        "waterLogEntries" to "entries",
        "waterExportLog" to "Export log",
        "waterLast7Days" to "Last 7 days", "waterSeeAll" to "See all", "waterShowLess" to "Show less",
        "waterExportToast" to "Log exported to Downloads/Kinetic_Hydration_Log.csv",
        "waterExportError" to "Export failed",
        "waterCtxGeneral" to "General hydration",
        "waterCtxMorningActivation" to "Morning activation",
        "waterCtxPreWorkout" to "Pre-workout",
        "waterCtxPostWorkout" to "Post-workout",
        "waterCtxWorkout" to "Mid-workout",
        "waterCtxMeal" to "With meal",
        "waterCtxDeskBreak" to "Desk break",
        "waterCtxEvening" to "Evening hydration",
        "waterCtxEarlyAm" to "Night hydration",
        "waterStageOptimal" to "OPTIMAL HYDRATION STAGE",
        "waterStageLow" to "HYDRATION STAGE: LOW",
        "waterStageMid" to "MODERATE HYDRATION STAGE",
        "waterSmartReminders" to "Smart notifications every 90 min",
        "kineticSystem" to "Kinetic system",
        "metabolicAiEngine" to "CALIBRATED AI · DUAL-FORMULA ENGINE",
        "metabolicProfile" to "Biometric Profile",
        "metabolicDualKatch" to "Dual-formula active (Katch)",
        "metabolicMale" to "Male",
        "metabolicFemale" to "Female",
        "metabolicAge" to "AGE",
        "metabolicYears" to "yrs",
        "metabolicHeight" to "HEIGHT",
        "metabolicWeight" to "WEIGHT",
        "metabolicBodyFat" to "BODY FAT PERCENTAGE",
        "metabolicTapKatch" to "Tap to activate Katch-McArdle",
        "metabolicActivityLevel" to "Weekly Activity Level",
        "metabolicPal" to "PAL MULTIPLIER",
        "metabolicLightly" to "Lightly Active",
        "metabolicModerate" to "Moderate",
        "metabolicIntense" to "Intense",
        "metabolicBmrVsTotal" to "BASE VS TOTAL METABOLISM",
        "metabolicHybrid" to "HYBRID CALC",
        "metabolicTdeeBurn" to "TDEE BURN",
        "metabolicKcalPerDay" to "kcal / day",
        "metabolicBmrVital" to "VITAL BMR",
        "metabolicBmrVitalDesc" to "Minimum consumption at rest",
        "metabolicActivityTef" to "ACTIVITY & TEF",
        "metabolicActivityTefDesc" to "Workouts + digestion",
        "metabolicGoalTarget" to "Goal & Target",
        "metabolicSelected" to "SELECTED:",
        "metabolicGoalRecomp" to "Recomp",
        "metabolicGoalRecompDesc" to "-350 kcal · slow loss / tone",
        "metabolicGoalLoss" to "Moderate fat-loss",
        "metabolicGoalLossDesc" to "-500 kcal · minimal catabolism balance",
        "metabolicGoalMaint" to "Maintenance",
        "metabolicGoalMaintDesc" to "±0 kcal · isocaloric balance",
        "metabolicGoalMass" to "Lean bulk",
        "metabolicGoalMassDesc" to "+250 kcal · clean mass surplus",
        "metabolicGoalStrength" to "Strength",
        "metabolicGoalStrengthDesc" to "+150 kcal · neural performance",
        "metabolicDailyTarget" to "KINETIC DAILY TARGET",
        "metabolicMacros" to "Macronutrient Split",
        "metabolicMacrosDesc" to "Muscle protection & energy",
        "metabolicProtein" to "PROTEIN",
        "metabolicCarbs" to "CARBS",
        "metabolicFat" to "FAT",
        "metabolicOfKcal" to "%.0f%% of kcal",
        "metabolicAiTitle" to "Kinetic AI Engine Recommendation",
        "metabolicAiLoss" to "With your weekly sessions, a 500 kcal deficit preserves strength and speeds up fatty-acid oxidation without thyroid suppression.",
        "metabolicAiRecomp" to "A mild 350 kcal deficit supports recomposition: protein at 2.0 g/kg protects muscle mass while fat drops.",
        "metabolicAiMaint" to "Isocaloric maintenance consolidates neural adaptations. Targets for maximum strength and optimal recovery.",
        "metabolicAiMass" to "A clean 250 kcal surplus limits fat gain. Carbs around workouts fuel growth.",
        "metabolicAiStrength" to "A slight surplus for performance: carbs before intense sessions and evenly spread protein for protein synthesis.",
        "metabolicApplied" to "Applied ✓ targets in Food Journal",
        "metabolicApply" to "Apply new targets in Food Journal",
        "metabolicRecalc" to "Recalculate with sensors (Health Connect)",
        "historyAll" to "All", "historyLast7" to "7 days", "historyLast30" to "30 days", "historyLast90" to "90 days",
        "recipeTitle" to "Recipes", "recipeSearchHint" to "Search by name or ingredient…",
        "recipeFilterAll" to "All", "recipeFilterProtein" to "High protein", "recipeFilterQuick" to "< 30 min", "recipeFilterEasy" to "Easy",
        "recipeMyIngredientsHint" to "My ingredients (comma separated)…", "recipeMatch" to "matches", "recipeNoResults" to "No recipes found.",
        "recipeNew" to "New recipe", "recipeIngredients" to "Ingredients", "recipeSteps" to "Preparation", "recipeWatchVideo" to "Watch video",
        "recipeServings" to "servings", "recipePerServing" to "Values for the selected servings.", "recipeMealHint" to "Journal meal",
        "recipeAddToJournal" to "Add to journal", "recipeLogged" to "Added to journal ✓", "recipeDeleteTitle" to "Delete recipe?",
        "recipeNameHint" to "Recipe name", "recipePrepHint" to "Time (min)", "recipeDifficulty" to "Difficulty",
        "recipeDiffEasy" to "Easy", "recipeDiffMedium" to "Medium", "recipeDiffHard" to "Hard",
        "recipeVideoHint" to "Video link (optional)", "recipeSelectImage" to "Choose image",
        "recipeIngredientName" to "Ingredient", "recipeAddIngredient" to "Add ingredient", "recipeSave" to "Save", "recipeStepsHint" to "Preparation steps (one per line)", "recipeTemplateSaved" to "Template saved ✓", "recipeKcal" to "kcal",
        "rankUpTitle" to "Rank Up!", "rankUpSubtitle" to "You reached a new rank: %s", "rankUpBody" to "Keep training to advance further.", "rankUpButton" to "Continue", "xpEarned" to "+%d XP earned!"
    )

    private fun createRu() = Strings(enRaw() + mapOf(
         "historyAll" to "Все", "historyLast7" to "7 дней", "historyLast30" to "30 дней", "historyLast90" to "90 дней",
         "recipeTitle" to "Рецепты", "recipeSearchHint" to "Поиск по названию или ингредиенту…",
         "recipeFilterAll" to "Все", "recipeFilterProtein" to "Много белка", "recipeFilterQuick" to "< 30 мин", "recipeFilterEasy" to "Легко",
         "recipeMyIngredientsHint" to "Мои ингредиенты (через запятую)…", "recipeMatch" to "совпадений", "recipeNoResults" to "Рецепты не найдены.",
         "recipeNew" to "Новый рецепт", "recipeIngredients" to "Ингредиенты", "recipeSteps" to "Приготовление", "recipeWatchVideo" to "Смотреть видео",
         "recipeServings" to "порций", "recipePerServing" to "Значения для выбранных порций.", "recipeMealHint" to "Приём пищи",
         "recipeAddToJournal" to "Добавить в дневник", "recipeLogged" to "Добавлено в дневник ✓", "recipeDeleteTitle" to "Удалить рецепт?",
         "recipeNameHint" to "Название рецепта", "recipePrepHint" to "Время (мин)", "recipeDifficulty" to "Сложность",
         "recipeDiffEasy" to "Легко", "recipeDiffMedium" to "Средне", "recipeDiffHard" to "Сложно",
         "recipeVideoHint" to "Ссылка на видео (необязательно)", "recipeSelectImage" to "Выбрать фото",
         "recipeIngredientName" to "Ингредиент", "recipeAddIngredient" to "Добавить ингредиент",          "recipeSave" to "Сохранить", "recipeStepsHint" to "Шаги приготовления (по одному на строку)", "recipeTemplateSaved" to "Шаблон сохранён ✓", "recipeKcal" to "ккал",
         "metabolicAiEngine" to "КАЛИБРОВАННЫЙ ИИ · ДВОЙНАЯ ФОРМУЛА", "metabolicProfile" to "Биометрический профиль", "metabolicDualKatch" to "Активна двойная формула (Кэтч)", "metabolicMale" to "Мужчина", "metabolicFemale" to "Женщина", "metabolicAge" to "ВОЗРАСТ", "metabolicYears" to "лет", "metabolicHeight" to "РОСТ", "metabolicWeight" to "ВЕС", "metabolicBodyFat" to "ПРОЦЕНТ ЖИРА", "metabolicTapKatch" to "Нажмите, чтобы активировать Кэтч-МакАрдл", "metabolicActivityLevel" to "Уровень активности за неделю", "metabolicPal" to "МНОЖИТЕЛЬ PAL", "metabolicLightly" to "Лёгкая активность", "metabolicModerate" to "Умеренная", "metabolicIntense" to "Интенсивная", "metabolicBmrVsTotal" to "БАЗОВЫЙ И ОБЩИЙ МЕТАБОЛИЗМ", "metabolicHybrid" to "ГИБРИДНЫЙ РАСЧЁТ", "metabolicTdeeBurn" to "РАСХОД TDEE", "metabolicKcalPerDay" to "ккал / день", "metabolicBmrVital" to "ЖИЗНЕННЫЙ BMR", "metabolicBmrVitalDesc" to "Минимальный расход в покое", "metabolicActivityTef" to "АКТИВНОСТЬ И TEF", "metabolicActivityTefDesc" to "Тренировки + пищеварение", "metabolicGoalTarget" to "Цель и задача", "metabolicSelected" to "ВЫБРАНО:",
         "metabolicGoalRecomp" to "Рекомпозиция", "metabolicGoalRecompDesc" to "-350 ккал · медленное снижение / тонус", "metabolicGoalLoss" to "Умеренное жиросжигание", "metabolicGoalLossDesc" to "-500 ккал · баланс с минимальным катаболизмом", "metabolicGoalMaint" to "Поддержание", "metabolicGoalMaintDesc" to "±0 ккал · изокалорийный баланс", "metabolicGoalMass" to "Чистый набор", "metabolicGoalMassDesc" to "+250 ккал · чистый профицит", "metabolicGoalStrength" to "Сила", "metabolicGoalStrengthDesc" to "+150 ккал · нейронная производительность", "metabolicDailyTarget" to "ДНЕВНАЯ ЦЕЛЬ KINETIC", "metabolicMacros" to "Распределение макронутриентов", "metabolicMacrosDesc" to "Защита мышц и энергия", "metabolicProtein" to "БЕЛКИ", "metabolicCarbs" to "УГЛЕВОДЫ", "metabolicFat" to "ЖИРЫ", "metabolicOfKcal" to "%.0f%% от ккал", "metabolicAiTitle" to "Рекомендация Kinetic AI Engine",
         "metabolicAiLoss" to "При ваших еженедельных тренировках дефицит 500 ккал сохраняет силу и ускоряет окисление жирных кислот без подавления щитовидной железы.", "metabolicAiRecomp" to "Лёгкий дефицит 350 ккал поддерживает рекомпозицию: белок 2.0 г/кг защищает мышцы, пока жир уходит.", "metabolicAiMaint" to "Изокалорийное поддержание закрепляет нейронные адаптации. Цели для максимальной силы и оптимального восстановления.", "metabolicAiMass" to "Чистый профицит 250 ккал ограничивает набор жира. Углеводы вокруг тренировок питают рост.", "metabolicAiStrength" to "Небольшой профицит для производительности: углеводы перед интенсивными тренировками и равномерный белок для синтеза.",
         "metabolicApplied" to "Применено ✓ цели в Дневнике питания", "metabolicApply" to "Применить новые цели в Дневнике питания", "metabolicRecalc" to "Пересчитать с датчиков (Health Connect)",
         "stop" to "Стоп", "openApp" to "Открыть приложение", "goal" to "Цель", "stepGoalChannel" to "Цель по шагам", "stepGoalTitle" to "🏆 Цель по шагам достигнута!", "stepGoalText" to "Поздравляем! Вы прошли %d шагов!", "stepGoalBig" to "Поздравляем! Вы достигли своей цели в %d шагов!", "stepGoalKeepGoing" to "Продолжайте в том же духе!", "gpsChannelName" to "GPS-трекинг", "waterChannelName" to "Напоминания о воде", "biometricChannelName" to "Напоминания об измерениях", "friendChannelName" to "Запросы в друзья", "kineticChannelName" to "Уведомления Kinetic", "friendAcceptedTitle" to "Заявка в друзья принята", "friendAcceptedText" to "__NAME__ принял вашу заявку в друзья!", "challengeWonTitle" to "Вызов выигран! 🏆", "challengeWonText" to "Вы выиграли недельный челлендж по упражнению __EXERCISE__!", "oneRmCalculator" to "Калькулятор 1ПМ", "plusGoal" to "+ Цель", "tierFree" to "БЕСПЛАТНО", "tierPro" to "ПРО", "tierProPlus" to "ПРО+", "tierLifetime" to "НАВСЕГДА",
         "dashboard" to "Панель",  "acasa" to "Главная", "navFeed" to "Главная", "navStats" to "Статистика", "navTrain" to "Тренировка", "navHydro" to "Вода", "navAthlete" to "Профиль", "tabJournal" to "Дневник", "tabRecipes" to "Рецепты", "tabMetabolic" to "Метаболика", "workouts" to "Тренировки", "stats" to "Статистика", "waterIntake" to "Потребление воды", "waterGoal" to "Цель воды", "addWater" to "Добавить воду",  "height" to "Рост", "personalInfo" to "Личная информация",  "ml" to "мл", "templates" to "Шаблоны", "recovery" to "Восстановление",
              "everyDay" to "Каждый день", "reminder" to "Напоминание",
            "weeklyHistory" to "Недельная история", "tips" to "Советы", "customMl" to "мл вручную", "average" to "Среднее", "longestSession" to "Самая долгая тренировка", "activeDays" to "Активные дни", "challengeTitle" to "Челлендж недели", "challengeLogReps" to "Записать повторы", "challengeParticipate" to "Участвовать", "challengeEnrolled" to "Вы в челлендже", "challengePaceAhead" to "Впереди графика", "challengePaceOn" to "В графике", "challengePaceBehind" to "Отставание", "challengeToGo" to "осталось", "challengeBonus" to "бонус", "challengeLive" to "LIVE", "challengeNoStreak" to "стрика пока нет", "challengeEnds" to "До конца", "aiCountReps" to "Считать повторы", "aiStarting" to "Запуск камеры и ИИ-модели...", "aiDown" to "Опускайтесь", "aiUp" to "Вверх", "aiFrame" to "Встаньте в кадр", "aiReady" to "Готов к подсчёту", "aiSave" to "Сохранить", "aiNoCamera" to "Нет доступной камеры", "aiNoPermission" to "Нет доступа к камере", "aiHintFooter" to "Повторы считаются автоматически — сохраните в конце.", "challengeTeam" to "КОМАНДНЫЙ ЧЕЛЛЕНДЖ НЕДЕЛИ", "challengeLeaderboard" to "Таблица", "challengeDaysLeft" to "дней осталось", "challengeComplete" to "Готово!", "challengeExPushup" to "Отжимания", "challengeExSquat" to "Приседания", "challengeExPullup" to "Подтягивания", "target" to "Цель",
            "waterTip1" to "Пейте 250мл каждые 30 мин во время тренировки.", "waterTip2" to "Утром: 500мл при пробуждении для активного метаболизма.", 
          "friends" to "Друзья", "leaderboard" to "Таблица лидеров", "all" to "Все",
         "language" to "Язык", "units" to "Единицы", "logout" to "Выход",
        "login" to "Вход", "signUp" to "Регистрация", "email" to "Эл. почта", "password" to "Пароль",
        "forgotPassword" to "Забыли пароль?", 
        "loginAsGuest" to "Войти как гость", 
         "goalStrength" to "Сила", "goalMass" to "Мышечная масса",
        "goalWeightLoss" to "Похудение", "goalMaintenance" to "Поддержание",
        "selectGoal" to "Выберите цель",
        "stepOf" to "Шаг %d из 5", "whatsYourExperience" to "Какой у вас уровень подготовки?",
        "beginnerLabel" to "Начинающий", "beginnerDesc" to "0-1 год тренировок",
        "intermediateLabel" to "Средний", "intermediateDesc" to "1-3 года регулярных тренировок",
        "advancedLabel" to "Продвинутый", "advancedDesc" to "3+ года серьёзных тренировок",
        "whatEquipment" to "Какое у вас оборудование?",
        "homeNoEquip" to "Дома - Без оборудования", "homeNoEquipDesc" to "Только упражнения с весом тела",
        "homeDumbbells" to "Дома - Гантели/Ленты", "homeDumbbellsDesc" to "Базовое домашнее оборудование",
        "fullGym" to "Полный зал", "fullGymDesc" to "Полный доступ к залу", "customEquip" to "Своё", "customEquipDesc" to "Выбери, что у тебя есть", "customPickHint" to "Выбери хотя бы один вариант", "bloc" to "Блок", "warmupDynamic" to "Динамическая разминка", "targetLoad" to "Целевая нагрузка", "durationLabel" to "Длительность", "restLabel" to "Отдых", "protocol" to "Протокол", "todaysTargets" to "Цели на сегодня", "intensityLabel" to "Интенсивность", "muscleLoadDist" to "Распределение нагрузки", "optimized" to "Оптимально", "startSession" to "Начать тренировку", "readyState" to "Готов", "tiredState" to "Устал", "formGuideTitle" to "Гид по технике", "executedLabel" to "Выполнено", "postTitle" to "Протокол после тренировки", "postBody" to "Рекомендуемое восстановление", "waterAmount" to "+650мл воды", "proteinAmount" to "25г изолята", "spotifyTitle" to "Микс для тренировки", "spotifySub" to "Spotify синхронизирован • 140 BPM",
        "profileGoalLabel" to "Цель", "profileExperienceLabel" to "Опыт", "profileEquipmentLabel" to "Оборудование",
        "trainingFrequency" to "Частота тренировок", "sessionsPerWeek" to "Тренировок в неделю",
        "selectTrainingDays" to "Выберите дни тренировок",
        "monday" to "Понедельник", "tuesday" to "Вторник", "wednesday" to "Среда", "thursday" to "Четверг",
        "friday" to "Пятница", "saturday" to "Суббота", "sunday" to "Воскресенье",
        "physicalLimitations" to "Есть ли физические ограничения или травмы?",
        "physicalLimitationsPlaceholder" to "напр. боль в колене, проблемы со спиной (или оставьте пустым)",
        "whichMuscleGroups" to "Какие группы мышц?", "selectAtLeastOne" to "Шаг 7 из 7 - выберите хотя бы одну",
        "next" to "Далее", "skip" to "Пропустить", "finish" to "Готово",
        "back" to "Назад", "backMuscle" to "Спина", "profileSetup" to "Настройка профиля", "enterName" to "Введите имя",
        "pickPhoto" to "Выберите фото", "saveProfile" to "Сохранить профиль", "chest" to "Грудь",
        "shoulders" to "Плечи", "arms" to "Руки", "biceps" to "Бицепс", "triceps" to "Трицепс",
        "legs" to "Ноги", "thighs" to "Бёдра", "glutes" to "Ягодичные", "calves" to "Икры", "core" to "Кор", "cardio" to "Кардио", "fullBody" to "Всё тело",
        "pleaseSelectOption" to "Пожалуйста, выберите опцию", "sets" to "Подходы", "reps" to "Повторы", "weight" to "Вес", 
         "startWorkout" to "Начать тренировку", "nextExercise" to "Следующее упражнение",
        "notes" to "Заметки", "cancel" to "Отмена", "confirm" to "Подтвердить", "delete" to "Удалить",
        "edit" to "Редактировать", "search" to "Поиск", "noDataYet" to "Данных пока нет",
         "sendRequest" to "Отправить заявку",
        "accept" to "Принять", "reject" to "Отклонить", "removeFriend" to "Удалить друга",
        "noFriends" to "Пока нет друзей", "searchUsers" to "Поиск пользователей",
         "searchByNameOrId" to "Поиск по имени или ID",
        "incomingRequests" to "Входящие заявки", 
        "yourFriends" to "Ваши друзья", 
        "friendRequestSent" to "Заявка отправлена",  "feedEmpty" to "Лента пуста",
         "workoutCompleted" to "Тренировка завершена!",
         "setSaved" to "Серия сохранена!",
        "streakLabel" to "Текущая серия", "bestStreak" to "Лучшая серия", "badges" to "Значки",
          "kg" to "кг", "lbs" to "фунты",
          "xp" to "ОП",
          "max" to "Макс", "ok" to "ОК", "lv" to "УР",
         "exportCsv" to "Экспорт CSV",
        "importCsv" to "Импорт CSV", "subscription" to "Подписка", "premium" to "Премиум",
        "subscribe" to "Подписаться",  
         "error" to "Ошибка", "retry" to "Повторить", 
         "recoveryInfo" to "Информация о восстановлении",
        "recommendedRecovery" to "Рекомендуемое восстановление",
         "progressChart" to "График прогресса",
         "weightProgression" to "Прогрессия веса",
        "calendarView" to "Календарь",  
        "allGroups" to "Все", 
        "friendRequestNotificationTitle" to "Заявка в друзья",
        "friendRequestNotificationText" to "отправил(а) вам заявку в друзья!",
        "selectLanguage" to "Выберите язык",  
         "workoutsLabel" to "Тренировки", 
        "currentStreakLabel" to "Текущая серия", "bestStreakLabel" to "Лучшая серия",
         "days" to "дней",  
          "add" to "Добавить", "demoExercise" to "ДЕМО УПРАЖНЕНИЕ",  "prAndVolume" to "Личные рекорды и объём", "start" to "Старт",  "noSavedSetsYet" to "Нет сохранённых подходов.", "editSet" to "Редактировать подход",  "exercises" to "упражнений", "recovered" to "Восстановлен", "almostRecovered" to "Почти восстановлен", "moderate" to "Умеренно", "tired" to "Устал", "exhausted" to "Истощён", "fatigue" to "усталость", "chooseMuscleGroup" to "Выберите группу мышц",  "noExercisesFound" to "Упражнения не найдены", "tryDifferentFilter" to "Попробуйте другой фильтр или поиск по названию", "voiceSearch" to "Голосовой поиск",  "voiceSearchError" to "Не удалось распознать голос",
        "monthlyProgress" to "Прогресс за месяц", "completeWorkoutsToSee" to "Завершите тренировки чтобы увидеть прогресс", "jan" to "Янв", "feb" to "Фев", "mar" to "Мар", "apr" to "Апр", "may" to "Май", "jun" to "Июн", "jul" to "Июл", "aug" to "Авг", "sep" to "Сен", "oct" to "Окт", "nov" to "Ноя", "dec" to "Дек", "monthlyDetails" to "Детали месяца", "month" to "Месяц", "mon" to "Пн", "tue" to "Вт", "wed" to "Ср", "thu" to "Чт", "fri" to "Пт", "sat" to "Сб", "sun" to "Вс", "noWorkouts" to "Нет тренировок в этот день", 
         "subscribeNow" to "Подписаться", "premiumFeature" to "Премиум функция", "subscribersOnly" to "\$feature доступно только для подписчиков", "choosePlan" to "Выберите план", "youAreSubscribed" to "Вы подписаны!", "muscleRecovery" to "Восстановление мышц",  "waterReminderTitle" to "Время пить воду!", "dailyAgendaTitle" to "Повестка дня", "dailyAgendaChannelName" to "Ежедневная повестка", "waterReminderText" to "Пейте воду! Самое время выпить стакан воды.",   "selectTime" to "Выбрать время", "forearms" to "Предплечья", "neckAndTraps" to "Шея и Трапеции", "welcome" to "Добро пожаловать", "athlete" to "Спортсмен",
        "biometricTracking" to "Биометрический мониторинг",  "addMeasurement" to "Добавить измерение", "bodyFat" to "Жировая прослойка", "waistCirc" to "Талия", "hipsCirc" to "Бёдра", "thighsCirc" to "Бедра", "chestCirc" to "Грудь", "armsCirc" to "Руки",  "noMeasurements" to "Измерений пока нет",    "weeksAgo" to "недель назад", "cm" to "см", "percent" to "%", "deleteMeasurement" to "Удалить измерение", "biometricHistory" to "История измерений", "weightChart" to "График веса", "bodyFatChart" to "График жира", "circumferenceChart" to "График обхватов",   "biometricReminderTitle" to "Время для измерений!", "biometricReminderText" to "Не забудьте записать еженедельные измерения тела.",  "streakChannelName" to "Напоминания о серии", "streakReminderTitle" to "Не прерывайте серию!", "streakReminderText" to "Тренируйтесь сегодня, чтобы сохранить серию!",  "welcomeSoundLabel" to "Приветственный звук",
        "foodJournal" to "Дневник питания",    "scan" to "Сканировать", "scanBarcode" to "Сканировать штрих-код", "scanFoodAi" to "Сканировать еду с ИИ", "scanning" to "Сканирование...", "scanBarcodeHelp" to "Убедитесь, что Google Play Services установлен и обновлен", "noFoodEntries" to "Записей о еде пока нет", "todaysMacros" to "Макронутриенты сегодня", "stepsLabel" to "Шаги", "activeTimeLabel" to "Активное время", "caloriesLabel" to "Калории", "proteinLabel" to "Белки", "carbsLabel" to "Углеводы", "fatLabel" to "Жиры", "breakfast" to "Завтрак", "lunch" to "Обед", "dinner" to "Ужин", "snack" to "Перекус", "drinks" to "Напитки", "mealPostWorkout" to "После тренировки", "selectMealType" to "Выберите тип приема пищи",  "foodName" to "Название продукта", "brandLabel" to "Бренд",     "fiber" to "Клетчатка", "searchFood" to "Поиск продукта", "foodSearchHint" to "Напр.: яйцо, курица, рис", "quantity" to "Количество", "gramsShort" to "г", "piecesShort" to "шт", "addToJournal" to "Добавить в журнал", "manualEntryMode" to "Ввод вручную", "noFoodFound" to "Продукт не найден в списке", "enterManually" to "Ввести продукт вручную", "per100g" to "на 100г", "perPiece" to "за штуку",
        "aiTrainer" to "ИИ Тренер", "aiTrainerWelcome" to "Привет! Я ваш ИИ тренер", "aiTrainerHint" to "Спросите меня о тренировках, питании или прогрессе", "aiTrainerHistory" to "История чатов", "noHistoryYet" to "История пуста", "current" to "Текущий", "askAiTrainer" to "Спросите тренера...", "aiSuggestion1" to "Какую тренировку вы рекомендуете сегодня?", "aiSuggestion2" to "Как увеличить объём?", "aiSuggestion3" to "Нужен ли мне день отдыха?", "aiSuggestion4" to "Как выйти из плато?",
         "aiChipWater" to "Сколько воды мне осталось выпить?", "aiChipCalories" to "Сколько калорий мне осталось?", "aiChipSteps" to "Сколько шагов сегодня?", "aiChipRecovery" to "Как моё восстановление?", "aiChipTomorrow" to "Какая тренировка завтра?",
         "aiAnsWater" to "Вы выпили %s из %s мл. Осталось %s мл — примерно %s стаканов по 250 мл.", "aiAnsWaterDone" to "Цель по воде достигнута: %s из %s мл. Браво!", "aiAnsCalories" to "Вы употребили %s из %s ккал. Осталось %s ккал.", "aiAnsCaloriesDone" to "Дневная цель в %s ккал достигнута.", "aiAnsProtein" to "Белок: %s г из %s г. Осталось %s г.", "aiAnsProteinDone" to "Цель по белку достигнута: %s г.", "aiAnsSteps" to "Шагов сегодня: %s из %s. Осталось %s.", "aiAnsStepsDone" to "Цель по шагам достигнута: %s. Браво!", "aiAnsRecovery" to "Среднее восстановление: %s%%.", "aiAnsRecoveryTired" to "Утомлённые группы: %s.", "aiAnsRecoveryFresh" to "Все мышечные группы восстановлены.", "aiAnsDeload" to "Вы на неделе делода.", "aiAnsTomorrowRest" to "Завтра день отдыха.", "aiAnsTomorrowTrain" to "Завтра: %s.", "aiAnsNoData" to "Нет записанных данных по этому вопросу.",
        "aiBubbleHint" to "Я твой ИИ-тренер — готов помочь!",
         "deleteAccount" to "Удалить аккаунт",
        "exerciseHistory" to "История упражнения",  
        "favorite" to "Избранное",  "savedExercises" to "Сохранённые упражнения", "noFavorites" to "Нет сохранённых упражнений", "tapStarToSave" to "Нажмите звезду, чтобы сохранить упражнение", "removeFavorite" to "Удалить из избранного", 
        "addSet" to "Добавить подход", "exerciseNotes" to "Заметки", 
        "saveNotes" to "Сохранить", 
        "volume" to "Объём", "maxWeight" to "Макс вес", "maxReps" to "Макс повторы", "maxSet" to "Макс подход",
        "today" to "Сегодня", "thisWeek" to "Эта неделя", "thisMonth" to "Этот месяц",
        "totalVolumeLabel" to "Общий объём",
        "guest" to "Гость", "loginWithGoogle" to "Войти через Google", "loginWithFacebook" to "Войти через Facebook",
        "close" to "Закрыть",  "profile" to "Профиль",
        "appTagline" to "Тренируйся. Прогрессируй. Повторяй.", "or" to "или", "dark" to "Тёмная", "light" to "Светлая",
        "system" to "Системная",  
        "selectTheme" to "Выбрать тему", "settingsAndMore" to "Настройки и ещё", "workoutPlans" to "Планы тренировок",
        "muscleGroups" to "Мышечные группы",  "features" to "Функции", "activity" to "Активность", "tools" to "Инструменты", 
        "englishUS" to "Английский", "romana" to "Румынский", "russkiy" to "Русский", "ukrainska" to "Украинский",
        "francais" to "Французский", "deutsch" to "Немецкий", "espanol" to "Испанский",
        "italiano" to "Итальянский", "turkce" to "Турецкий", "portugues" to "Португальский", "polski" to "Польский",
        "motto1" to "Каждое повторение на счету.", "motto2" to "Сильнее, чем вчера.",
        "motto3" to "Твоё тело, твои правила.", "motto4" to "Превзойди свои пределы.",
        "motto5" to "Последовательность побеждает талант.", "motto6" to "Дисциплина — это свобода.",
        "motto7" to "Без коротких путей.", "motto8" to "Заработано, а не дано.",
        "motto9" to "Не останавливайся, когда устал. Останавливайся, когда закончил.", "motto10" to "Боль сегодня становится силой завтра.",
        "motto11" to "Великие вещи никогда не рождаются в зоне комфорта.", "motto12" to "Никогда не становится легче. Просто ты становишься сильнее.",
        "motto13" to "Не нужно быть экстремальным, просто будь последовательным.", "motto14" to "Твой единственный предел — это ты сам.",
        "motto15" to "Любой эксперт когда-то был новичком.", "motto16" to "Тело достигает того, во что верит разум.",
        "motto17" to "Отдых — часть процесса, а не враг.", "motto18" to "Маленькие шаги каждый день ведут к большим результатам.",
        "motto19" to "Тренируйся, как будто ты голоден. Оставайся скромным.", "motto20" to "Успех — это сумма маленьких усилий, повторяемых ежедневно.",
        "goodMorning" to "Доброе утро", "goodAfternoon" to "Добрый день", "goodEvening" to "Добрый вечер", "readyForTraining" to "Готов к тренировке?",
        "daysConsecutive" to "дней подряд", "todaysWorkout" to "Тренировка сегодня", "seeTodaysExercises" to "Смотреть упражнения на сегодня",
        "todayYouRest" to "Сегодня отдых", "restDayMessage" to "Отдых необходим для восстановления мышц. Используйте это время для восстановления и подготовки к следующей тренировке.",
        "restDayTip" to "Лёгкая растяжка или прогулка помогут поддержать кровообращение.",
        "dayLabel" to "День", "ofCycle" to "цикла",
        "howDoYouFeel" to "Как вы себя чувствуете?", "prTargetLabel" to "ЦЕЛЬ PR", "moodTiredTitle" to "ЛЁГКАЯ ТРЕНИРОВКА", "moodTiredBody" to "Вы устали — я убрал один подход в каждом упражнении, чтобы вы сохранили регулярность.", "moodEnergicTitle" to "ДЕНЬ ЭНЕРГИИ", "moodEnergicBody" to "По одному дополнительному подходу в каждом упражнении. Цель PR отмечена у одного из упражнений ниже.",  "tiredLabel" to "Устал", "normalLabel" to "Нормально", "energeticLabel" to "Энергичен", "moodRestSubtitle" to "День отдыха — тренировка сегодня не меняется", "moodRestTitle" to "Восстановление", "moodRestBody" to "Сон 7–9 ч и лёгкая мобильность сегодня. Отметка остаётся в истории и влияет на подсказку о разгрузке.", "moodDeloadTitle" to "Несколько дней низкой энергии", "moodDeloadBody" to "Усталость повторяется несколько дней. Подумайте о разгрузочной неделе — меньше объёма, те же движения.", "moodSwipeHint" to "Свайп — больше советов",
         "moodTiredSubtitle" to "Сегодня полегче", "moodNormalSubtitle" to "Держи ритм", "moodEnergeticSubtitle" to "День силы",
         "technicalTip" to "Технический совет",
        "weeklySummary" to "Итоги недели", "lastWeekLabel" to "прошл. неделя",
        "goalLabel" to "Совет по цели", "volumeLabel" to "Объём", "topExerciseLabel" to "Топ упражнение",
        "nutritionLabel" to "Питание", "motivationLabel" to "Мотивация",
        "gpsCardioMap" to "Cardio", "startTracking" to "Начать отслеживание", 
        "chatTitle" to "Чат",
        "friendProfileTitle" to "Профиль",
        "chatEmpty" to "Сообщений пока нет. Поздоровайтесь! 👋",
        "typeMessage" to "Введите сообщение...",
        "send" to "Отправить",
        "lastActivity" to "Последняя активность",
        "totalVolume" to "Общий объём",
        "inviteToChallenge" to "Вызвать",
        "inviteChallengeMessage" to "🏆 Вызываю тебя на {challenge}!",
        "removeFriendConfirmTitle" to "Удалить друга?",
        "removeFriendConfirmText" to "Вы удалите {name} из списка друзей.",
        "youLabel" to "Вы",
        "noChallengeRanking" to "В этом месяце вы не участвуете в одном испытании.",
        "chatNotificationTitle" to "Новое сообщение",
        "chatNotificationText" to "{name} отправил вам сообщение.",
        "readLabel" to "Прочитано",
        "contactInfo" to "Информация",
        "contactSendMessage" to "Отправить сообщение",
        "contactName" to "Имя",
        "contactMessage" to "Сообщение",
        "contactSend" to "Отправить",
        "contactMessageSent" to "Сообщение отправлено",
        "contactThankYou" to "Спасибо! Мы свяжемся с вами в ближайшее время.",
        "contactNameRequired" to "Имя обязательно.",
        "contactEmailInvalid" to "Неверный e-mail.",
        "contactMessageMin" to "Минимум 10 символов.",
        "contact" to "Контакты",
        "servingLabel" to "ПОРЦИЯ",
        "drinkLabel" to "Пить",
        "rhythmLabel" to "Ритм",
        "glassEveryHourTip" to "Стакан каждый час помогает держать ритм.",
        "monthlyChallengesTitle" to "Ежемесячные испытания",
        "monthlyChallengesSubtitle" to "5 новых испытаний каждый месяц",
        "viewAllChallenges" to "Все испытания",
        "challengeLabel" to "ИСПЫТАНИЕ",
        "challenge30Days" to "30 ДНЕЙ",
        "challengeMembersIn" to "участников уже внутри",
        "challengeCommunity" to "Тренируйся с сообществом",
        "challengeJoin" to "ВСТУПИТЬ",
        "challengeJoined" to "УЧАСТИЕ",
        "challengeProgram" to "Программа",
        "challengeMembersWord" to "участников",
        "challengeDayWord" to "День",
        "challengeRepsWord" to "повторений",
        "challengeDaysWord" to "дней",
        "challengeStepsWord" to "шагов",
        "challengeKmWord" to "км",
        "challengeSecWord" to "сек",
        "chStrengthTitle" to "Триада силы",
        "chHypertrophyTitle" to "Гипертрофия и объём",
        "chCardioTitle" to "Кардио и выносливость",
        "chSquatsTitle" to "Приседания и сила",
        "chCoreTitle" to "Кор и контроль",
        "chStrengthTagline" to "Приходи. Расти.",
        "chHypertrophyTagline" to "Гипертрофия и объём",
        "chCardioTagline" to "Кардио и выносливость",
        "chSquatsTagline" to "Приседания и сила",
        "chCoreTagline" to "Кор и контроль",
        "chStrengthDesc" to "Раздвинь свои пределы. Выработай постоянство. Одна тренировка за раз.",
        "chHypertrophyDesc" to "Тренируйся осознанно. Наращивай мышцы. Каждый подход важен.",
        "chCardioDesc" to "Ускорь темп. Развивай выносливость. Каждый день — дальше.",
        "chSquatsDesc" to "Создай базу. Найди свою силу. Каждое повторение важно.",
        "chCoreDesc" to "Владей движением. Развивай стабильность. Становись сильнее из центра.",
        "chStrengthF1" to "Ежедневные тренировки",
        "chStrengthF2" to "С собственным весом",
        "chStrengthF3" to "Все уровни",
        "chHypertrophyF1" to "Прогрессивная нагрузка",
        "chHypertrophyF2" to "Объём тренировок",
        "chHypertrophyF3" to "Умное восстановление",
        "chCardioF1" to "Ровный прогресс",
        "chCardioF2" to "Интервальные тренировки",
        "chCardioF3" to "Активное восстановление",
        "chSquatsF1" to "Идеальная техника",
        "chSquatsF2" to "Ежедневный прогресс",
        "chSquatsF3" to "Сильный низ тела",
        "chCoreF1" to "Стабильность кора",
        "chCoreF2" to "Контролируемое движение",
        "chCoreF3" to "Общая сила",
        "chStrengthFooter" to "30 дней. Ты сильнее.",
        "chHypertrophyFooter" to "30 дней. Больше объёма. Крепкие привычки.",
        "chCardioFooter" to "30 дней. Больше выносливости. Крепкие привычки.",
        "chSquatsFooter" to "30 дней. Глубже присед. Крепкие привычки.",
        "chCoreFooter" to "30 дней. Больше контроля. Крепкие привычки.",
        "challengeLeaderboard" to "Рейтинг",
        "leaderboardRank" to "#",
        "leaderboardYou" to "Ты",
        "leaderboardMembers" to "участников",
        "leaderboardEmpty" to "Пока нет участников",
        "leaderboardFriends" to "Друзья",
        "leaderboardAll" to "Все",
        "viewLeaderboard" to "Открыть рейтинг",
        "challengeStreakWord" to "серия",
        "progTriadTitle" to "Триада силы",
        "progTriadDesc" to "1 000 отжиманий, 500 брусьев и 300 подтягиваний за 30 дней. Распределяй повторения как хочешь.",
        "progPyramidTitle" to "Пирамида на 14 дней",
        "progPyramidDesc" to "День 1: 10 повторений. Добавляй по 5 в день до 75 в день 14.",
        "progPlankTitle" to "Планка 5 минут",
        "progPlankDesc" to "Начни с 45 секунд и добавляй по 10 секунд в день до 5 минут.",
        "progTest100Title" to "Тест 100",
        "progTest100Desc" to "100 повторений в день 21 день, в любом количестве подходов.",
        "progGvtTitle" to "Неделя 10x10",
        "progGvtDesc" to "7 дней: 10 подходов по 10 повторений с 60% максимума, одна группа мышц в день.",
        "progDropSetTitle" to "Экстремальный дроп-сет",
        "progDropSetDesc" to "Последнее упражнение: 3 последовательных снижения веса без отдыха.",
        "progLinearTitle" to "Линейная прогрессия",
        "progLinearDesc" to "Добавляй 2,5 кг каждую неделю к трём выбранным базовым упражнениям.",
        "progStepsTitle" to "10 000 шагов в день",
        "progStepsDesc" to "Минимум 10 000 шагов каждый день, 30 дней без пропусков.",
        "prog100kmTitle" to "100 км за месяц",
        "prog100kmDesc" to "Бег или быстрая ходьба: 100 км за 30 дней (около 3,3 км в день).",
        "progTabataTitle" to "Табата каждый день",
        "progTabataDesc" to "14 дней: 8 раундов по 20 секунд максимум и 10 секунд отдыха.",
        "progSquatPyramidTitle" to "Пирамида на 14 дней",
        "progSquatPyramidDesc" to "Приседания: 10 повторений в день 1, +5 в день до 75 в день 14.",
        "progSquatTestTitle" to "Тест 100",
        "progSquatTestDesc" to "100 приседаний в день 21 день, в любом количестве подходов.",
        "progFormTitle" to "Идеальная техника",
        "progFormDesc" to "Контролируемый темп, полная амплитуда, колени над носками.",
        "progCoreStabilityTitle" to "Стабильность кора",
        "progCoreStabilityDesc" to "Dead bug, bird dog и hollow hold: по 3 подхода ежедневно.",
        "progCoreControlTitle" to "Контроль и дыхание",
        "progCoreControlDesc" to "Медленное движение, напряжённый кор и контролируемое дыхание в каждом повторении.",
        "pauseTracking" to "Пауза", "resumeTracking" to "Продолжить",
        "distance" to "Дистанция", "pace" to "Темп", "speed" to "Скорость", "duration" to "Длительность",
        "avgSpeed" to "Средняя скорость", "avgPace" to "Средний темп", "metricsLabel" to "Показатели",
        "pulse" to "Пульс", "heartRateMin" to "Мин", "heartRateMax" to "Макс",
        "connectWatch" to "Подключить часы",
        "connectWatchHint" to "Пульс измеряется только при подключении часов через Health Connect.",
        "noHeartRateData" to "Данных о пульсе пока нет.",
        "savedRoutes" to "Сохранённые маршруты", "noSavedRoutes" to "Нет сохранённых маршрутов",
        "routeName" to "Название маршрута", "saveRoute" to "Сохранить маршрут", "deleteRoute" to "Удалить маршрут",
        "locationPermissionRequired" to "Требуется разрешение на местоположение",
        "restDaysTitle" to "Дни отдыха и разгрузка", "restDaysSubtitle" to "Автоматическое планирование восстановления, растяжки, лёгкой йоги",
        "deloadWeek" to "Неделя разгрузки", "recoverySchedule" to "График восстановления",
        "stretching" to "Растяжка", "lightYoga" to "Лёгкая йога", "foamRolling" to "Фоамроллинг",
         "nextRestDay" to "Следующий день отдыха",
        "muscleNeedsRest" to "Мышцам нужен отдых", 
        "deloadInfo" to "Информация о разгрузке", "suggestedActivities" to "Рекомендованные активности",
        "activeRecovery" to "Активное восстановление", "lightWalk" to "Лёгкая прогулка",
        "save" to "Сохранить",
        "allGood" to "Всё в порядке", "alreadyHaveAccount" to "Уже есть аккаунт?", "autoDeloadEnabled" to "Авторазгрузка включена",
        "avgRecovery" to "Среднее восстановление", "caloriesBurned" to "Сожжённые калории", "confirmPassword" to "Подтвердите пароль",
        "createAccountTitle" to "Создать аккаунт", "deloadActive" to "Разгрузка активна", "deloadHistory" to "История разгрузок",
        "deloadInterval" to "Интервал разгрузки", "deloadNewValue" to "Новое значение", "deloadNormalValue" to "Нормальное значение",
        "deloadPreview" to "Предпросмотр разгрузки", "deloadPreviewSubtitle" to "Посмотрите сокращённый план для следующей разгрузки", "deloadActiveThisWeek" to "Разгрузка активна на этой неделе",         "recommendedForYou" to "Рекомендовано для вас", "tapToSchedule" to "Нажмите для планирования", "dontHaveAccount" to "Нет аккаунта?", "emailError" to "Неверный email",
        "endDeload" to "Завершить разгрузку", "foamRollingDescription" to "Снимите напряжение мышц с помощью ролла",
        "heightCm" to "Рост (см)", "lissDescription" to "Лёгкая кардио для активного восстановления",
        "loginInstead" to "Войти вместо этого", "musclesTiredCount" to "мышц устали",
        "nameError" to "Имя обязательно", "nameField" to "Имя", "optional" to "Необязательно",
        "passwordError" to "Пароль должен содержать минимум 8 символов", "passwordMismatch" to "Пароли не совпадают",
        "passwordStrengthMedium" to "Средний", "passwordStrengthStrong" to "Сильный", "passwordStrengthWeak" to "Слабый",
        "privacyPolicyLink" to "Политика конфиденциальности", "recoveryTargeted" to "Целевое восстановление",
        "startDeload" to "Начать разгрузку", "stretchingDescription" to "Улучшите гибкость и мобильность", "warmupStretch" to "Разминка", "cooldownStretch" to "Заминка",
        "termsAndConditions" to "Условия использования", "termsPrefix" to "Продолжая, вы соглашаетесь с нашими",
        "timeForDeload" to "Время для разгрузки", "weeks" to "недель",
        "deloadReasonAuto" to "Время для разгрузки",
        "deloadReasonGeneral" to "Общая разгрузка",
        "deloadDueBanner" to "Снизьте объём на этой неделе для полного восстановления",
        "dailyIntake" to "Дневное потребление",
        "bio" to "О себе",
        "currentPassword" to "Текущий пароль",
        "newPassword" to "Новый пароль",
        "confirmNewPassword" to "Подтвердите новый пароль",
        "changeLabel" to "Изменить",
        "currentPasswordRequired" to "Требуется текущий пароль",
        "passwordTooShort" to "Новый пароль должен содержать минимум 8 символов",
        "enterPasswordToConfirm" to "Введите пароль для подтверждения",
        "passwordRequiredToDelete" to "Для удаления аккаунта требуется пароль",
        "lowLabel" to "Низкий",
        "highLabel" to "Высокий",
        "newChat" to "Новый чат",
        "serverSettings" to "Настройки сервера",
        "deloadWhyTitle" to "Зачем разгрузка?",
        "deloadWhyBody" to "Интенсивные тренировки %d недель подряд накапливают усталость. Разгрузочная неделя снижает объём, чтобы мышцы полностью восстановились, и вы вернулись сильнее.",
        "deloadDuration" to "Длительность",
        "deload1Week" to "1 неделя",
        "deload2Weeks" to "2 недели",
        "deloadReduction" to "Снижение",
        "deloadCompound" to "БАЗ",
        "deloadNoHistory" to "Разгрузок пока нет. После завершения разгрузочной недели она появится здесь с прогрессом восстановления.",
        "editRestDay" to "Изменить день отдыха",
        "deloadDayOf" to "День %d из %d",
        "gpsSearching" to "Поиск GPS-сигнала...",
        "gpsError" to "Ошибка GPS",
        "running" to "Бег",
        "cycling" to "Велосипед",
        "walking" to "Ходьба",
        "routePoints" to "Точки",
        "paused" to "Пауза", "estimatedOneRm" to "Расч. 1ПМ", "nextSetSuggestion" to "Следующий подход", "setTypeWarmup" to "Разминка", "setTypeWorking" to "Рабочий", "setTypeDrop" to "Дроп", "setTypeAmrap" to "AMRAP", "setTypePaused" to "Пауза", "setTypeTempo" to "Темпо", "rpeLabel" to "RPE",
        "steps" to "шагов",
        "timerFinished" to "Время вышло!",
        "timeToStartNextSet" to "Готовы к следующему подходу!",
        "weeksSinceLastDeload" to "Недель с последней разгрузки", "weightKg" to "Вес (кг)",
        "yogaDescription" to "Расслабьтесь и улучшите мобильность с помощью йоги",  
        "gpsDisabledTitle" to "GPS отключён",
        "gpsDisabledMessage" to "Включите GPS в настройках телефона для отслеживания маршрута в реальном времени.",
        "openSettings" to "Открыть настройки",
         "weightKgLabel" to "Вес (кг)", "repsLabel" to "Повторения",
        "estimated1rm" to "Расчётное 1ПМ", "intensityZones" to "Зоны интенсивности",
        "zoneStrength" to "Сила (1-2 повт.)", "zoneStrengthHypertrophy" to "Сила-Гипертрофия (3-5 повт.)",
        "zoneHypertrophy" to "Гипертрофия (6-8 повт.)", "zoneHypertrophyEndurance" to "Гипертрофия-Выносливость (10-12 повт.)",
        "zoneEndurance" to "Выносливость (15+ повт.)", 
        "totalVolumeLabel" to "Общий объём", "muscleGroups" to "Группы мышц", "weeklyTab" to "Неделя",
         "pbsTab" to "Рекорды", "statsMax" to "Макс", "statsVol" to "Объём", "statsNew" to "Новый", "minShort" to "мин",
        "keepTraining" to "Продолжайте тренироваться чтобы побить свои рекорды!",
        "plateCalculatorTitle" to "Калькулятор блинов", "strengthTools" to "Лаборатория силы", "targetWeightLabel" to "Целевой вес",
        "menu" to "Меню",
        "foodNamePlaceholder" to "Напр.: куриная грудка", "brandPlaceholder" to "Напр.: Farm Foods", "backendServerAddress" to "Адрес сервера:", "aiApiKeyOptional" to "API-ключ AI-тренера (необязательно):", "leaveEmptyForDefaultServer" to "Оставьте пустым для URL сервера по умолчанию. Ключ API нужен, только если на сервере включена аутентификация.", "kcal" to "ККАЛ", "deleteAccountWarning" to "Это действие необратимо. Все ваши данные будут удалены.", "yes" to "ДА", "no" to "НЕТ", "setStepGoal" to "Установить цель по шагам", "enterDailyStepGoal" to "Введите вашу дневную цель по шагам",
        "history" to "История", "deleteChat" to "Удалить чат", "bodyAnatomy" to "Анатомия тела", "leaveEmptyIfAuthDisabled" to "Оставьте пустым, если аутентификация отключена", "floatingWindow" to "Плавающее окно", "float" to "Поверх", "clear" to "Очистить", "decrease" to "Уменьшить", "increase" to "Увеличить", "exercise" to "Упражнение", "top" to "ТОП", "play" to "Играть", "reset" to "Сбросить", "selected" to "Выбрано", "loadingPlaylists" to "Загрузка плейлистов...", "failedToLoadPlaylists" to "Не удалось загрузить плейлисты", "noPlaylistsFound" to "Плейлисты не найдены", "createPlaylistFirst" to "Сначала создайте плейлист в Spotify", "authenticationFailed" to "Ошибка аутентификации", "unknownError" to "Неизвестная ошибка", "selectPlaylist" to "Выберите плейлист", "choosePlaylist" to "Выберите плейлист для тренировки", "tracks" to "треков", "connectToSpotify" to "Подключиться к Spotify", "spotifyAccessDescription" to "Получите доступ к своим плейлистам и создайте идеальный саундтрек для тренировки", "loginWithSpotify" to "Войти через Spotify", "spotifyRedirectInfo" to "Вы будете перенаправлены в Spotify для авторизации", "navy" to "Navy", "bmi" to "ИМТ", "exportBackup" to "Экспорт резервной копии",
        "barWeightLabel" to "Вес штанги", "lbsKg" to "фунт/кг",
        "platesPerSide" to "Блины на каждую сторону", "plateUnit" to "блина",
        "eachSide" to "на каждую сторону", "total" to "Итого",
        "weightTooLight" to "Вес слишком мал для блинов (только штанга:",
        "plateCalcNote" to "Калькулятор блинов автоматически вычисляет какие блины нужно добавить на штангу для достижения целевого веса.", "oneRmCalcNote" to "Оцените свой одноповторный максимум по любому весу и числу повторов и узнайте зоны для силы, гипертрофии и выносливости.",
        "howToGet" to "Как получить:",
        "gender" to "Пол", "age" to "Возраст", "method" to "Метод", "waistCm" to "Талия (см)", "neckCm" to "Шея (см)", "hipsCm" to "Бёдра (см)", "estimatedBodyFat" to "Расчётный % жира", "navyMethodInfo" to "Метод ВМС: использует измерение обхватов",  "bodyFatCalculator" to "Калькулятор жира", "newPRs" to "Новые рекорды", "exerciseBreakdown" to "Детали упражнений", "done" to "Готово", "weightGoal" to "Цель по весу", "currentWeight" to "Текущий вес", "target" to "Цель", "deadline" to "Срок", "goalDetails" to "Детали цели", "startWeight" to "Начальный вес", "targetWeight" to "Целевой вес",  "noActiveGoal" to "Нет активной цели", "setGoalToTrack" to "Установите цель для отслеживания прогресса",         "setGoal" to "Установить цель", "pastGoals" to "Прошлые цели", "calculate" to "Рассчитать",
        "weightEvolution" to "Динамика веса", "measurements" to "измерений", "startedOn" to "Начато", "editGoal" to "Изменить цель",
        "equipDumbbells" to "Гантели", "equipBarbell" to "Штанга", "equipMachine" to "Тренажёр", "equipCable" to "Блок", "equipBodyweight" to "Свой вес", "equipEZBar" to "EZ штанга", "equipSmithMachine" to "Смит", "equipKettlebell" to "Гиря", "equipStabilityBall" to "Фитбол", "equipSledMachine" to "Толкающая платформа", "equipBand" to "Лента",
        "energizeLabel" to "Энергия",
        "performLabel" to "Производительность",
        "pushItLabel" to "Давай",
        "openSpotifyLabel" to "Открыть Spotify",
        "tapToPlayLabel" to "Нажмите для воспроизведения в Spotify",
        "startingWorkoutLabel" to "Запускаем музыку для тренировки...",
        "signUpSuccessMessage" to "Аккаунт создан! Пожалуйста, войдите.",
        "trainingSectionLabel" to "Тренировки", "socialSectionLabel" to "Социальное", "dailySectionLabel" to "Ежедневно", "frequencyLabel" to "Частота", "xPerWeek" to "x / нед", "editProfile" to "Редактировать профиль", "memberSince" to "Участник с", "changePassword" to "Сменить пароль",
        "updateTitle" to "Доступна новая версия", "updateMessage" to "Kinetic %s выпущена. У вас установлена версия v%s.\n\nНажмите, чтобы скачать новый APK.", "updateDownload" to "Скачать", "updateLater" to "Позже",
        "activeDesc" to "Тренировки + ежедневная активность",
        "permanentPlan" to "Пожизненный план",
        "vsPrevious" to "по сравнению с прошлым",
        "free" to "Бесплатно",
        "lifetimeAccess" to "Пожизненный доступ",
        "male" to "Мужчина",
        "purchaseFailed" to "Ошибка покупки",
        "perMonth" to "/мес",
        "veryActiveDesc" to "Интенсивные тренировки + физическая работа",
        "restorePurchase" to "Восстановить покупки",
        "freePlan" to "Бесплатный",
        "veryActive" to "Очень активный",
        "whatsYourAge" to "Сколько вам лет?",
        "sedentary" to "Сидячий",
        "unlockedForMinutes" to "Разблокировано: осталось %s",
        "watchAdToUnlock" to "Посмотреть рекламу (разблокировать на 30 мин)",
        "remaining" to "осталось",
        "whatsYourGender" to "Ваш пол?",
        "restoreSuccess" to "Покупки восстановлены",
        "buyNow" to "Купить",
        "bestValue" to "Лучшая цена",
        "noPurchasesToRestore" to "Нет покупок для восстановления",
        "sessions" to "тренировки",
        "active" to "Активный",
        "allExercises" to "Все упражнения",
        "saveExercise" to "Сохранить упражнение",
        "perYear" to "/год",
        "mostPopular" to "Самый популярный",
        "unlockPremiumSubtitle" to "Получите доступ ко всем расширенным функциям",
        "female" to "Женщина",
        "purchaseSuccess" to "Покупка успешна! Добро пожаловать в Premium.",
        "upgradeToUnlock" to "Обновите тариф, чтобы разблокировать",
        "dailyAdLimitReached" to "Вы достигли дневного лимита разблокировок",
        "sedentaryDesc" to "Офисная работа, мало движений",
        "adUnlockSuccess" to "Функция разблокирована на 30 минут!",
        "cancelAnytime" to "Отмена в любое время в Google Play",
        "purchaseCancelled" to "Покупка отменена",
        "currentPlan" to "Текущий план",
        "adNotReady" to "Реклама не готова. Попробуйте еще раз.",
        "whatsYourActivityLevel" to "Каков ваш уровень активности?",
        "workoutAnalytics" to "Аналитика тренировок",
        "mostTrained" to "Самое тренируемое",
        "unlockPremiumTitle" to "Откройте Kinetic Premium",
        "oneTimePayment" to "разовый платеж",
        "goalComplete" to "Цель достигнута!", "waterStreak" to "Серия гидратации", "waterStreakShort" to "Серия", "waterAvgShort" to "Средняя 7д", "waterBestShort" to "Рекорд",  "ofGoal" to "от цели", "editWaterGoal" to "Изменить цель воды", "newWaterGoal" to "Новая цель (мл)",
        "undo" to "Отменить",
        "workoutReminderTitle" to "Тренировка сегодня",
        "workoutReminderBody" to "Время наращивать силу. Сосредоточьтесь на __GROUPS__ сегодня. Выкладывайтесь на максимум на каждом подходе и побеждайте свои личные рекорды.",
        "workoutReminderText" to "Сегодня день тренировки! Приготовьтесь!", "syncCompleteTitle" to "Синхронизация завершена", "syncCompleteText" to "Ваши данные тренировок успешно синхронизированы с облаком.", "syncFailedTitle" to "Ошибка синхронизации", "syncFailedText" to "Не удалось синхронизировать данные. Проверьте интернет и попробуйте снова.", "updateAvailableTitle" to "Доступно обновление", "updateAvailableText" to "Версия __VERSION__ готова к установке. Откройте настройки для загрузки.", "streakTitle" to "__COUNT__ дней подряд!", "streakText" to "Потрясающе! Вы тренировались __COUNT__ дней подряд. Продолжайте!", "newPrTitle" to "Новый личный рекорд!", "newPrText" to "Вы подняли __WEIGHT__ кг в упражнении __EXERCISE__. Новый рекорд!", "restDayMsgTitle" to "День отдыха", "restDayMsgText" to "Сегодня ваш день отдыха. Восстановление так же важно, как тренировки.", "planSharedTitle" to "План отправлен", "planSharedText" to "Вы поделились планом \"__PLAN__\" с __NAME__.", "seedWelcomeTitle" to "Добро пожаловать в KINETIC!", "seedWelcomeText" to "Ваш фитнес-путь начинается здесь. Отслеживайте тренировки, ставьте цели и бейте рекорды.", "seedHydrationTitle" to "Пейте воду", "seedHydrationText" to "Вода во время тренировки улучшает результаты до 20%. Установите напоминание!", "seedInboxTitle" to "Новое: входящие сообщения", "seedInboxText" to "Здесь вы получаете напоминания о тренировках, уведомления о синхронизации и оповещения о достижениях.",
        "workoutChannelName" to "Напоминания о тренировках",
        "weeklySummaryTitle" to "Итоги недели",
        "weeklySummaryText" to "Вы тренировались __COUNT__ раз за эту неделю! Продолжайте!",
        "weeklySummaryChannelName" to "Еженедельный отчёт",
        "streakReminderTitle" to "Не прерывайте серию!",
        "streakReminderText" to "Тренируйтесь сегодня, чтобы сохранить серию из __STREAK__ дней!",
        "streakChannelName" to "Напоминания о серии",
        "goalProgressTitle" to "Прогресс шагов",
        "goalProgressText" to "Вы достигли __PERCENT__% цели по шагам! (__CURRENT__/__GOAL__)",
        "goalProgressChannelName" to "Прогресс цели",
        "achievementTitle" to "Достижение открыто!",
        "achievementText" to "Поздравляем! Вы открыли новый значок!",
        "achievementChannelName" to "Достижения",
        "tutorialTitle" to "Добро пожаловать в Kinetic",
        "tutorialSkip" to "Пропустить",
        "tutorialNext" to "Далее",
        "tutorialDone" to "Понятно!",
        "tutorialPage1Title" to "Кольца дашборда",
        "tutorialPage1Desc" to "Отслеживайте ежедневный прогресс с кольцами активности. Шаги, калории и завершение тренировки.",
        "tutorialPage2Title" to "Начать тренировку",
        "tutorialPage2Desc" to "Выбирайте из более чем 1300 упражнений. Отслеживайте подходы, повторения и вес.",
        "tutorialPage3Title" to "Мышечные группы",
        "tutorialPage3Desc" to "Визуализируйте, какие мышцы вы тренировали и какие нуждаются в восстановлении.",
        "tutorialPage4Title" to "Отслеживание восстановления",
        "tutorialPage4Desc" to "Мониторьте восстановление мышц в течение 72 часов. Знайте, когда готовы к тренировке.",
        "tutorialPage5Title" to "Статистика и прогресс",
        "tutorialPage5Desc" to "Наблюдайте за ростом силы с подробными графиками, личными рекордами и сериями.",
        "tutAnn1" to "Кольца активности — шаги, калории, тренировка", "tutAnn2" to "Советы фитнес-ассистента",
        "tutAnn3" to "Список упражнений: подходы, повторения, вес", "tutAnn4" to "Сохраняйте подходы одним касанием",
        "tutAnn5" to "Объём и личные рекорды", "tutAnn6" to "Недельная сводка и серии",
        "tutorialCtaTitle" to "Готовы к первой тренировке?", "tutorialCtaDesc" to "Ваша тренировка уже готова. Нажмите «Старт» и начните.",
        "help" to "Помощь"
    ))

    fun translateMuscleGroup(group: String, strings: Strings): String {
        return when (group) {
            "Piept", "Chest" -> strings.chest
            "Spate", "Back" -> strings.backMuscle
            "Umeri", "Shoulders" -> strings.shoulders
            "Biceps" -> strings.biceps
            "Triceps" -> strings.triceps
            "Abdomen", "Core" -> strings.core
            "Picioare", "Thighs" -> strings.thighs
            "Fese", "Glutes" -> strings.glutes
            "Gambe", "Calves" -> strings.calves
            "Cardio" -> strings.cardio
            "Antebrate", "Forearms" -> strings.forearms
            "Gat & Trapezi", "Neck & Traps" -> strings.neckAndTraps
            else -> group
        }
    }

    fun translateEquipment(equipment: String, strings: Strings): String {
        return when (equipment) {
            "Dumbbells" -> strings.equipDumbbells
            "Barbell" -> strings.equipBarbell
            "Machine" -> strings.equipMachine
            "Cable" -> strings.equipCable
            "Bodyweight" -> strings.equipBodyweight
            "EZ Bar" -> strings.equipEZBar
            "Smith Machine" -> strings.equipSmithMachine
            "Kettlebell" -> strings.equipKettlebell
            "Stability Ball" -> strings.equipStabilityBall
            "Sled Machine" -> strings.equipSledMachine
            "Band" -> strings.equipBand
            else -> equipment
        }
    }
    data class TranslatedBadge(val title: String, val description: String, val hint: String)

    fun getTranslatedBadge(badgeKey: String, lang: String): TranslatedBadge {
        return when (lang) {
            "ro" -> when (badgeKey) {
                "first_workout" -> TranslatedBadge("Primul Antrenament", "Ai completat primul antrenament", "Loghează primul tău antrenament")
                "7day_streak" -> TranslatedBadge("Șir de 7 Zile", "Te-ai antrenat 7 zile consecutiv", "Antrenează-te 7 zile consecutive")
                "30day_streak" -> TranslatedBadge("Șir de 30 Zile", "Te-ai antrenat 30 zile consecutiv", "Antrenează-te 30 zile consecutive")
                "pr_machine" -> TranslatedBadge("Mașinărie de PR", "Ai stabilit 10 recorduri personale", "Setează 10 recorduri personale")
                "century_club" -> TranslatedBadge("Clubul sutelor", "Ai completat 100 de antrenamente", "Loghează 100 de antrenamente")
                "social_butterfly" -> TranslatedBadge("Fluture Social", "Ai adăugat 10 prieteni", "Adaugă 10 prieteni")
                "helping_hand" -> TranslatedBadge("Mâna de Ajutor", "Ai comentat la 10 postări", "Comentează la 10 postări")
                "1000kg_club" -> TranslatedBadge("Clubul 1000kg", "Ai ridicat 1000kg total într-o sesiune", "Ridică 1000kg total într-o sesiune")
                "challenge_winner" -> TranslatedBadge("Câștigător Provocare", "Ai câștigat provocarea săptămânii", "Câștigă provocarea săptămânii")
                else -> TranslatedBadge(badgeKey, "", "")
            }
            "ru" -> when (badgeKey) {
                "first_workout" -> TranslatedBadge("Первая тренировка", "Вы завершили первую тренировку", "Проведите первую тренировку")
                "7day_streak" -> TranslatedBadge("Серия 7 дней", "Вы тренировались 7 дней подряд", "Тренируйтесь 7 дней подряд")
                "30day_streak" -> TranslatedBadge("Серия 30 дней", "Вы тренировались 30 дней подряд", "Тренируйтесь 30 дней подряд")
                "pr_machine" -> TranslatedBadge("Машина рекордов", "Вы установили 10 личных рекордов", "Установите 10 личных рекордов")
                "century_club" -> TranslatedBadge("Клуб сотни", "Вы провели 100 тренировок", "Проведите 100 тренировок")
                "social_butterfly" -> TranslatedBadge("Социальная бабочка", "Вы добавили 10 друзей", "Добавьте 10 друзей")
                "helping_hand" -> TranslatedBadge("Рука помощи", "Вы прокомментировали 10 постов", "Прокомментируйте 10 постов")
                "1000kg_club" -> TranslatedBadge("Клуб 1000кг", "Вы подняли 1000кг за одну тренировку", "Поднимите 1000кг за одну тренировку")
                "challenge_winner" -> TranslatedBadge("Победитель челленджа", "Вы выиграли челлендж недели", "Выиграйте челлендж недели")
                else -> TranslatedBadge(badgeKey, "", "")
            }
            "uk" -> when (badgeKey) {
                "first_workout" -> TranslatedBadge("Перше тренування", "Ви завершили перше тренування", "Проведіть перше тренування")
                "7day_streak" -> TranslatedBadge("Серія 7 днів", "Ви тренувались 7 днів поспіль", "Тренуйтесь 7 днів поспіль")
                "30day_streak" -> TranslatedBadge("Серія 30 днів", "Ви тренувались 30 днів поспіль", "Тренуйтесь 30 днів поспіль")
                "pr_machine" -> TranslatedBadge("Машина рекордів", "Ви встановили 10 особистих рекордів", "Встановіть 10 особистих рекордів")
                "century_club" -> TranslatedBadge("Клуб сотні", "Ви провели 100 тренувань", "Проведіть 100 тренувань")
                "social_butterfly" -> TranslatedBadge("Соціальний метелик", "Ви додали 10 друзів", "Додайте 10 друзів")
                "helping_hand" -> TranslatedBadge("Рука допомоги", "Ви прокоментували 10 дописів", "Прокоментуйте 10 дописів")
                "1000kg_club" -> TranslatedBadge("Клуб 1000кг", "Ви підняли 1000кг за одне тренування", "Підніміть 1000кг за одне тренування")
                "challenge_winner" -> TranslatedBadge("Переможець челенджу", "Ви виграли челендж тижня", "Виграйте челендж тижня")
                else -> TranslatedBadge(badgeKey, "", "")
            }
            "fr" -> when (badgeKey) {
                "first_workout" -> TranslatedBadge("Première séance", "Vous avez terminé votre première séance", "Effectuez votre première séance")
                "7day_streak" -> TranslatedBadge("Série de 7 jours", "Vous vous êtes entraîné 7 jours d'affilée", "Entraînez-vous 7 jours d'affilée")
                "30day_streak" -> TranslatedBadge("Série de 30 jours", "Vous vous êtes entraîné 30 jours d'affilée", "Entraînez-vous 30 jours d'affilée")
                "pr_machine" -> TranslatedBadge("Machine à records", "Vous avez établi 10 records personnels", "Établissez 10 records personnels")
                "century_club" -> TranslatedBadge("Club du centenaire", "Vous avez enregistré 100 séances", "Enregistrez 100 séances")
                "social_butterfly" -> TranslatedBadge("Papillon social", "Vous avez ajouté 10 amis", "Ajoutez 10 amis")
                "helping_hand" -> TranslatedBadge("Main secourable", "Vous avez commenté 10 publications", "Commentez 10 publications")
                "1000kg_club" -> TranslatedBadge("Club des 1000kg", "Vous avez soulevé 1000kg en une séance", "Soulevez 1000kg en une séance")
                "challenge_winner" -> TranslatedBadge("Vainqueur du défi", "Vous avez remporté le défi de la semaine", "Remportez le défi de la semaine")
                else -> TranslatedBadge(badgeKey, "", "")
            }
            "de" -> when (badgeKey) {
                "first_workout" -> TranslatedBadge("Erstes Training", "Du hast dein erstes Training abgeschlossen", "Schließe dein erstes Training ab")
                "7day_streak" -> TranslatedBadge("7-Tage-Serie", "Du hast 7 Tage hintereinander trainiert", "Trainiere 7 Tage hintereinander")
                "30day_streak" -> TranslatedBadge("30-Tage-Serie", "Du hast 30 Tage hintereinander trainiert", "Trainiere 30 Tage hintereinander")
                "pr_machine" -> TranslatedBadge("PR-Maschine", "Du hast 10 persönliche Rekorde aufgestellt", "Stelle 10 persönliche Rekorde auf")
                "century_club" -> TranslatedBadge("Jahrhundert-Club", "Du hast 100 Trainings absolviert", "Absolviere 100 Trainings")
                "social_butterfly" -> TranslatedBadge("Sozialer Schmetterling", "Du hast 10 Freunde hinzugefügt", "Füge 10 Freunde hinzu")
                "helping_hand" -> TranslatedBadge("Helfende Hand", "Du hast 10 Beiträge kommentiert", "Kommentiere 10 Beiträge")
                "1000kg_club" -> TranslatedBadge("1000kg-Club", "Du hast 1000kg in einer Einheit gehoben", "Hebe 1000kg in einer Einheit")
                "challenge_winner" -> TranslatedBadge("Challenge-Sieger", "Du hast die Wochen-Challenge gewonnen", "Gewinne die Wochen-Challenge")
                else -> TranslatedBadge(badgeKey, "", "")
            }
            "es" -> when (badgeKey) {
                "first_workout" -> TranslatedBadge("Primer entrenamiento", "Completaste tu primer entrenamiento", "Completa tu primer entrenamiento")
                "7day_streak" -> TranslatedBadge("Racha de 7 días", "Entrenaste 7 días seguidos", "Entrena 7 días seguidos")
                "30day_streak" -> TranslatedBadge("Racha de 30 días", "Entrenaste 30 días seguidos", "Entrena 30 días seguidos")
                "pr_machine" -> TranslatedBadge("Máquina de récords", "Estableciste 10 récords personales", "Establece 10 récords personales")
                "century_club" -> TranslatedBadge("Club del centenario", "Registraste 100 entrenamientos", "Registra 100 entrenamientos")
                "social_butterfly" -> TranslatedBadge("Mariposa social", "Agregaste 10 amigos", "Agrega 10 amigos")
                "helping_hand" -> TranslatedBadge("Mano helpful", "Comentaste 10 publicaciones", "Comenta 10 publicaciones")
                "1000kg_club" -> TranslatedBadge("Club de 1000kg", "Levantaste 1000kg en una sesión", "Levanta 1000kg en una sesión")
                "challenge_winner" -> TranslatedBadge("Ganador del reto", "Ganaste el reto de la semana", "Gana el reto de la semana")
                else -> TranslatedBadge(badgeKey, "", "")
            }
            "it" -> when (badgeKey) {
                "first_workout" -> TranslatedBadge("Primo allenamento", "Hai completato il primo allenamento", "Completa il primo allenamento")
                "7day_streak" -> TranslatedBadge("Serie di 7 giorni", "Ti sei allenato 7 giorni consecutivi", "Allénati 7 giorni consecutivi")
                "30day_streak" -> TranslatedBadge("Serie di 30 giorni", "Ti sei allenato 30 giorni consecutivi", "Allénati 30 giorni consecutivi")
                "pr_machine" -> TranslatedBadge("Macchina dei PR", "Hai stabilito 10 record personali", "Stabilisci 10 record personali")
                "century_club" -> TranslatedBadge("Club del secolo", "Hai registrato 100 allenamenti", "Registrа 100 allenamenti")
                "social_butterfly" -> TranslatedBadge("Farfalla sociale", "Hai aggiunto 10 amici", "Aggiungi 10 amici")
                "helping_hand" -> TranslatedBadge("Mano aiutante", "Hai commentato 10 post", "Commenta 10 post")
                "1000kg_club" -> TranslatedBadge("Club dei 1000kg", "Hai sollevato 1000kg in una sessione", "Sollevа 1000kg in una sessione")
                "challenge_winner" -> TranslatedBadge("Vincitore della sfida", "Hai vinto la sfida della settimana", "Vinci la sfida della settimana")
                else -> TranslatedBadge(badgeKey, "", "")
            }
            "tr" -> when (badgeKey) {
                "first_workout" -> TranslatedBadge("İlk antrenman", "İlk antrenmanını tamamladın", "İlk antrenmanını tamamla")
                "7day_streak" -> TranslatedBadge("7 günlük seri", "7 gün üst üste antrenman yaptın", "7 gün üst üste antrenman yap")
                "30day_streak" -> TranslatedBadge("30 günlük seri", "30 gün üst üste antrenman yaptın", "30 gün üst üste antrenman yap")
                "pr_machine" -> TranslatedBadge("PR makinesi", "10 kişisel rekor kırdın", "10 kişisel rekor kır")
                "century_club" -> TranslatedBadge("Yüzler kulübü", "100 antrenman kaydettin", "100 antrenman kaydet")
                "social_butterfly" -> TranslatedBadge("Sosyal kelebek", "10 arkadaş ekledin", "10 arkadaş ekle")
                "ndering_hand" -> TranslatedBadge("Yardımsever el", "10 gönderiye yorum yaptın", "10 gönderiye yorum yap")
                "1000kg_club" -> TranslatedBadge("1000kg kulübü", "Bir seansta 1000kg kaldırdın", "Bir seansta 1000kg kaldır")
                "challenge_winner" -> TranslatedBadge("Challenge Kazananı", "Haftanın challenge'ını kazandın", "Haftanın challenge'ını kazan")
                else -> TranslatedBadge(badgeKey, "", "")
            }
            "pt" -> when (badgeKey) {
                "first_workout" -> TranslatedBadge("Primeiro treino", "Você completou seu primeiro treino", "Complete seu primeiro treino")
                "7day_streak" -> TranslatedBadge("Sequência de 7 dias", "Você treinou 7 dias seguidos", "Treine 7 dias seguidos")
                "30day_streak" -> TranslatedBadge("Sequência de 30 dias", "Você treinou 30 dias seguidos", "Treine 30 dias seguidos")
                "pr_machine" -> TranslatedBadge("Máquina de recordes", "Você estabeleceu 10 recordes pessoais", "Estabeleça 10 recordes pessoais")
                "century_club" -> TranslatedBadge("Clube do centenário", "Você registrou 100 treinos", "Registre 100 treinos")
                "social_butterfly" -> TranslatedBadge("Borboleta social", "Você adicionou 10 amigos", "Adicione 10 amigos")
                "helping_hand" -> TranslatedBadge("Mão solidária", "Você comentou em 10 publicações", "Comente em 10 publicações")
                "1000kg_club" -> TranslatedBadge("Clube dos 1000kg", "Você levantou 1000kg em uma sessão", "Levante 1000kg em uma sessão")
                "challenge_winner" -> TranslatedBadge("Vencedor do desafio", "Venceste o desafio da semana", "Vence o desafio da semana")
                else -> TranslatedBadge(badgeKey, "", "")
            }
            "pl" -> when (badgeKey) {
                "first_workout" -> TranslatedBadge("Pierwszy trening", "Ukończyłeś pierwszy trening", "Ukończ swój pierwszy trening")
                "7day_streak" -> TranslatedBadge("Seria 7 dni", "Trenowałeś 7 dni z rzędu", "Trenuj 7 dni z rzędu")
                "30day_streak" -> TranslatedBadge("Seria 30 dni", "Trenowałeś 30 dni z rzędu", "Trenuj 30 dni z rzędu")
                "pr_machine" -> TranslatedBadge("Maszyna do rekordów", "Ustanowiłeś 10 rekordów osobistych", "Ustanów 10 rekordów osobistych")
                "century_club" -> TranslatedBadge("Klub setki", "Zarejestrowałeś 100 treningów", "Zarejestruj 100 treningów")
                "social_butterfly" -> TranslatedBadge("Towarzyski motyl", "Dodałeś 10 znajomych", "Dodaj 10 znajomych")
                "helping_hand" -> TranslatedBadge("Pomocna dłoń", "Skomentowałeś 10 postów", "Skomentuj 10 postów")
                "1000kg_club" -> TranslatedBadge("Klub 1000kg", "Podniosłeś 1000kg w jednej sesji", "Podnieś 1000kg w jednej sesji")
                "challenge_winner" -> TranslatedBadge("Zwycięzca wyzwania", "Wygrałeś tygodniowe wyzwanie", "Wygraj tygodniowe wyzwanie")
                else -> TranslatedBadge(badgeKey, "", "")
            }
            else -> when (badgeKey) {
                "first_workout" -> TranslatedBadge("First Workout", "Completed your first workout", "Log your first workout")
                "7day_streak" -> TranslatedBadge("7-Day Streak", "Trained 7 days in a row", "Train 7 days in a row")
                "30day_streak" -> TranslatedBadge("30-Day Streak", "Trained 30 days in a row", "Train 30 days in a row")
                "pr_machine" -> TranslatedBadge("PR Machine", "Set 10 personal records", "Set 10 personal records")
                "century_club" -> TranslatedBadge("Century Club", "Logged 100 workouts", "Log 100 workouts")
                "social_butterfly" -> TranslatedBadge("Social Butterfly", "Added 10 friends", "Add 10 friends")
                "helping_hand" -> TranslatedBadge("Helping Hand", "Commented on 10 posts", "Comment on 10 posts")
                "1000kg_club" -> TranslatedBadge("1000kg Club", "Lifted 1000kg total in one session", "Lift 1000kg total in one session")
                "challenge_winner" -> TranslatedBadge("Challenge Winner", "Won the weekly challenge", "Win the weekly challenge")
                else -> TranslatedBadge(badgeKey, "", "")
            }
        }
    }
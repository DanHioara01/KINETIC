package com.example.kinetic

/**
 * Translates the Romanian-source tips (TipsBank) into the app's supported languages.
 * Romanian is the source language of the tip bank, so "ro" returns the text as-is.
 */
object TipsTranslator {
    fun translateTip(tipText: String, lang: String): String {
        val language = lang.lowercase()
        if (language == "ro" || language.startsWith("ro")) return tipText
        // Normalize regional variants (e.g. "en-US", "pt-BR") to the base code.
        val baseLang = language.substringBefore("-")
        val translationsMap = when (baseLang) {
            "en" -> enTranslations
            "ru" -> ruTranslations
            else -> emptyMap()
        }
        return translationsMap[tipText] ?: tipText
    }

    // ── English ──────────────────────────────────────────────────────────
    private val enTranslations = mapOf(
        // tired
        "Azi te simți obosit — obiectivul e doar să bifezi antrenamentul, nu să bați recorduri. O sesiune scurtă și controlată e suficientă pentru menținere." to
            "You feel tired today — the goal is just to check off the workout, not to break records. A short, controlled session is enough for maintenance.",
        "Scopul de azi: menține ritmul obișnuit fără să forțezi. Chiar și 60% din intensitatea normală contează pentru menținere pe termen lung." to
            "Today's goal: keep your usual pace without forcing it. Even 60% of normal intensity counts for long-term maintenance.",
        "Redu greutățile cu 10-15% față de sesiunile normale și concentrează-te pe execuția corectă, nu pe cifre." to
            "Cut weights by 10-15% from normal sessions and focus on proper execution, not numbers.",
        "La oboseală musculară, ai nevoie de carbohidrați ușor digerabili înainte de antrenament — o banană sau puțină miere te pot ajuta." to
            "With muscle fatigue, you need easily digestible carbs before training — a banana or a little honey can help.",
        "Dacă oboseala e generală, nu doar musculară, ia în calcul 5-10 minute de mobilitate în loc de antrenament complet, doar ca să rămâi activ." to
            "If the tiredness is general, not just muscular, consider 5-10 minutes of mobility instead of a full workout, just to stay active.",
        "La oboseală, evită să testezi 1RM — riscul de accidentare crește semnificativ când sistemul nervos e obosit." to
            "When tired, avoid testing 1RM — injury risk rises significantly when your nervous system is fatigued.",
        "Cofeina moderată (o cafea cu 30-45 min înainte) poate compensa parțial senzația de oboseală, dacă e devreme în zi." to
            "Moderate caffeine (a coffee 30-45 min before) can partly offset fatigue if it's early in the day.",
        "Oboseala scade forța explozivă mai mult decât rezistența — dacă tot te antrenezi, alege exerciții compuse la intensitate moderată." to
            "Fatigue cuts explosive strength more than endurance — if you train anyway, pick compound exercises at moderate intensity.",
        "O sesiune de forță ratată din cauza oboselii nu strică progresul — corpul tău îți cere recuperare, nu slăbiciune." to
            "A strength session missed due to fatigue doesn't ruin progress — your body is asking for recovery, not weakness.",
        "Chiar și un antrenament „mediocru” azi te ține în ritm. Constanța bate perfecțiunea pe termen lung." to
            "Even an 'average' workout today keeps you on track. Consistency beats perfection in the long run.",
        "Pentru hipertrofie, volumul contează mai mult decât intensitatea maximă — poți păstra numărul de serii, doar redu puțin greutatea." to
            "For hypertrophy, volume matters more than max intensity — keep the number of sets, just lower the weight slightly.",
        "Mușchii cresc în perioadele de recuperare, nu la antrenament. O zi de oboseală e un semnal bun să prioritizezi somnul din nopțile următoare." to
            "Muscles grow during recovery, not during training. A tired day is a good sign to prioritize sleep over the next nights.",
        "Nu e nevoie să fii „on fire” la fiecare sesiune ca să construiești masă musculară — regularitatea contează mai mult decât o singură zi intensă." to
            "You don't need to be 'on fire' every session to build muscle — regularity matters more than one intense day.",
        "Dacă alegi totuși să te antrenezi, oprește-te cu 1-2 repetări înainte de eșec muscular — azi nu e ziua pentru limită." to
            "If you still choose to train, stop 1-2 reps short of muscular failure — today isn't the day for the limit.",
        "Așteaptă-te la o performanță sub medie azi și e ok — notează „sesiune de oboseală” ca să înțelegi tiparul pe termen lung." to
            "Expect below-average performance today and that's fine — log it as a 'fatigue session' to understand the long-term pattern.",
        "Chiar și o plimbare de 20 de minute sau un antrenament ușor ard calorii și te mențin în ritm cu obiectivul de slăbit." to
            "Even a 20-minute walk or a light workout burns calories and keeps you on pace with your weight-loss goal.",
        "Nu forța un antrenament intens azi doar ca să arzi mai multe calorii — o execuție proastă din oboseală crește riscul de accidentare, care te-ar da mult mai mult înapoi." to
            "Don't force an intense workout today just to burn more calories — poor execution from fatigue raises injury risk and would set you back much further.",
        "Pentru slăbit, un antrenament ușor plus o alimentație controlată bat un antrenament intens urmat de mâncat excesiv din epuizare." to
            "For weight loss, a light workout plus controlled eating beats an intense workout followed by overeating from exhaustion.",
        "Obiectivul de azi: mișcare, nu ardere maximă. Un cardio ușor sau un circuit cu greutăți mici păstrează deficitul caloric fără să te epuizeze și mai tare." to
            "Today's goal: movement, not maximum burn. Light cardio or a low-weight circuit keeps the calorie deficit without draining you further.",
        "Alege exerciții cu impact redus (mers, bandă, bicicletă) când ești obosit, ca să protejezi articulațiile și să te recuperezi mai repede." to
            "Pick low-impact exercises (walking, band, bike) when tired to protect your joints and recover faster.",
        // exhausted
        "Bea un pahar mare cu apă — oboseala este adesea un semn de deshidratare ușoară." to
            "Drink a large glass of water — fatigue is often a sign of mild dehydration.",
        "Ia o zi de recuperare activă în loc de un antrenament intens — o plimbare ușoară ajută corpul să se refacă." to
            "Take an active recovery day instead of an intense workout — a light walk helps your body recover.",
        "Culcă-te cu 30 de minute mai devreme în seara asta și menține un program de somn constant." to
            "Go to bed 30 minutes earlier tonight and keep a consistent sleep schedule.",
        "Ascultă-ți corpul — dacă oboseala persistă mai multe zile, este un semnal să reduci intensitatea antrenamentelor." to
            "Listen to your body — if fatigue persists for several days, it's a signal to reduce training intensity.",
        "Fă un pui de somn scurt, de 10-20 de minute, dacă ai posibilitatea — refresh rapid fără a afecta somnul de noapte." to
            "Take a short 10–20 minute nap if you can — a quick refresh without hurting your night sleep.",
        "Verifică-ți aportul de proteine — un deficit poate încetini recuperarea musculară și crește oboseala." to
            "Check your protein intake — a deficit can slow muscle recovery and increase fatigue.",
        "Ia o pauză de la cafeină după-amiaza — poate afecta calitatea somnului chiar dacă adormi ușor." to
            "Skip caffeine in the afternoon — it can affect sleep quality even if you fall asleep easily.",
        "Ia în calcul o săptămână de deload — reduce volumul antrenamentelor cu 40-50% pentru a permite refacerea." to
            "Consider a deload week — reduce your training volume by 40–50% to allow full recovery.",
        "Fă câteva minute de respirație profundă — activează sistemul nervos parasimpatic și reduce stresul." to
            "Do a few minutes of deep breathing — it activates the parasympathetic nervous system and lowers stress.",
        "Verifică nivelul de magneziu și fier — deficiențele lor sunt cauze frecvente ale oboselii cronice." to
            "Check your magnesium and iron levels — deficiencies in these are common causes of chronic fatigue.",
        "Petrece 10-15 minute afară, la lumina naturală — ajută la reglarea ritmului circadian." to
            "Spend 10–15 minutes outside in natural light — it helps regulate your circadian rhythm.",
        "Evită ecranele cu cel puțin 30 de minute înainte de culcare — lumina albastră perturbă producția de melatonină." to
            "Avoid screens for at least 30 minutes before bed — blue light disrupts melatonin production.",
        "Redu zahărul rafinat — vârfurile de glicemie urmate de scăderi bruște amplifică senzația de oboseală." to
            "Cut back on refined sugar — blood sugar spikes followed by crashes amplify feelings of fatigue.",
        "Fă un stretching ușor de 5-10 minute înainte de culcare — relaxează mușchii tensionați și îmbunătățește somnul." to
            "Do 5–10 minutes of light stretching before bed — it relaxes tense muscles and improves sleep.",
        "Evită supraîncărcarea la sală — creșterea prea rapidă a volumului sau intensității poate duce la epuizare." to
            "Avoid overtraining — increasing volume or intensity too fast can lead to exhaustion.",
        "Planifică mesele astfel încât să incluzi carbohidrați complecși — oferă energie constantă, fără fluctuații bruște." to
            "Plan meals to include complex carbohydrates — they provide steady energy without sudden fluctuations.",
        "Nu sări peste micul dejun — un aport insuficient de energie dimineața poate accentua oboseala pe tot parcursul zilei." to
            "Don't skip breakfast — insufficient morning energy intake can worsen fatigue throughout the day.",
        "Redu consumul de alcool — chiar și cantități mici pot afecta calitatea somnului profund." to
            "Cut back on alcohol — even small amounts can affect deep sleep quality.",
        "Organizează-ți sarcinile pe priorități — oboseala mentală se adaugă la cea fizică și amplifică senzația de epuizare." to
            "Prioritize your tasks — mental fatigue adds to physical fatigue and amplifies exhaustion.",
        "Dacă oboseala extremă persistă peste 2 săptămâni fără o cauză clară, consultă un medic pentru investigații." to
            "If extreme fatigue persists for more than 2 weeks without a clear cause, see a doctor for a check-up.",

        // normal
        "Menține intensitatea obișnuită — obiectivul de menținere nu cere progresie, ci consecvență la același nivel de efort." to
            "Keep your usual intensity — a maintenance goal doesn't need progression, just consistency at the same effort level.",
        "Ține-te de programul planificat fără să adaugi sau să scazi volum: menținerea înseamnă stabilitate, nu experimente." to
            "Stick to the planned program without adding or cutting volume: maintenance means stability, not experiments.",
        "Folosește aceleași greutăți ca săptămâna trecută și verifică dacă execuția rămâne corectă la fiecare repetare." to
            "Use the same weights as last week and check that your form stays correct on every rep.",
        "Un aport caloric egal cu consumul zilnic (nici surplus, nici deficit) susține cel mai bine un obiectiv de menținere." to
            "A calorie intake equal to your daily burn (no surplus, no deficit) best supports a maintenance goal.",
        "Nivelul tău de energie e normal — e momentul ideal să respecți programul exact așa cum e planificat, fără ajustări." to
            "Your energy is normal — it's the ideal moment to follow the program exactly as planned, without adjustments.",
        "Într-o zi cu energie normală, poți testa progresia liniară — adaugă 2.5-5% la exercițiile de bază dacă tehnica rămâne solidă." to
            "On a normal-energy day you can test linear progression — add 2.5-5% to main lifts if your form stays solid.",
        "Proteina distribuită în 3-4 mese pe zi (aprox. 1.6-2g/kg corp) susține adaptările de forță pe termen lung." to
            "Protein spread over 3-4 meals a day (about 1.6-2g/kg bodyweight) supports long-term strength adaptations.",
        "Energie normală înseamnă condiții ideale pentru exercițiile compuse grele (genuflexiuni, îndreptări, împins) — folosește-o." to
            "Normal energy means ideal conditions for heavy compounds (squats, deadlifts, presses) — use it.",
        "Chiar și într-o zi bună, lasă 48h între sesiunile pentru același grup muscular la intensitate mare." to
            "Even on a good day, leave 48h between sessions for the same muscle group at high intensity.",
        "Progresul în forță se vede în săptămâni, nu în sesiuni — o zi normală bine executată e o cărămidă în plus la fundație." to
            "Strength progress shows over weeks, not sessions — a well-executed normal day is one more brick in the foundation.",
        "Cu energie normală, țintește 3-4 serii de 8-12 repetări pe exercițiu — intervalul clasic pentru hipertrofie." to
            "With normal energy, aim for 3-4 sets of 8-12 reps per exercise — the classic hypertrophy range.",
        "Somnul de 7-9 ore și hidratarea constantă contează la fel de mult ca antrenamentul pentru creșterea musculară." to
            "7-9 hours of sleep and steady hydration matter just as much as training for muscle growth.",
        "Fiecare sesiune normală, bine executată, se adaugă la volumul total săptămânal — asta construiește masă musculară pe termen lung." to
            "Every well-executed normal session adds to your weekly total volume — that's what builds muscle long-term.",
        "Într-o zi normală, ultimele 2 repetări din fiecare serie ar trebui să fie greu de dus fără să pierzi tehnica." to
            "On a normal day, the last 2 reps of each set should be hard to complete without losing form.",
        "Notează greutățile și repetările azi — o zi de energie normală e cel mai bun reper pentru a măsura progresul real." to
            "Log your weights and reps today — a normal-energy day is the best benchmark for measuring real progress.",
        "O zi cu energie normală e perfectă pentru a respecta atât antrenamentul cât și planul alimentar fără compromisuri." to
            "A normal-energy day is perfect for following both your training and nutrition plan without compromises.",
        "Adaugă un interval de intensitate mai mare (HIIT scurt sau circuit) azi, cât ai energie constantă pentru asta." to
            "Add a higher-intensity interval (short HIIT or circuit) today while you have steady energy for it.",
        "Deficitul caloric plus antrenament regulat, susținute constant, dau rezultate vizibile în 4-6 săptămâni." to
            "A calorie deficit plus regular training, sustained consistently, shows visible results in 4-6 weeks.",
        "Obiectivul zilei: menține deficitul caloric planificat și finalizează antrenamentul complet, fără scurtături." to
            "Today's goal: keep the planned calorie deficit and finish the full workout with no shortcuts.",
        "Combină antrenamentul cu greutăți cu 15-20 minute de cardio la final pentru a maximiza arderea calorică într-o zi cu energie stabilă." to
            "Combine weight training with 15-20 minutes of cardio at the end to maximize calorie burn on a steady-energy day.",

        // energetic
        "Ai energie în plus — poți folosi surplusul pentru o execuție mai curată, nu neapărat pentru mai multă greutate, dacă scopul rămâne menținerea." to
            "You have extra energy — use the surplus for cleaner form, not necessarily more weight, if the goal stays maintenance.",
        "Chiar dacă te simți energic, ține-te de planul de menținere — nu e nevoie să transformi sesiunea într-un antrenament de progresie." to
            "Even if you feel energetic, stick to the maintenance plan — no need to turn the session into a progression workout.",
        "Folosește energia în plus pentru a lucra tempo-ul controlat (ex: 3 secunde pe faza excentrică) în loc să adaugi greutate." to
            "Use the extra energy for controlled tempo (e.g., 3 seconds on the eccentric) instead of adding weight.",
        "Energia ridicată azi e un semn bun că alimentația din ultimele zile a fost echilibrată — continuă în același ritm." to
            "High energy today is a good sign your nutrition over the past days was balanced — keep the same pace.",
        "Poți canaliza energia extra într-un warm-up mai amplu sau mobilitate suplimentară, păstrând volumul principal neschimbat." to
            "Channel the extra energy into a longer warm-up or extra mobility while keeping the main volume unchanged.",
        "O zi cu energie ridicată e momentul potrivit să testezi un nou maxim (1RM sau 3RM) la un exercițiu de bază, cu încălzire corespunzătoare." to
            "A high-energy day is the right time to test a new max (1RM or 3RM) on a main lift, with a proper warm-up.",
        "Asigură-te că ai mâncat suficienți carbohidrați înainte — energia se traduce în forță reală doar dacă ai glicogen suficient." to
            "Make sure you ate enough carbs beforehand — energy becomes real strength only with sufficient glycogen.",
        "Folosește energia de azi pentru exercițiile cele mai grele din program, lăsând accesoriile mai ușoare pentru altă zi." to
            "Use today's energy for the heaviest lifts in the program, leaving lighter accessories for another day.",
        "Chiar și cu energie mare, respectă timpii de pauză între serii (3-5 min la exercițiile grele) — graba anulează beneficiul." to
            "Even with high energy, respect rest times between sets (3-5 min on heavy lifts) — rushing cancels the benefit.",
        "Zilele cu energie ridicată sunt cele care mută cu adevărat acul forței — profită de val, dar ascultă corpul dacă tehnica se strică." to
            "High-energy days are what really move the strength needle — ride the wave, but listen to your body if form breaks down.",
        "Cu energie mare, poți crește ușor volumul (o serie în plus la exercițiile principale) fără să compromiți recuperarea săptămânii." to
            "With high energy you can slightly increase volume (one extra set on main lifts) without hurting the week's recovery.",
        "Chiar dacă te simți energic, nu sari peste stretching sau mobilitate la final — previi accidentările pe termen lung." to
            "Even if you feel energetic, don't skip stretching or mobility at the end — it prevents long-term injuries.",
        "Energia ridicată de azi transformată în efort susținut e exact tipul de sesiune care aduce progres vizibil peste câteva săptămâni." to
            "Today's high energy turned into sustained effort is exactly the kind of session that brings visible progress in a few weeks.",
        "Împinge seriile principale până aproape de eșec muscular azi — corpul tău are resursele necesare pentru asta." to
            "Push your main sets close to muscular failure today — your body has the resources for it.",
        "E o zi bună să încerci un record personal la repetări sau greutate pe un exercițiu secundar, nu doar la cele de bază." to
            "It's a good day to try a personal record in reps or weight on a secondary exercise, not just the main ones.",
        "Energia de azi e ocazia perfectă să adaugi un antrenament cardio mai intens — arzi mai multe calorii fără să simți efortul la fel de greu." to
            "Today's energy is the perfect chance to add a more intense cardio session — you burn more calories without feeling it as hard.",
        "Crește intensitatea intervalelor (sprinturi mai lungi sau pauze mai scurte) cât timp ai energie din plin." to
            "Raise interval intensity (longer sprints or shorter rests) while you're full of energy.",
        "O sesiune intensă azi, combinată cu masa alimentară controlată, poate crea un deficit caloric mai mare decât o zi obișnuită." to
            "An intense session today plus controlled meals can create a bigger calorie deficit than an ordinary day.",
        "Obiectivul zilei: profită de energie pentru un antrenament complet (forță + cardio) care maximizează arderea calorică." to
            "Today's goal: use the energy for a full workout (strength + cardio) that maximizes calorie burn.",
        "Alternează exerciții cu greutăți și cardio în format de circuit azi — ritmul cardiac rămâne ridicat, iar arderea calorică crește." to
            "Alternate weights and cardio circuit-style today — your heart rate stays high and calorie burn increases."
    )

    // ── Russian ──────────────────────────────────────────────────────────
    private val ruTranslations = mapOf(
        "Azi te simți obosit — obiectivul e doar să bifezi antrenamentul, nu să bați recorduri. O sesiune scurtă și controlată e suficientă pentru menținere." to
            "Сегодня ты чувствуешь усталость — цель просто закрыть тренировку, а не бить рекорды. Короткой и контролируемой сессии достаточно для поддержания формы.",
        "Scopul de azi: menține ritmul obișnuit fără să forțezi. Chiar și 60% din intensitatea normală contează pentru menținere pe termen lung." to
            "Цель на сегодня: сохранить привычный ритм без насилия. Даже 60% от обычной интенсивности имеет значение для долгосрочного поддержания.",
        "Redu greutățile cu 10-15% față de sesiunile normale și concentrează-te pe execuția corectă, nu pe cifre." to
            "Снизь веса на 10-15% от обычных сессий и сосредоточься на правильной технике, а не на цифрах.",
        "La oboseală musculară, ai nevoie de carbohidrați ușor digerabili înainte de antrenament — o banană sau puțină miere te pot ajuta." to
            "При мышечной усталости перед тренировкой нужны легкоусвояемые углеводы — банан или немного мёда помогут.",
        "Dacă oboseala e generală, nu doar musculară, ia în calcul 5-10 minute de mobilitate în loc de antrenament complet, doar ca să rămâi activ." to
            "Если усталость общая, а не только мышечная, рассмотри 5-10 минут подвижности вместо полной тренировки — просто чтобы оставаться активным.",
        "La oboseală, evită să testezi 1RM — riscul de accidentare crește semnificativ când sistemul nervos e obosit." to
            "В усталости избегай теста 1ПМ — риск травмы значительно растёт, когда нервная система утомлена.",
        "Cofeina moderată (o cafea cu 30-45 min înainte) poate compensa parțial senzația de oboseală, dacă e devreme în zi." to
            "Умеренный кофеин (кофе за 30-45 минут) может частично компенсировать усталость, если это начало дня.",
        "Oboseala scade forța explozivă mai mult decât rezistența — dacă tot te antrenezi, alege exerciții compuse la intensitate moderată." to
            "Усталость снижает взрывную силу больше, чем выносливость — если тренируешься, выбирай базовые упражнения умеренной интенсивности.",
        "O sesiune de forță ratată din cauza oboselii nu strică progresul — corpul tău îți cere recuperare, nu slăbiciune." to
            "Пропущенная из-за усталости силовая сессия не ломает прогресс — твоё тело просит восстановления, а не слабости.",
        "Chiar și un antrenament „mediocru” azi te ține în ritm. Constanța bate perfecțiunea pe termen lung." to
            "Даже «средняя» тренировка сегодня удерживает тебя в ритме. Постоянство побеждает совершенство в долгосроке.",
        "Pentru hipertrofie, volumul contează mai mult decât intensitatea maximă — poți păstra numărul de serii, doar redu puțin greutatea." to
            "Для гипертрофии объём важнее максимальной интенсивности — сохрани число подходов, лишь немного снизив вес.",
        "Mușchii cresc în perioadele de recuperare, nu la antrenament. O zi de oboseală e un semnal bun să prioritizezi somnul din nopțile următoare." to
            "Мышцы растут в периоды восстановления, а не на тренировке. Усталый день — хороший сигнал сделать приоритетом сон ближайших ночей.",
        "Nu e nevoie să fii „on fire” la fiecare sesiune ca să construiești masă musculară — regularitatea contează mai mult decât o singură zi intensă." to
            "Не нужно быть «на огне» каждую сессию, чтобы строить мышечную массу — регулярность важнее одного интенсивного дня.",
        "Dacă alegi totuși să te antrenezi, oprește-te cu 1-2 repetări înainte de eșec muscular — azi nu e ziua pentru limită." to
            "Если всё же тренируешься, остановись за 1-2 повтора до мышечного отказа — сегодня не день для предела.",
        "Așteaptă-te la o performanță sub medie azi și e ok — notează „sesiune de oboseală” ca să înțelegi tiparul pe termen lung." to
            "Ожидай сегодня результат ниже среднего — это нормально. Отметь «сессию усталости», чтобы понять долгосрочную картину.",
        "Chiar și o plimbare de 20 de minute sau un antrenament ușor ard calorii și te mențin în ritm cu obiectivul de slăbit." to
            "Даже 20-минутная прогулка или лёгкая тренировка сжигают калории и держат тебя в темпе к цели похудения.",
        "Nu forța un antrenament intens azi doar ca să arzi mai multe calorii — o execuție proastă din oboseală crește riscul de accidentare, care te-ar da mult mai mult înapoi." to
            "Не форсируй интенсивную тренировку сегодня только ради лишних калорий — плохая техника из-за усталости повышает риск травмы, которая отбросит тебя намного дальше.",
        "Pentru slăbit, un antrenament ușor plus o alimentație controlată bat un antrenament intens urmat de mâncat excesiv din epuizare." to
            "Для похудения лёгкая тренировка плюс контролируемое питание лучше, чем интенсивная тренировка с последующим перееданием от истощения.",
        "Obiectivul de azi: mișcare, nu ardere maximă. Un cardio ușor sau un circuit cu greutăți mici păstrează deficitul caloric fără să te epuizeze și mai tare." to
            "Цель на сегодня: движение, а не максимальное сжигание. Лёгкое кардио или круг с малыми весами сохраняет дефицит калорий, не истощая тебя ещё больше.",
        "Alege exerciții cu impact redus (mers, bandă, bicicletă) când ești obosit, ca să protejezi articulațiile și să te recuperezi mai repede." to
            "Выбирай упражнения с низкой нагрузкой (ходьба, резинка, велосипед), когда устал, чтобы беречь суставы и быстрее восстанавливаться.",

        // exhausted
        "Bea un pahar mare cu apă — oboseala este adesea un semn de deshidratare ușoară." to
            "Выпей большой стакан воды — усталость часто является признаком лёгкого обезвоживания.",
        "Ia o zi de recuperare activă în loc de un antrenament intens — o plimbare ușoară ajută corpul să se refacă." to
            "Устрой день активного восстановления вместо интенсивной тренировки — лёгкая прогулка поможет телу восстановиться.",
        "Culcă-te cu 30 de minute mai devreme în seara asta și menține un program de somn constant." to
            "Ложись спать сегодня на 30 минут раньше и придерживайся постоянного графика сна.",
        "Ascultă-ți corpul — dacă oboseala persistă mai multe zile, este un semnal să reduci intensitatea antrenamentelor." to
            "Прислушивайся к своему телу — если усталость сохраняется несколько дней, это сигнал снизить интенсивность тренировок.",
        "Fă un pui de somn scurt, de 10-20 de minute, dacă ai posibilitatea — refresh rapid fără a afecta somnul de noapte." to
            "Если есть возможность, вздремни 10–20 минут — быстрое восстановление без вреда для ночного сна.",
        "Verifică-ți aportul de proteine — un deficit poate încetini recuperarea musculară și crește oboseala." to
            "Проверь потребление белка — его нехватка может замедлить восстановление мышц и усилить усталость.",
        "Ia o pauză de la cafeină după-amiaza — poate afecta calitatea somnului chiar dacă adormi ușor." to
            "Откажись от кофеина во второй половине дня — он может снизить качество сна, даже если ты легко засыпаешь.",
        "Ia în calcul o săptămână de deload — reduce volumul antrenamentelor cu 40-50% pentru a permite refacerea." to
            "Рассмотри разгрузочную неделю — снизь объём тренировок на 40–50%, чтобы дать телу полностью восстановиться.",
        "Fă câteva minute de respirație profundă — activează sistemul nervos parasimpatic și reduce stresul." to
            "Уделите несколько минут глубокому дыханию — это активирует парасимпатическую нервную систему и снижает стресс.",
        "Verifică nivelul de magneziu și fier — deficiențele lor sunt cauze frecvente ale oboselii cronice." to
            "Проверь уровень магния и железа — их дефицит часто становится причиной хронической усталости.",
        "Petrece 10-15 minute afară, la lumina naturală — ajută la reglarea ritmului circadian." to
            "Проведи 10–15 минут на улице при естественном свете — это помогает регулировать циркадный ритм.",
        "Evită ecranele cu cel puțin 30 de minute înainte de culcare — lumina albastră perturbă producția de melatonină." to
            "Избегай экранов минимум за 30 минут до сна — синий свет нарушает выработку мелатонина.",
        "Redu zahărul rafinat — vârfurile de glicemie urmate de scăderi bruște amplifică senzația de oboseală." to
            "Сократи потребление рафинированного сахара — резкие скачки сахара в крови усиливают чувство усталости.",
        "Fă un stretching ușor de 5-10 minute înainte de culcare — relaxează mușchii tensionați și îmbunătățește somnul." to
            "Сделай лёгкую растяжку на 5–10 минут перед сном — она расслабляет напряжённые мышцы и улучшает сон.",
        "Evită supraîncărcarea la sală — creșterea prea rapidă a volumului sau intensității poate duce la epuizare." to
            "Избегай перетренированности — слишком быстрое увеличение объёма или интенсивности может привести к истощению.",
        "Planifică mesele astfel încât să incluzi carbohidrați complecși — oferă energie constantă, fără fluctuații bruște." to
            "Планируй приёмы пищи так, чтобы включать сложные углеводы — они дают стабильную энергию без резких колебаний.",
        "Nu sări peste micul dejun — un aport insuficient de energie dimineața poate accentua oboseala pe tot parcursul zilei." to
            "Не пропускай завтрак — недостаточное поступление энергии утром может усилить усталость в течение дня.",
        "Redu consumul de alcool — chiar și cantități mici pot afecta calitatea somnului profund." to
            "Сократи потребление алкоголя — даже небольшие количества могут ухудшить качество глубокого сна.",
        "Organizează-ți sarcinile pe priorități — oboseala mentală se adaugă la cea fizică și amplifică senzația de epuizare." to
            "Расставь приоритеты в задачах — умственная усталость складывается с физической и усиливает истощение.",
        "Dacă oboseala extremă persistă peste 2 săptămâni fără o cauză clară, consultă un medic pentru investigații." to
            "Если сильная усталость сохраняется более 2 недель без явной причины, обратись к врачу для обследования.",

        // normal
        "Menține intensitatea obișnuită — obiectivul de menținere nu cere progresie, ci consecvență la același nivel de efort." to
            "Сохраняй привычную интенсивность — цель поддержания требует не прогрессии, а постоянства на том же уровне усилий.",
        "Ține-te de programul planificat fără să adaugi sau să scazi volum: menținerea înseamnă stabilitate, nu experimente." to
            "Придерживайся плана, не добавляя и не убирая объём: поддержание — это стабильность, а не эксперименты.",
        "Folosește aceleași greutăți ca săptămâna trecută și verifică dacă execuția rămâne corectă la fiecare repetare." to
            "Используй те же веса, что на прошлой неделе, и проверяй, что техника остаётся правильной в каждом повторе.",
        "Un aport caloric egal cu consumul zilnic (nici surplus, nici deficit) susține cel mai bine un obiectiv de menținere." to
            "Калорийность, равная дневному расходу (ни профицит, ни дефицит), лучше всего поддерживает цель поддержания.",
        "Nivelul tău de energie e normal — e momentul ideal să respecți programul exact așa cum e planificat, fără ajustări." to
            "Твой уровень энергии нормальный — идеальный момент выполнить программу точно как запланировано, без корректировок.",
        "Într-o zi cu energie normală, poți testa progresia liniară — adaugă 2.5-5% la exercițiile de bază dacă tehnica rămâne solidă." to
            "В день с нормальной энергией можно протестировать линейную прогрессию — добавь 2.5-5% к базовым упражнениям, если техника остаётся стабильной.",
        "Proteina distribuită în 3-4 mese pe zi (aprox. 1.6-2g/kg corp) susține adaptările de forță pe termen lung." to
            "Белок, распределённый на 3-4 приёма пищи в день (около 1.6-2 г/кг тела), поддерживает долгосрочные силовые адаптации.",
        "Energie normală înseamnă condiții ideale pentru exercițiile compuse grele (genuflexiuni, îndreptări, împins) — folosește-o." to
            "Нормальная энергия — идеальные условия для тяжёлых базовых упражнений (приседания, тяги, жимы) — используй её.",
        "Chiar și într-o zi bună, lasă 48h între sesiunile pentru același grup muscular la intensitate mare." to
            "Даже в хороший день оставляй 48 часов между сессиями на одну группу мышц при высокой интенсивности.",
        "Progresul în forță se vede în săptămâni, nu în sesiuni — o zi normală bine executată e o cărămidă în plus la fundație." to
            "Силовой прогресс виден за недели, а не за сессии — хорошо выполненный обычный день это ещё один кирпич в фундаменте.",
        "Cu energie normală, țintește 3-4 serii de 8-12 repetări pe exercițiu — intervalul clasic pentru hipertrofie." to
            "С нормальной энергией стремись к 3-4 подходам по 8-12 повторов на упражнение — классический диапазон гипертрофии.",
        "Somnul de 7-9 ore și hidratarea constantă contează la fel de mult ca antrenamentul pentru creșterea musculară." to
            "Сон 7-9 часов и постоянная гидратация важны для роста мышц не меньше, чем тренировка.",
        "Fiecare sesiune normală, bine executată, se adaugă la volumul total săptămânal — asta construiește masă musculară pe termen lung." to
            "Каждая хорошо выполненная обычная сессия добавляет к недельному объёму — именно это строит мышечную массу в долгосроке.",
        "Într-o zi normală, ultimele 2 repetări din fiecare serie ar trebui să fie greu de dus fără să pierzi tehnica." to
            "В обычный день последние 2 повтора каждого подхода должны даваться тяжело, но без потери техники.",
        "Notează greutățile și repetările azi — o zi de energie normală e cel mai bun reper pentru a măsura progresul real." to
            "Запиши сегодня веса и повторы — день с нормальной энергией лучший ориентир для измерения реального прогресса.",
        "O zi cu energie normală e perfectă pentru a respecta atât antrenamentul cât și planul alimentar fără compromisuri." to
            "День с нормальной энергией идеален, чтобы соблюдать и тренировку, и план питания без компромиссов.",
        "Adaugă un interval de intensitate mai mare (HIIT scurt sau circuit) azi, cât ai energie constantă pentru asta." to
            "Добавь сегодня интервал повышенной интенсивности (короткое HIIT или круг), пока у тебя есть стабильная энергия для этого.",
        "Deficitul caloric plus antrenament regulat, susținute constant, dau rezultate vizibile în 4-6 săptămâni." to
            "Дефицит калорий плюс регулярные тренировки при постоянстве дают видимые результаты за 4-6 недель.",
        "Obiectivul zilei: menține deficitul caloric planificat și finalizează antrenamentul complet, fără scurtături." to
            "Цель дня: сохранить запланированный дефицит калорий и завершить полную тренировку без сокращений.",
        "Combină antrenamentul cu greutăți cu 15-20 minute de cardio la final pentru a maximiza arderea calorică într-o zi cu energie stabilă." to
            "Сочетай силовую с 15-20 минутами кардио в конце, чтобы максимизировать сжигание калорий в день со стабильной энергией.",

        "Ai energie în plus — poți folosi surplusul pentru o execuție mai curată, nu neapărat pentru mai multă greutate, dacă scopul rămâne menținerea." to
            "У тебя есть лишняя энергия — используй избыток для более чистой техники, а не обязательно для большего веса, если цель — поддержание.",
        "Chiar dacă te simți energic, ține-te de planul de menținere — nu e nevoie să transformi sesiunea într-un antrenament de progresie." to
            "Даже если чувствуешь прилив сил, держись плана поддержания — не нужно превращать сессию в прогрессирующую тренировку.",
        "Folosește energia în plus pentru a lucra tempo-ul controlat (ex: 3 secunde pe faza excentrică) în loc să adaugi greutate." to
            "Используй лишнюю энергию для контролируемого темпа (например, 3 секунды на эксцентрическую фазу) вместо добавления веса.",
        "Energia ridicată azi e un semn bun că alimentația din ultimele zile a fost echilibrată — continuă în același ritm." to
            "Высокая энергия сегодня — хороший знак, что питание последних дней было сбалансированным — продолжай в том же темпе.",
        "Poți canaliza energia extra într-un warm-up mai amplu sau mobilitate suplimentară, păstrând volumul principal neschimbat." to
            "Направь лишнюю энергию в более долгую разминку или дополнительную мобильность, оставив основной объём без изменений.",
        "O zi cu energie ridicată e momentul potrivit să testezi un nou maxim (1RM sau 3RM) la un exercițiu de bază, cu încălzire corespunzătoare." to
            "День с высокой энергией — подходящий момент протестировать новый максимум (1ПМ или 3ПМ) в базовом упражнении с правильной разминкой.",
        "Asigură-te că ai mâncat suficienți carbohidrați înainte — energia se traduce în forță reală doar dacă ai glicogen suficient." to
            "Убедись, что съел достаточно углеводов — энергия превращается в реальную силу только при достаточном гликогене.",
        "Folosește energia de azi pentru exercițiile cele mai grele din program, lăsând accesoriile mai ușoare pentru altă zi." to
            "Используй сегодняшнюю энергию на самые тяжёлые упражнения программы, оставив лёгкие вспомогательные на другой день.",
        "Chiar și cu energie mare, respectă timpii de pauză între serii (3-5 min la exercițiile grele) — graba anulează beneficiul." to
            "Даже с большой энергией соблюдай паузы между подходами (3-5 минут на тяжёлых упражнениях) — спешка отменяет пользу.",
        "Zilele cu energie ridicată sunt cele care mută cu adevărat acul forței — profită de val, dar ascultă corpul dacă tehnica se strică." to
            "Дни с высокой энергией по-настоящему двигают стрелку силы — лови волну, но слушай тело, если техника рушится.",
        "Cu energie mare, poți crește ușor volumul (o serie în plus la exercițiile principale) fără să compromiți recuperarea săptămânii." to
            "С большой энергией можно слегка увеличить объём (один лишний подход на основных упражнениях), не подрывая восстановление недели.",
        "Chiar dacă te simți energic, nu sari peste stretching sau mobilitate la final — previi accidentările pe termen lung." to
            "Даже при приливе сил не пропускай стретчинг или мобильность в конце — это предотвращает травмы в долгосроке.",
        "Energia ridicată de azi transformată în efort susținut e exact tipul de sesiune care aduce progres vizibil peste câteva săptămâni." to
            "Сегодняшняя высокая энергия, превращённая в устойчивое усилие, — именно та сессия, которая даёт видимый прогресс через несколько недель.",
        "Împinge seriile principale până aproape de eșec muscular azi — corpul tău are resursele necesare pentru asta." to
            "Доведи сегодня основные подходы почти до мышечного отказа — у твоего тела есть ресурсы для этого.",
        "E o zi bună să încerci un record personal la repetări sau greutate pe un exercițiu secundar, nu doar la cele de bază." to
            "Хороший день попробовать личный рекорд в повторах или весе на вспомогательном упражнении, а не только на базовых.",
        "Energia de azi e ocazia perfectă să adaugi un antrenament cardio mai intens — arzi mai multe calorii fără să simți efortul la fel de greu." to
            "Сегодняшняя энергия — отличный повод добавить более интенсивное кардио — сжигаешь больше калорий, не чувствуя усилие так тяжело.",
        "Crește intensitatea intervalelor (sprinturi mai lungi sau pauze mai scurte) cât timp ai energie din plin." to
            "Повысь интенсивность интервалов (более длинные спринты или более короткие паузы), пока энергии полный запас.",
        "O sesiune intensă azi, combinată cu masa alimentară controlată, poate crea un deficit caloric mai mare decât o zi obișnuită." to
            "Интенсивная сессия сегодня плюс контролируемое питание могут создать больший дефицит калорий, чем обычный день.",
        "Obiectivul zilei: profită de energie pentru un antrenament complet (forță + cardio) care maximizează arderea calorică." to
            "Цель дня: используй энергию для полной тренировки (сила + кардио), максимизирующей сжигание калорий.",
        "Alternează exerciții cu greutăți și cardio în format de circuit azi — ritmul cardiac rămâne ridicat, iar arderea calorică crește." to
            "Чередуй сегодня упражнения с весами и кардио в формате круга — сердечный ритм остаётся высоким, а сжигание калорий растёт."
    )
}

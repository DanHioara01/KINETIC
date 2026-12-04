package com.example.kinetic

/**
 * Traducerea pasilor de executie din ExerciseSeedData (sursa in engleza).
 * Cheia este "<seedId>#<indexPas>"; array-ul are 2 traduceri
 * (ordinea: ro, ru).
 */
object ExerciseInstructionTranslations {
    val STEPS: Map<String, Array<String>> = mapOf(
        // ── barbell_bench_press ──
        "barbell_bench_press#0" to arrayOf("Întinde-te pe bancă cu ochii sub bară și tălpile fixate pe sol.", "Лягте на скамью так, чтобы глаза были под грифом, а ступни стояли на полу."),
        "barbell_bench_press#1" to arrayOf("Prinde bara puțin mai lat decât umerii și apropie omoplații.", "Возьмитесь чуть шире плеч и сведите лопатки вместе."),
        "barbell_bench_press#2" to arrayOf("Coboară bara la mijlocul pieptului, cu coatele la circa 45 de grade.", "Опускайте гриф к середине груди, локти под углом около 45 градусов."),
        "barbell_bench_press#3" to arrayOf("Împinge înapoi până la blocaj, fără să ridici umerii.", "Выжмите вверх до локаута, не пожимая плечами."),
        // ── push_up ──
        "push_up#0" to arrayOf("Așază palmele puțin mai lat decât umerii, corpul în linie dreaptă.", "Поставьте ладони чуть шире плеч, тело — в одну прямую линию."),
        "push_up#1" to arrayOf("Coboară până când pieptul e la un pumn de sol, coatele la 45 de grade.", "Опускайтесь, пока грудь не окажется на кулак выше пола, локти под 45 градусов."),
        "push_up#2" to arrayOf("Încordează abdomenul și fesierii ca șoldurile să nu cadă.", "Держите пресс и ягодицы в напряжении, чтобы таз не провисал."),
        "push_up#3" to arrayOf("Împinge înapoi până la brațe complet întinse.", "Отожмитесь вверх до полного выпрямления рук."),
        // ── dumbbell_fly ──
        "dumbbell_fly#0" to arrayOf("Întinde-te pe banca plată cu ganterele deasupra pieptului, coatele ușor flexate.", "Лягте на прямую скамью, держа гантели над грудью со слегка согнутыми локтями."),
        "dumbbell_fly#1" to arrayOf("Deschide brațele larg până când coatele ajung la nivelul trunchiului.", "Разведите руки широко, пока локти не окажутся на уровне корпуса."),
        "dumbbell_fly#2" to arrayOf("Simte întinderea pieptului, apoi apropie ganterele în arc de cerc.", "Почувствуйте растяжение груди, затем сведите гантели по дуге."),
        "dumbbell_fly#3" to arrayOf("Ține încheieturile fixe și coboară lent.", "Держите запястья жёстко, опускайте медленно."),
        // ── chest_dip ──
        "chest_dip#0" to arrayOf("Sprijină-te pe paralele și apleacă trunchiul înainte circa 30 de grade.", "Упритесь в брусья и наклоните корпус вперёд примерно на 30 градусов."),
        "chest_dip#1" to arrayOf("Coboară până la circa 90 de grade la coate, păstrând aplecarea.", "Опускайтесь, пока локти не согнутся примерно до 90 градусов, сохраняя наклон."),
        "chest_dip#2" to arrayOf("Ține umerii jos, departe de urechi, toată seria.", "Держите плечи опущенными, вдали от ушей, всю серию."),
        "chest_dip#3" to arrayOf("Împinge înapoi fără să blochezi tare coatele.", "Отожмитесь вверх, не разгибая локти до жёсткого локаута."),
        // ── pull_up ──
        "pull_up#0" to arrayOf("Prinde bara cu palmele spre exterior, puțin mai lat decât umerii.", "Возьмитесь за перекладину ладонями от себя, чуть шире плеч."),
        "pull_up#1" to arrayOf("Pornește din atârnare completă, cu umerii activi, nu prăbușiți.", "Начинайте из полного виса с активными плечами, не сутулясь."),
        "pull_up#2" to arrayOf("Trage coatele în jos și înapoi până bărbia trece de bară.", "Тяните локти вниз и назад, пока подбородок не окажется выше перекладины."),
        "pull_up#3" to arrayOf("Coboară controlat până la atârnarea completă.", "Опуститесь под контролем в полный вис."),
        // ── barbell_row ──
        "barbell_row#0" to arrayOf("Înclină-te din șolduri până la circa 45 de grade, genunchii moi.", "Наклонитесь в тазобедренных суставах примерно до 45 градусов, колени мягкие."),
        "barbell_row#1" to arrayOf("Prinde bara chiar în afara genunchilor, cu spatele drept.", "Возьмитесь за гриф чуть шире колен, спина прямая."),
        "barbell_row#2" to arrayOf("Trage bara spre coastele de jos, împingând coatele înapoi.", "Тяните гриф к нижним рёбрам, уводя локти назад."),
        "barbell_row#3" to arrayOf("Coboară până la brațe întinse, fără să rotunjești coloana.", "Опускайте, пока руки не выпрямятся, не скругляя спину."),
        // ── straight_arm_pulldown ──
        "straight_arm_pulldown#0" to arrayOf("Stai cu fața la aparat și prinde bara la lățimea umerilor, brațele întinse.", "Встаньте лицом к тренажёру, возьмитесь за рукоять на ширине плеч прямыми руками."),
        "straight_arm_pulldown#1" to arrayOf("Încordează abdomenul și ține brațele blocate, coatele ușor moi.", "Напрягите пресс, руки зафиксированы со слегка мягкими локтями."),
        "straight_arm_pulldown#2" to arrayOf("Trage bara spre coapse folosind doar dorsalii.", "Опускайте рукоять к бёдрам только за счёт широчайших."),
        "straight_arm_pulldown#3" to arrayOf("Lasă bara să urce controlat până brațele ajung la cap.", "Отпускайте рукоять под контролем, пока руки не окажутся у головы."),
        // ── band_pull_apart ──
        "band_pull_apart#0" to arrayOf("Ține banda la înălțimea umerilor, brațele întinse, palmele în jos.", "Держите эспандер на высоте плеч прямыми руками ладонями вниз."),
        "band_pull_apart#1" to arrayOf("Deschide banda până atinge pieptul, strângând omoplații.", "Разведите эспандер, пока он не коснётся груди, сводя лопатки."),
        "band_pull_apart#2" to arrayOf("Pauză scurtă la capătul mișcării.", "Короткая пауза в крайней точке."),
        "band_pull_apart#3" to arrayOf("Revino lent, fără să lași banda să scape înapoi.", "Вернитесь медленно, не давая эспандеру резко сжаться."),
        // ── deadlift ──
        "deadlift#0" to arrayOf("Stai cu mijlocul tălpii sub bară, picioarele la lățimea șoldurilor.", "Встаньте так, чтобы середина стопы была под грифом, ноги на ширине таза."),
        "deadlift#1" to arrayOf("Apleacă-te și prinde chiar în afara picioarelor, cu spatele drept.", "Наклонитесь и возьмитесь чуть шире ног с прямой спиной."),
        "deadlift#2" to arrayOf("Întinde bara, apoi împinge podeaua ca să te ridici.", "Выберите слабину грифа, затем оттолкните пол, чтобы встать."),
        "deadlift#3" to arrayOf("Blochează cu șolduri și genunchi odată, apoi coboară controlat.", "Выпрямитесь бёдрами и коленями одновременно, затем опустите под контролем."),
        // ── back_extension ──
        "back_extension#0" to arrayOf("Reglează perna băncii chiar sub șolduri.", "Установите валик тренажёра чуть ниже бёдер."),
        "back_extension#1" to arrayOf("Încrucișează brațele și coboară trunchiul până simți femuralii.", "Скрестите руки и опускайте корпус, пока не почувствуете растяжение бёдер сзади."),
        "back_extension#2" to arrayOf("Întinde șoldurile până corpul formează o linie dreaptă.", "Разогните бёдра, пока тело не образует прямую линию."),
        "back_extension#3" to arrayOf("Pauză sus, fără să treci de poziția neutră.", "Пауза вверху, не отклоняясь дальше нейтрали."),
        // ── overhead_press ──
        "overhead_press#0" to arrayOf("Ține bara la clavicule, cu coatele puțin în fața barei.", "Держите гриф у ключиц, локти чуть впереди грифа."),
        "overhead_press#1" to arrayOf("Încordează fesierii și trunchiul, cu coastele în jos.", "Напрягите ягодицы и пресс, рёбра опущены вниз."),
        "overhead_press#2" to arrayOf("Împinge bara drept în sus, retrăgând capul din traiectorie.", "Выжмите гриф строго вверх, убрав голову с траектории."),
        "overhead_press#3" to arrayOf("Blochează deasupra capului, cu bara deasupra mijlocului tălpii.", "Выпрямитесь, гриф строго над серединой стопы."),
        // ── pike_push_up ──
        "pike_push_up#0" to arrayOf("Din poziția de flotare, apropie picioarele și ridică șoldurile în V.", "Из упора лёжа подшагните ногами и поднимите таз буквой V."),
        "pike_push_up#1" to arrayOf("Ține spatele drept și capul între brațe.", "Держите спину ровно, голова между руками."),
        "pike_push_up#2" to arrayOf("Îndoaie coatele și coboară creștetul spre sol.", "Согните локти, опуская макушку к полу."),
        "pike_push_up#3" to arrayOf("Împinge înapoi până la blocarea brațelor.", "Отожмитесь вверх до выпрямления рук."),
        // ── lateral_raise ──
        "lateral_raise#0" to arrayOf("Stai drept cu ganterele pe lângă corp, coatele ușor flexate.", "Встаньте прямо, гантели вдоль тела, локти слегка согнуты."),
        "lateral_raise#1" to arrayOf("Ridică brațele lateral până la înălțimea umerilor, în arc larg.", "Поднимайте руки в стороны до высоты плеч по широкой дуге."),
        "lateral_raise#2" to arrayOf("Condu cu coatele și ține încheieturile neutre.", "Ведите локтями, запястья нейтральны."),
        "lateral_raise#3" to arrayOf("Coboară lent la poziția de start.", "Медленно опустите в исходное положение."),
        // ── face_pull ──
        "face_pull#0" to arrayOf("Pune coarda la înălțimea pieptului superior și prinde cu palmele față în față.", "Установите канат на высоте верхней части груди, хват ладонями друг к другу."),
        "face_pull#1" to arrayOf("Trage coarda spre frunte, cu coatele sus și larg.", "Тяните канат ко лбу, локти высоко и широко."),
        "face_pull#2" to arrayOf("Termină cu degetele lângă tâmple și rotește extern.", "Финиш — костяшки у висков с внешней ротацией."),
        "face_pull#3" to arrayOf("Revino controlat, fără să trântești greutățile.", "Вернитесь под контролем, не роняя блок."),
        // ── chin_up ──
        "chin_up#0" to arrayOf("Prinde bara cu palmele spre tine, la lățimea umerilor.", "Возьмитесь за перекладину ладонями к себе на ширине плеч."),
        "chin_up#1" to arrayOf("Atârnă cu umerii activi și abdomenul încordat.", "Висите с активными плечами и напряжённым прессом."),
        "chin_up#2" to arrayOf("Trage coatele în jos până bărbia trece de bară.", "Тяните локти вниз, пока подбородок не пройдёт перекладину."),
        "chin_up#3" to arrayOf("Coboară controlat până la atârnarea completă.", "Опуститесь под контролем в полный вис."),
        // ── dumbbell_curl ──
        "dumbbell_curl#0" to arrayOf("Stai cu ganterele pe lângă corp, palmele înainte.", "Встаньте с гантелями вдоль тела ладонями вперёд."),
        "dumbbell_curl#1" to arrayOf("Flexează ganterele în sus fără să miști coatele.", "Сгибайте руки с гантелями, не двигая локтями."),
        "dumbbell_curl#2" to arrayOf("Strânge sus, cu degetul mic puțin mai sus decât marele.", "Сожмите вверху, мизинец чуть выше большого пальца."),
        "dumbbell_curl#3" to arrayOf("Coboară lent până la brațe complet întinse.", "Медленно опустите до полностью прямых рук."),
        // ── triceps_pushdown ──
        "triceps_pushdown#0" to arrayOf("Pune bara sau coarda la înălțimea pieptului și lipește coatele de coaste.", "Установите рукоять на высоте груди, локти прижаты к рёбрам."),
        "triceps_pushdown#1" to arrayOf("Apasă mânerul în jos până la blocarea brațelor.", "Жмите рукоять вниз до выпрямления рук."),
        "triceps_pushdown#2" to arrayOf("Rotește palmele în jos la capăt și strânge tricepșii.", "Внизу разверните ладони вниз и сожмите трицепсы."),
        "triceps_pushdown#3" to arrayOf("Revino până antebrațele trec de paralel, coatele nemișcate.", "Вернитесь, пока предплечья не пройдут параллель, локти неподвижны."),
        // ── overhead_triceps_extension ──
        "overhead_triceps_extension#0" to arrayOf("Ține o ganteră cu ambele mâini la ceafă, coatele în sus.", "Держите одну гантель обеими руками за головой, локти вверх."),
        "overhead_triceps_extension#1" to arrayOf("Coboară greutatea la ceafă până antebrațul atinge bicepsul.", "Опускайте вес за голову, пока предплечье не коснётся бицепса."),
        "overhead_triceps_extension#2" to arrayOf("Ține coatele strânse și coastele în jos.", "Держите локти узко, рёбра опущены."),
        "overhead_triceps_extension#3" to arrayOf("Întinde brațele înapoi până la blocaj.", "Разогните руки обратно до локаута."),
        // ── bench_dip ──
        "bench_dip#0" to arrayOf("Stai pe marginea băncii și prinde marginea lângă șolduri.", "Сядьте на край скамьи, возьмитесь за край у бёдер."),
        "bench_dip#1" to arrayOf("Glisează șoldurile în față cu picioarele întinse (sau îndoite, mai ușor).", "Сползите тазом вперёд, ноги прямые (или согнуты — легче)."),
        "bench_dip#2" to arrayOf("Îndoaie coatele până brațele superioare ajung paralele cu solul.", "Согните локти, пока плечи не станут параллельны полу."),
        "bench_dip#3" to arrayOf("Împinge înapoi fără să ridici umerii.", "Отожмитесь вверх, не пожимая плечами."),
        // ── dead_hang ──
        "dead_hang#0" to arrayOf("Prinde bara deasupra cu priză la lățimea umerilor.", "Возьмитесь за перекладину хватом сверху на ширине плеч."),
        "dead_hang#1" to arrayOf("Atârnă cu brațele întinse și umerii activi, nu pasivi.", "Висите с прямыми руками и активными плечами, не расслабляясь."),
        "dead_hang#2" to arrayOf("Ține corpul nemișcat și respiră normal.", "Держите тело неподвижно, дышите нормально."),
        "dead_hang#3" to arrayOf("Coboară înainte să cedeze complet priza.", "Слезьте до того, как хват полностью откажет."),
        // ── wrist_curl ──
        "wrist_curl#0" to arrayOf("Stai cu antebrațele pe coapse, încheieturile trecute de genunchi, palmele în sus.", "Сядьте, предплечья на бёдрах, запястья за коленями, ладони вверх."),
        "wrist_curl#1" to arrayOf("Lasă ganterele spre degete, apoi flexează încheieturile în sus.", "Опустите гантели к пальцам, затем согните запястья вверх."),
        "wrist_curl#2" to arrayOf("Strânge sus și coboară controlat.", "Сожмите вверху и опустите под контролем."),
        "wrist_curl#3" to arrayOf("Ține antebrațele lipite tot timpul.", "Держите предплечья прижатыми всё время."),
        // ── farmer_s_walk ──
        "farmer_s_walk#0" to arrayOf("Ridică greutățile din aplecare, nu din genuflexiune.", "Поднимите веса из наклона, а не из приседа."),
        "farmer_s_walk#1" to arrayOf("Mergi drept cu umerii jos și coastele peste șolduri.", "Идите прямо, плечи опущены, рёбра над тазом."),
        "farmer_s_walk#2" to arrayOf("Pași mici și rapizi, fără să balansezi greutățile.", "Короткие быстрые шаги, без раскачивания весов."),
        "farmer_s_walk#3" to arrayOf("Lasă greutățile cu aceeași aplecare dreaptă.", "Опустите веса с тем же прямым наклоном."),
        // ── crunch ──
        "crunch#0" to arrayOf("Întinde-te pe spate cu genunchii îndoiți și mâinile ușor la ceafă.", "Лягте на спину, колени согнуты, руки легко за головой."),
        "crunch#1" to arrayOf("Apasă zona lombară în podea.", "Прижмите поясницу к полу."),
        "crunch#2" to arrayOf("Rulează umerii de pe sol vertebră cu vertebră.", "Скручивайтесь, отрывая плечи от пола позвонок за позвонком."),
        "crunch#3" to arrayOf("Coboară lent fără să tragi de gât.", "Опускайтесь медленно, не тяните шею."),
        // ── plank ──
        "plank#0" to arrayOf("Așază antebrațele sub umeri, corpul în linie dreaptă.", "Поставьте предплечья под плечи, тело в одну линию."),
        "plank#1" to arrayOf("Strânge fesierii și basculează ușor bazinul.", "Сожмите ягодицы и слегка подкрутите таз."),
        "plank#2" to arrayOf("Capul neutru, privirea la podea între mâini.", "Голова нейтрально, взгляд в пол между руками."),
        "plank#3" to arrayOf("Respiră constant până când șoldurile încep să cadă.", "Дышите ровно, пока бёдра не начнут провисать."),
        // ── dumbbell_side_bend ──
        "dumbbell_side_bend#0" to arrayOf("Stai drept cu o ganteră pe lateral, mâna liberă la ceafă.", "Встаньте прямо с гантелью сбоку, свободная рука за головой."),
        "dumbbell_side_bend#1" to arrayOf("Glisează gantera pe picior îndoindu-te doar lateral.", "Опускайте гантель вдоль ноги, наклоняясь строго вбок."),
        "dumbbell_side_bend#2" to arrayOf("Revino drept folosind oblicul de pe partea opusă.", "Вернитесь, работая косой мышцей с противоположной стороны."),
        "dumbbell_side_bend#3" to arrayOf("Umerii suprapuși; fără răsucire sau aplecare înainte.", "Плечи друг над другом; без скручивания и наклона вперёд."),
        // ── cable_woodchop ──
        "cable_woodchop#0" to arrayOf("Pune scripetele sus și prinde mânerul cu ambele mâini.", "Поставьте блок высоко, возьмитесь за рукоять обеими руками."),
        "cable_woodchop#1" to arrayOf("Stai lateral cu picioarele la lățimea umerilor, brațele întinse.", "Встаньте боком, ноги на ширине плеч, руки прямые."),
        "cable_woodchop#2" to arrayOf("Taie în diagonală rotind trunchiul, nu brațele.", "Рубите по диагонали за счёт корпуса, а не рук."),
        "cable_woodchop#3" to arrayOf("Revino lent și opune rezistență pe retur.", "Вернитесь медленно, сопротивляясь на обратном пути."),
        // ── barbell_squat ──
        "barbell_squat#0" to arrayOf("Așază bara pe trapezul superior și prinde-o chiar în afara umerilor.", "Положите гриф на верх трапеций, хват чуть шире плеч."),
        "barbell_squat#1" to arrayOf("Descarcă, fă un pas în spate, picioarele la lățimea umerilor cu vârfurile ușor afară.", "Снимите со стоек, шагните назад: ноги на ширине плеч, носки слегка врозь."),
        "barbell_squat#2" to arrayOf("Încordează-te și stai între șolduri până coapsele trec de paralel.", "Напрягитесь и сядьте между бёдрами, пока бёдра не пройдут параллель."),
        "barbell_squat#3" to arrayOf("Împinge podeaua și termină cu șolduri și genunchi blocate.", "Оттолкните пол и финишируйте с выпрямленными бёдрами и коленями."),
        // ── bodyweight_squat ──
        "bodyweight_squat#0" to arrayOf("Stai cu picioarele la lățimea umerilor, brațele înainte pentru echilibru.", "Встаньте, ноги на ширине плеч, руки вперёд для баланса."),
        "bodyweight_squat#1" to arrayOf("Stai pe spate și în jos până coapsele ajung cel puțin la paralel.", "Садитесь назад и вниз, пока бёдра не дойдут хотя бы до параллели."),
        "bodyweight_squat#2" to arrayOf("Ține călcâiele lipite și pieptul sus.", "Держите пятки прижатыми, грудь вверх."),
        "bodyweight_squat#3" to arrayOf("Ridică-te drept și strânge fesierii sus.", "Встаньте прямо и сожмите ягодицы вверху."),
        // ── dumbbell_lunge ──
        "dumbbell_lunge#0" to arrayOf("Ține ganterele pe lângă corp și stai drept.", "Держите гантели вдоль тела, стойте прямо."),
        "dumbbell_lunge#1" to arrayOf("Fă un pas înainte și coboară până genunchiul din spate e chiar deasupra solului.", "Шагните вперёд и опуститесь, пока заднее колено не окажется чуть выше пола."),
        "dumbbell_lunge#2" to arrayOf("Ține tibia din față cât mai verticală și trunchiul drept.", "Держите переднюю голень почти вертикально, корпус прямо."),
        "dumbbell_lunge#3" to arrayOf("Împinge prin călcâiul din față ca să revii, apoi schimbă piciorul.", "Оттолкнитесь передней пяткой, затем смените ногу."),
        // ── leg_extension ──
        "leg_extension#0" to arrayOf("Stai cu spătarul sub coloană și rola deasupra gleznelor.", "Сядьте, спинка поддерживает позвоночник, валик над лодыжками."),
        "leg_extension#1" to arrayOf("Aliniază axul aparatului cu articulația genunchiului.", "Совместите ось тренажёра с коленным суставом."),
        "leg_extension#2" to arrayOf("Întinde genunchii până picioarele sunt drepte și strânge cvadricepșii.", "Разогните колени до прямых ног и сожмите квадрицепсы."),
        "leg_extension#3" to arrayOf("Coboară lent fără să lași greutățile să atingă.", "Опускайте медленно, не давая блоку коснуться."),
        // ── dumbbell_romanian_deadlift ──
        "dumbbell_romanian_deadlift#0" to arrayOf("Stai cu ganterele în fața coapselor, genunchii ușor îndoiți.", "Встаньте с гантелями перед бёдрами, колени слегка согнуты."),
        "dumbbell_romanian_deadlift#1" to arrayOf("Împinge șoldurile în spate și glisează greutățile pe picioare.", "Отведите бёдра назад, скользя весами вдоль ног."),
        "dumbbell_romanian_deadlift#2" to arrayOf("Oprește-te când simți femuralii, cu spatele drept.", "Стоп, когда почувствуете заднюю поверхность бедра, спина прямая."),
        "dumbbell_romanian_deadlift#3" to arrayOf("Împinge șoldurile înainte ca să te ridici.", "Подайте бёдра вперёд, чтобы встать."),
        // ── lying_leg_curl ──
        "lying_leg_curl#0" to arrayOf("Întinde-te cu fața în jos, cu rola chiar deasupra călcâielor.", "Лягте лицом вниз, валик чуть выше пяток."),
        "lying_leg_curl#1" to arrayOf("Ține șoldurile lipite de pernă.", "Держите бёдра прижатыми к подушке."),
        "lying_leg_curl#2" to arrayOf("Trage călcâiele spre fesieri și strânge sus.", "Подтяните пятки к ягодицам и сожмите вверху."),
        "lying_leg_curl#3" to arrayOf("Coboară lent până la picioare întinse.", "Медленно опустите до прямых ног."),
        // ── nordic_curl ──
        "nordic_curl#0" to arrayOf("Fixează gleznele sub o pernă sau cu un partener, în genunchi drept.", "Зафиксируйте лодыжки под валиком или партнёром, стоя на коленях прямо."),
        "nordic_curl#1" to arrayOf("Ține șoldurile întinse și corpul în linie.", "Держите бёдра разогнутыми, тело в одну линию."),
        "nordic_curl#2" to arrayOf("Coboară spre sol cât mai lent folosind femuralii.", "Опускайтесь к полу как можно медленнее за счёт задней поверхности бедра."),
        "nordic_curl#3" to arrayOf("Sprijină-te în mâini și împinge-te la start.", "Подстрахуйтесь руками и оттолкнитесь в старт."),
        // ── barbell_hip_thrust ──
        "barbell_hip_thrust#0" to arrayOf("Stai pe sol cu partea superioară a spatelui pe bancă și bara pe șolduri.", "Сядьте на пол, верх спины на скамье, гриф на бёдрах."),
        "barbell_hip_thrust#1" to arrayOf("Fixează tălpile la lățimea șoldurilor ca tibiele să fie verticale sus.", "Поставьте стопы на ширину таза, чтобы вверху голени были вертикальны."),
        "barbell_hip_thrust#2" to arrayOf("Împinge prin călcâie până șoldurile și genunchii se aliniază.", "Оттолкнитесь пятками, пока бёдра и колени не выровняются."),
        "barbell_hip_thrust#3" to arrayOf("Strânge tare fesierii, apoi coboară controlat.", "Сильно сожмите ягодицы, затем опуститесь под контролем."),
        // ── glute_bridge ──
        "glute_bridge#0" to arrayOf("Întinde-te pe spate cu genunchii îndoiți și tălpile pe sol, la lățimea șoldurilor.", "Лягте на спину, колени согнуты, стопы на полу на ширине таза."),
        "glute_bridge#1" to arrayOf("Apasă călcâiele și ridică șoldurile până se aliniază genunchii, șoldurile și umerii.", "Упритесь пятками и поднимите бёдра, пока колени, бёдра и плечи не выровняются."),
        "glute_bridge#2" to arrayOf("Strânge fesierii sus o secundă întreagă.", "Сожмите ягодицы вверху на целую секунду."),
        "glute_bridge#3" to arrayOf("Coboară lent fără să te odihnești pe sol.", "Опускайтесь медленно, не отдыхая на полу."),
        // ── banded_lateral_walk ──
        "banded_lateral_walk#0" to arrayOf("Pune banda circulară chiar deasupra genunchilor sau în jurul gleznelor.", "Наденьте мини-петлю чуть выше колен или на лодыжки."),
        "banded_lateral_walk#1" to arrayOf("Lasă-te puțin în genuflexiune și ține vârfurile înainte.", "Слегка присядьте, носки смотрят вперёд."),
        "banded_lateral_walk#2" to arrayOf("Pășește lateral, ținând banda tensionată tot timpul.", "Шагайте вбок, держа эспандер в натяжении всё время."),
        "banded_lateral_walk#3" to arrayOf("Apropie piciorul din spate fără să lași genunchii înăuntru.", "Подставляйте вторую ногу, не давая коленям сходиться внутрь."),
        // ── standing_calf_raise ──
        "standing_calf_raise#0" to arrayOf("Stai sub perne cu vârfurile tălpilor pe platformă.", "Встаньте под валики, подушечки стоп на платформе."),
        "standing_calf_raise#1" to arrayOf("Lasă călcâiele jos pentru întindere completă.", "Опустите пятки для полного растяжения внизу."),
        "standing_calf_raise#2" to arrayOf("Ridică-te cât mai sus pe vârfuri și strânge.", "Поднимитесь как можно выше на носки и сожмите."),
        "standing_calf_raise#3" to arrayOf("Pauză sus, apoi coboară lent.", "Пауза вверху, затем медленно опуститесь."),
        // ── bodyweight_calf_raise ──
        "bodyweight_calf_raise#0" to arrayOf("Stai pe marginea unei trepte cu călcâiele în aer.", "Встаньте на край ступени, пятки свисают."),
        "bodyweight_calf_raise#1" to arrayOf("Coboară călcâiele sub treaptă pentru întindere adâncă.", "Опустите пятки ниже ступени для глубокого растяжения."),
        "bodyweight_calf_raise#2" to arrayOf("Ridică-te pe vârfuri cât poți de sus.", "Поднимитесь на носки как можно выше."),
        "bodyweight_calf_raise#3" to arrayOf("Controlează coborârea fără grabă.", "Контролируйте спуск без спешки."),
        // ── barbell_shrug ──
        "barbell_shrug#0" to arrayOf("Stai drept cu bara în fața coapselor, brațele întinse.", "Встаньте прямо, гриф перед бёдрами, руки прямые."),
        "barbell_shrug#1" to arrayOf("Ridică umerii drept în sus spre urechi.", "Поднимите плечи строго вверх к ушам."),
        "barbell_shrug#2" to arrayOf("Strânge trapezii sus pentru o clipă.", "Сожмите трапеции вверху на мгновение."),
        "barbell_shrug#3" to arrayOf("Coboară controlat; nu roti umerii.", "Опустите под контролем; не вращайте плечами."),
        // ── scapular_pull_up ──
        "scapular_pull_up#0" to arrayOf("Atârnă de bară cu brațele întinse și umerii activi.", "Висите на перекладине с прямыми руками и активными плечами."),
        "scapular_pull_up#1" to arrayOf("Fără să îndoi coatele, trage omoplații în jos și împreună.", "Не сгибая локтей, потяните лопатки вниз и вместе."),
        "scapular_pull_up#2" to arrayOf("Pauză o secundă, cu pieptul ușor ridicat.", "Пауза на секунду, грудь слегка приподнята."),
        "scapular_pull_up#3" to arrayOf("Revino controlat la atârnarea completă.", "Вернитесь под контролем в полный вис."),
        // ── cable_upright_row ──
        "cable_upright_row#0" to arrayOf("Pune o bară dreaptă la scripetele de jos și prinde îngust, palmele în jos.", "Поставьте прямую рукоять на нижний блок, хват узкий ладонями вниз."),
        "cable_upright_row#1" to arrayOf("Stai aproape de aparat cu coatele ușor îndoite.", "Встаньте близко к стойке со слегка согнутыми локтями."),
        "cable_upright_row#2" to arrayOf("Trage bara până la bărbie conducând cu coatele.", "Тяните рукоять до подбородка, ведя локтями."),
        "cable_upright_row#3" to arrayOf("Coboară lent până la brațe întinse.", "Медленно опустите до прямых рук."),
    )

    /** Indexul limbii în array (0=ro, 1=ru), -1 pentru engleză (textul original). */
    fun langIndex(lang: String): Int = when (lang) {
        "ro" -> 0
        "ru" -> 1
        else -> -1
    }

    /** Pasul tradus (fallback: originalul în engleză). */
    fun translate(seedId: String, stepIndex: Int, lang: String, fallbackEn: String): String {
        val idx = langIndex(lang)
        if (idx < 0) return fallbackEn
        return STEPS["$seedId#$stepIndex"]?.getOrNull(idx)?.takeIf { it.isNotBlank() } ?: fallbackEn
    }
}

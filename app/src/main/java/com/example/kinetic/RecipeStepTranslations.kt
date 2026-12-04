package com.example.kinetic

/**
 * Traducerea pașilor de preparare din retete_fitness.json.
 * Cheia este textul original în română; array-ul are 2 traduceri
 * (ordinea: en, ru).
 */
object RecipeStepTranslations {
    val STEPS: Map<String, Array<String>> = mapOf(
        "Fierbe ovăzul în lapte la foc mic 5-7 minute, amestecând constant." to arrayOf("Simmer the oats in milk over low heat for 5-7 minutes, stirring constantly.", "Варите овсянку в молоке на слабом огне 5-7 минут, постоянно помешивая."),
        "Adaugă banană peste terci și servește cald." to arrayOf("Add banana over the porridge and serve warm.", "Добавьте банан в кашу и подавайте тёплой."),
        "Adaugă afine peste terci și servește cald." to arrayOf("Add blueberries over the porridge and serve warm.", "Добавьте чернику в кашу и подавайте тёплой."),
        "Adaugă căpșuni peste terci și servește cald." to arrayOf("Add strawberries over the porridge and serve warm.", "Добавьте клубнику в кашу и подавайте тёплой."),
        "Adaugă mere peste terci și servește cald." to arrayOf("Add apples over the porridge and serve warm.", "Добавьте яблоко в кашу и подавайте тёплой."),
        "Adaugă migdale peste terci și servește cald." to arrayOf("Add almonds over the porridge and serve warm.", "Добавьте миндаль в кашу и подавайте тёплой."),
        "Adaugă unt de arahide peste terci și servește cald." to arrayOf("Stir peanut butter into the porridge and serve warm.", "Добавьте арахисовую пасту в кашу и подавайте тёплой."),
        "Adaugă miere peste terci și servește cald." to arrayOf("Drizzle honey over the porridge and serve warm.", "Полейте кашу мёдом и подавайте тёплой."),
        "Adaugă semințe de chia peste terci și servește cald." to arrayOf("Sprinkle chia seeds over the porridge and serve warm.", "Посыпьте кашу семенами чиа и подавайте тёплой."),
        "Bate ouăle și condimentează după gust." to arrayOf("Beat the eggs and season to taste.", "Взбейте яйца и приправьте по вкусу."),
        "Călește ingredientele suplimentare 2-3 minute, apoi adaugă ouăle bătute." to arrayOf("Sauté the extra ingredients for 2-3 minutes, then add the beaten eggs.", "Обжарьте дополнительные ингредиенты 2-3 минуты, затем добавьте взбитые яйца."),
        "Gătește la foc mic până se leagă omleta și servește imediat." to arrayOf("Cook over low heat until the omelette sets and serve immediately.", "Готовьте на слабом огне, пока омлет не схватится, и сразу подавайте."),
        "Amestecă toate ingredientele într-un bol sau blender, în funcție de rețetă." to arrayOf("Mix all ingredients in a bowl or blender, depending on the recipe.", "Смешайте все ингредиенты в миске или блендере, в зависимости от рецепта."),
        "Servește imediat, rece." to arrayOf("Serve immediately, cold.", "Подавайте сразу, холодным."),
        "Gătește piept de pui la grătar sau tigaie antiaderentă, 6-8 minute pe fiecare parte." to arrayOf("Grill the chicken breast or cook in a non-stick pan, 6-8 minutes per side.", "Жарьте куриную грудку на гриле или антипригарной сковороде 6-8 минут с каждой стороны."),
        "Prepară orez brun fiert conform instrucțiunilor." to arrayOf("Cook the brown rice according to the package instructions.", "Отварите бурый рис согласно инструкции."),
        "Călește sau abureşte morcovi 5 minute cu ulei de măsline." to arrayOf("Sauté or steam the carrots for 5 minutes with olive oil.", "Обжарьте или приготовьте на пару морковь 5 минут с оливковым маслом."),
        "Combină toate componentele pe farfurie și servește." to arrayOf("Combine all components on the plate and serve.", "Соедините все компоненты на тарелке и подавайте."),
        "Prepară cartof dulce copt conform instrucțiunilor." to arrayOf("Prepare the baked sweet potato according to the instructions.", "Приготовьте печёный батат согласно инструкции."),
        "Călește sau abureşte dovlecei 5 minute cu ulei de măsline." to arrayOf("Sauté or steam the zucchini for 5 minutes with olive oil.", "Обжарьте или приготовьте на пару кабачки 5 минут с оливковым маслом."),
        "Prepară quinoa fiartă conform instrucțiunilor." to arrayOf("Cook the quinoa according to the instructions.", "Отварите киноа согласно инструкции."),
        "Călește sau abureşte ciuperci 5 minute cu ulei de măsline." to arrayOf("Sauté or steam the mushrooms for 5 minutes with olive oil.", "Обжарьте или приготовьте на пару грибы 5 минут с оливковым маслом."),
        "Prepară paste integrale fierte conform instrucțiunilor." to arrayOf("Cook the whole-wheat pasta according to the instructions.", "Отварите цельнозерновые макароны согласно инструкции."),
        "Călește sau abureşte broccoli 5 minute cu ulei de măsline." to arrayOf("Sauté or steam the broccoli for 5 minutes with olive oil.", "Обжарьте или приготовьте на пару брокколи 5 минут с оливковым маслом."),
        "Prepară cartofi copți conform instrucțiunilor." to arrayOf("Prepare the baked potatoes according to the instructions.", "Приготовьте печёный картофель согласно инструкции."),
        "Călește sau abureşte ardei gras 5 minute cu ulei de măsline." to arrayOf("Sauté or steam the bell pepper for 5 minutes with olive oil.", "Обжарьте или приготовьте на пару болгарский перец 5 минут с оливковым маслом."),
        "Gătește piept de curcan la grătar sau tigaie antiaderentă, 6-8 minute pe fiecare parte." to arrayOf("Grill the turkey breast or cook in a non-stick pan, 6-8 minutes per side.", "Жарьте грудку индейки на гриле или антипригарной сковороде 6-8 минут с каждой стороны."),
        "Gătește somon la grătar sau tigaie antiaderentă, 6-8 minute pe fiecare parte." to arrayOf("Grill the salmon or cook in a non-stick pan, 6-8 minutes per side.", "Жарьте лосось на гриле или антипригарной сковороде 6-8 минут с каждой стороны."),
        "Gătește ton în apă la grătar sau tigaie antiaderentă, 6-8 minute pe fiecare parte." to arrayOf("Grill the tuna in water or cook in a non-stick pan, 6-8 minutes per side.", "Жарьте тунца в собственном соку на гриле или антипригарной сковороде 6-8 минут с каждой стороны."),
        "Gătește carne de vită slabă la grătar sau tigaie antiaderentă, 6-8 minute pe fiecare parte." to arrayOf("Grill the lean beef or cook in a non-stick pan, 6-8 minutes per side.", "Жарьте постную говядину на гриле или антипригарной сковороде 6-8 минут с каждой стороны."),
        "Gătește cod (pește alb) în tigaie sau la cuptor, condimentat după gust." to arrayOf("Cook the cod in a pan or in the oven, seasoned to taste.", "Приготовьте треску на сковороде или в духовке, приправив по вкусу."),
        "Prepară cartof dulce copt separat." to arrayOf("Prepare the baked sweet potato separately.", "Приготовьте печёный батат отдельно."),
        "Adaugă ceapă proaspăt sau ușor călit." to arrayOf("Add fresh or lightly sautéed onion.", "Добавьте свежий или слегка обжаренный лук."),
        "Asamblează farfuria și servește cald sau la temperatura camerei." to arrayOf("Assemble the plate and serve warm or at room temperature.", "Соберите блюдо и подавайте тёплым или комнатной температуры."),
        "Prepară linte fiartă separat." to arrayOf("Cook the lentils separately.", "Отварите чечевицу отдельно."),
        "Adaugă ardei gras proaspăt sau ușor călit." to arrayOf("Add fresh or lightly sautéed bell pepper.", "Добавьте свежий или слегка обжаренный болгарский перец."),
        "Prepară năut fiert separat." to arrayOf("Cook the chickpeas separately.", "Отварите нут отдельно."),
        "Adaugă spanac proaspăt sau ușor călit." to arrayOf("Add fresh or lightly sautéed spinach.", "Добавьте свежий или слегка обжаренный шпинат."),
        "Prepară fasole neagră fiartă separat." to arrayOf("Cook the black beans separately.", "Отварите чёрную фасоль отдельно."),
        "Adaugă roșii proaspăt sau ușor călit." to arrayOf("Add fresh or lightly sautéed tomatoes.", "Добавьте свежие или слегка обжаренные помидоры."),
        "Prepară quinoa fiartă separat." to arrayOf("Cook the quinoa separately.", "Отварите киноа отдельно."),
        "Adaugă castraveți proaspăt sau ușor călit." to arrayOf("Add fresh or lightly sautéed cucumbers.", "Добавьте свежие или слегка обжаренные огурцы."),
        "Gătește tofu în tigaie sau la cuptor, condimentat după gust." to arrayOf("Cook the tofu in a pan or in the oven, seasoned to taste.", "Приготовьте тофу на сковороде или в духовке, приправив по вкусу."),
        "Gătește creveți în tigaie sau la cuptor, condimentat după gust." to arrayOf("Cook the shrimp in a pan or in the oven, seasoned to taste.", "Приготовьте креветки на сковороде или в духовке, приправив по вкусу."),
        "Gătește piept de pui în tigaie sau la cuptor, condimentat după gust." to arrayOf("Cook the chicken breast in a pan or in the oven, seasoned to taste.", "Приготовьте куриную грудку на сковороде или в духовке, приправив по вкусу."),
        "Gătește piept de curcan în tigaie sau la cuptor, condimentat după gust." to arrayOf("Cook the turkey breast in a pan or in the oven, seasoned to taste.", "Приготовьте грудку индейки на сковороде или в духовке, приправив по вкусу."),
        "Combină ingredientele direct, fără preparare termică (cu excepția ouălor/năutului care necesită gătire)." to arrayOf("Combine the ingredients directly, with no cooking (except eggs/chickpeas, which need cooking).", "Смешайте ингредиенты без термообработки (кроме яиц/нута, которые нужно приготовить)."),
        "Servește ca gustare între mese." to arrayOf("Serve as a snack between meals.", "Подавайте как перекус между приёмами пищи."),
        "Prepară rapid ingredientele (fierbere/tigaie) sau amestecă direct dacă e shake." to arrayOf("Quickly prep the ingredients (boil/pan) or mix directly for a shake.", "Быстро подготовьте ингредиенты (варка/сковорода) или смешайте напрямую для коктейля."),
        "Consumă în intervalul de 30-60 minute după antrenament pentru refacere optimă." to arrayOf("Consume within 30-60 minutes after training for optimal recovery.", "Употребляйте в течение 30-60 минут после тренировки для оптимального восстановления."),
        "Spală mărul, scoate sâmburii și taie-l felii." to arrayOf("Wash the apple, remove the core and cut it into slices.", "Вымойте яблоко, удалите сердцевину и нарежьте его дольками."),
        "Întinde untul de arahide pe felii și servește." to arrayOf("Spread the peanut butter over the slices and serve.", "Намажьте арахисовую пасту на дольки и подавайте."),
        "Amestecă iaurtul grecesc cu migdalele într-un bol." to arrayOf("Mix the Greek yogurt with the almonds in a bowl.", "Смешайте греческий йогурт с миндалём в миске."),
        "Taie castraveții bucăți mici și amestecă-i cu brânza cottage." to arrayOf("Cut the cucumbers into small pieces and mix them with the cottage cheese.", "Нарежьте огурцы небольшими кусочками и смешайте с творогом."),
        "Condimentează cu sare și piper după gust." to arrayOf("Season with salt and pepper to taste.", "Посолите и поперчите по вкусу."),
        "Taie banana felii." to arrayOf("Slice the banana.", "Нарежьте банан кружочками."),
        "Întinde untul de arahide peste banană și servește." to arrayOf("Top the banana with the peanut butter and serve.", "Полейте банан арахисовой пастой и подавайте."),
        "Fierbe ouăle 10 minute, apoi răcește-le sub jet de apă rece și curăță coaja." to arrayOf("Boil the eggs for 10 minutes, then cool them under cold running water and peel.", "Сварите яйца 10 минут, затем охладите под холодной водой и очистите."),
        "Nu necesită preparare: consumă direct ca gustare între mese." to arrayOf("No preparation needed: eat as a snack between meals.", "Приготовление не требуется: съешьте как перекус между приёмами пищи."),
        "Pune pudra proteică și laptele în blender." to arrayOf("Put the protein powder and milk in the blender.", "Положите протеиновый порошок и молоко в блендер."),
        "Mixează 30-60 de secunde până obții o compoziție omogenă." to arrayOf("Blend for 30-60 seconds until smooth.", "Взбивайте 30-60 секунд до однородной консистенции."),
        "Amestecă iaurtul grecesc cu afinele într-un bol." to arrayOf("Mix the Greek yogurt with the blueberries in a bowl.", "Смешайте греческий йогурт с черникой в миске."),
        "Scurge tonul și amestecă-l cu puțin iaurt sau maioneză (opțional)." to arrayOf("Drain the tuna and mix it with a little yogurt or mayonnaise (optional).", "Слейте воду с тунца и смешайте его с небольшим количеством йогурта или майонеза (по желанию)."),
        "Întinde amestecul pe pâinea integrală și servește." to arrayOf("Spread the mixture on the whole-wheat bread and serve.", "Намажьте смесь на цельнозерновой хлеб и подавайте."),
        "Spală căpșunile și taie-le în jumătăți." to arrayOf("Wash the strawberries and cut them in half.", "Вымойте клубнику и разрежьте пополам."),
        "Amestecă-le cu brânza cottage și servește." to arrayOf("Mix them with the cottage cheese and serve.", "Смешайте их с творогом и подавайте."),
        "Condimentează năutul fiert cu paprika, sare și puțin ulei de măsline." to arrayOf("Season the cooked chickpeas with paprika, salt and a little olive oil.", "Приправьте варёный нут паприкой, солью и небольшим количеством оливкового масла."),
        "Coace năutul la 200°C timp de 20-25 de minute până devine crocant." to arrayOf("Bake the chickpeas at 200°C for 20-25 minutes until crispy.", "Запекайте нут при 200°C 20-25 минут, пока он не станет хрустящим."),
        "Prăjește pâinea integrală până devine aurie." to arrayOf("Toast the whole-wheat bread until golden.", "Поджарьте цельнозерновой хлеб до золотистого цвета."),
        "Zdrobește avocado cu furculiță, adaugă sare și zeamă de lămâie, apoi întinde-l pe pâine." to arrayOf("Mash the avocado with a fork, add salt and lemon juice, then spread it on the bread.", "Разомните авокадо вилкой, добавьте соль и лимонный сок, затем намажьте на хлеб."),
        "Amestecă semințele de chia cu laptele și mierea într-un bol." to arrayOf("Mix the chia seeds with the milk and honey in a bowl.", "Смешайте семена чиа с молоком и мёдом в миске."),
        "Lasă budinca la frigider minim 2 ore, până se îngroașă." to arrayOf("Refrigerate the pudding for at least 2 hours until it thickens.", "Уберите пудинг в холодильник минимум на 2 часа, пока он не загустеет."),
        "Taie roșiile și brânza feta în bucăți mici." to arrayOf("Cut the tomatoes and feta cheese into small pieces.", "Нарежьте помидоры и сыр фета небольшими кусочками."),
        "Amestecă-le cu puțin ulei de măsline, oregano și sare." to arrayOf("Mix them with a little olive oil, oregano and salt.", "Смешайте их с небольшим количеством оливкового масла, орегано и соли."),
        "Amestecă iaurtul grecesc cu mierea și banana feliată." to arrayOf("Mix the Greek yogurt with the honey and sliced banana.", "Смешайте греческий йогурт с мёдом и нарезанным бананом."),
        "Pune pudra proteică, banana și laptele în blender." to arrayOf("Put the protein powder, banana and milk in the blender.", "Положите протеиновый порошок, банан и молоко в блендер."),
        "Pune toate ingredientele în blender." to arrayOf("Put all the ingredients in the blender.", "Положите все ингредиенты в блендер."),
        "Așază pieptul de pui peste orezul fiert și servește." to arrayOf("Place the chicken breast on top of the cooked rice and serve.", "Выложите куриную грудку на варёный рис и подавайте."),
        "Servește pe pâinea integrală prăjită." to arrayOf("Serve on toasted whole-wheat bread.", "Подавайте на тостах из цельнозернового хлеба."),
        "Scurge tonul și amestecă-l cu orezul fiert." to arrayOf("Drain the tuna and mix it with the cooked rice.", "Слейте воду с тунца и смешайте его с варёным рисом."),
        "Adaugă puțin ulei de măsline, sare și piper, apoi servește." to arrayOf("Add a little olive oil, salt and pepper, then serve.", "Добавьте немного оливкового масла, соли и перца, затем подавайте."),
        "Amestecă brânza cottage cu afinele într-un bol." to arrayOf("Mix the cottage cheese with the blueberries in a bowl.", "Смешайте творог с черникой в миске."),
        "Amestecă creveții cu orezul fiert și servește." to arrayOf("Mix the shrimp with the cooked rice and serve.", "Смешайте креветки с варёным рисом и подавайте."),
        "Bate albușurile și condimentează după gust." to arrayOf("Beat the egg whites and season to taste.", "Взбейте яичные белки и приправьте по вкусу."),
        "Gătește albușurile în tigaie antiaderentă la foc mic până se încheagă." to arrayOf("Cook the egg whites in a non-stick pan over low heat until set.", "Готовьте яичные белки на антипригарной сковороде на слабом огне, пока они не схватятся."),
        "Amestecă puiul cu lintea fiartă și servește." to arrayOf("Mix the chicken with the cooked lentils and serve.", "Смешайте курицу с варёной чечевицей и подавайте."),
    )

    private const val LANG_ORDER = "en,ru"

    /** Indexul limbii în array (0=en, 1=ru), -1 pentru română (textul original). */
    fun langIndex(lang: String): Int = when (lang) {
        "en" -> 0
        "ru" -> 1
        else -> -1
    }

    /** Pasul tradus (fallback: originalul în română). */
    fun translate(stepRo: String, lang: String): String {
        val idx = langIndex(lang)
        if (idx < 0) return stepRo
        return STEPS[stepRo]?.getOrNull(idx)?.takeIf { it.isNotBlank() } ?: stepRo
    }
}

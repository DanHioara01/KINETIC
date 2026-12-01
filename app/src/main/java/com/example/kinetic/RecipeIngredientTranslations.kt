package com.example.kinetic

/**
 * Traduceri exacte pentru ingredientele din retete_fitness.json.
 * Folosite cu prioritate față de potrivirea fuzzy din food_items, pentru că
 * acolo 10 ingrediente nu se potiveau deloc (ex. „Albuș de ou”, „Lapte 2%”)
 * sau se potiveau greșit (ex. „Cartofi copți” → „Boiled potatoes”).
 *
 * Cheia este numele în română; array-ul are 10 traduceri
 * (ordinea: en, ru, uk, fr, de, es, it, tr, pt, pl).
 */
object RecipeIngredientTranslations {
    val INGREDIENTS: Map<String, Array<String>> = mapOf(
        "Albuș de ou" to arrayOf("Egg white", "Яичный белок", "Білок яйця", "Blanc d'œuf", "Eiweiß", "Clara de huevo", "Albume d'uovo", "Yumurta akı", "Clara de ovo", "Białko jajka"),
        "Brânză cottage" to arrayOf("Cottage cheese", "Творог", "Сир кисломолочний", "Fromage blanc", "Hüttenkäse", "Requesón", "Ricotta", "Süzme peynir", "Queijo cottage", "Twaróg"),
        "Brânză feta" to arrayOf("Feta cheese", "Сыр фета", "Сир фета", "Fromage feta", "Fetakäse", "Queso feta", "Formaggio feta", "Feta peyniri", "Queijo feta", "Ser feta"),
        "Cod (pește alb)" to arrayOf("Cod (white fish)", "Треска (белая рыба)", "Тріска (біла риба)", "Cabillaud (poisson blanc)", "Kabeljau (weißer Fisch)", "Bacalao (pescado blanco)", "Merluzzo (pesce bianco)", "Morina (beyaz balık)", "Bacalhau (peixe branco)", "Dorsz (ryba biała)"),
        "Lapte 2%" to arrayOf("Milk 2%", "Молоко 2%", "Молоко 2%", "Lait 2%", "Milch 2%", "Leche 2%", "Latte 2%", "%2 süt", "Leite 2%", "Mleko 2%"),
        "Ouă întregi" to arrayOf("Whole eggs", "Яйца целиком", "Яйця цілком", "Œufs entiers", "Ganze Eier", "Huevos enteros", "Uova intere", "Bütün yumurtalar", "Ovos inteiros", "Całe jajka"),
        "Paste integrale fierte" to arrayOf("Cooked whole-wheat pasta", "Варёная цельнозерновая паста", "Варені цільнозернові макарони", "Pâtes complètes cuites", "Gekochte Vollkornnudeln", "Pasta integral cocida", "Pasta integrale cotta", "Pişmiş tam buğday makarna", "Massa integral cozida", "Ugotowany makaron pełnoziarnisty"),
        "Pudră proteică (whey)" to arrayOf("Whey protein powder", "Протеиновый порошок (whey)", "Протеїновий порошок (whey)", "Poudre de protéines (whey)", "Proteinpulver (Whey)", "Proteína en polvo (whey)", "Proteina in polvere (whey)", "Whey protein tozu", "Pó de proteína (whey)", "Proszek białkowy (whey)"),
        "Scorțișoară" to arrayOf("Cinnamon", "Корица", "Кориця", "Cannelle", "Zimt", "Canela", "Cannella", "Tarçın", "Canela", "Cynamon"),
        "Ton în apă" to arrayOf("Tuna in water", "Тунец в воде", "Тунець у воді", "Thon à l'eau", "Thunfisch in Wasser", "Atún en agua", "Tonno in acqua", "Suda ton balığı", "Atum em água", "Tuńczyk w wodzie"),
        "Cartofi copți" to arrayOf("Baked potatoes", "Запечённый картофель", "Печена картопля", "Pommes de terre au four", "Ofenkartoffeln", "Patatas asadas", "Patate al forno", "Fırında patates", "Batatas assadas", "Pieczone ziemniaki"),
        "Cartof dulce copt" to arrayOf("Baked sweet potato", "Запечённый сладкий картофель", "Печена солодка картопля", "Patate douce rôtie", "Gebratene Süßkartoffel", "Boniato asado", "Patata dolce al forno", "Fırında tatlı patates", "Batata-doce assada", "Pieczone bataty"),
        "Pâine integrală" to arrayOf("Whole-wheat bread", "Цельнозерновой хлеб", "Цільнозерновий хліб", "Pain complet", "Vollkornbrot", "Pan integral", "Pane integrale", "Tam buğday ekmeği", "Pão integral", "Chleb pełnoziarnisty"),
        "Afine" to arrayOf("Blueberries", "Черника", "Лохина", "Myrtilles", "Blaubeeren", "Arándanos", "Mirtilli", "Yaban mersini", "Mirtilos", "Borówki"),
        "Ardei gras" to arrayOf("Bell pepper", "Болгарский перец", "Болгарський перець", "Poivron", "Paprika", "Pimiento", "Peperone", "Dolmalık biber", "Pimentão", "Papryka"),
        "Avocado" to arrayOf("Avocado", "Авокадо", "Авокадо", "Avocat", "Avocado", "Aguacate", "Avocado", "Avokado", "Abacate", "Awokado"),
        "Banane" to arrayOf("Bananas", "Бананы", "Банани", "Bananes", "Bananen", "Plátanos", "Banane", "Muz", "Bananas", "Banany"),
        "Broccoli" to arrayOf("Broccoli", "Брокколи", "Броколі", "Brocoli", "Brokkoli", "Brócoli", "Broccoli", "Brokoli", "Brócolos", "Brokuły"),
        "Carne de vită slabă" to arrayOf("Lean beef", "Постная говядина", "Пісна яловичина", "Bœuf maigre", "Mageres Rindfleisch", "Ternera magra", "Manzo magro", "Yağsız dana eti", "Carne magra", "Chuda wołowina"),
        "Castraveți" to arrayOf("Cucumbers", "Огурцы", "Огірки", "Concombres", "Gurken", "Pepinos", "Cetrioli", "Salatalık", "Pepinos", "Ogórki"),
        "Ceapă" to arrayOf("Onion", "Лук", "Цибуля", "Oignon", "Zwiebel", "Cebolla", "Cipolla", "Soğan", "Cebola", "Cebula"),
        "Ciuperci" to arrayOf("Mushrooms", "Грибы", "Гриби", "Champignons", "Champignons", "Champiñones", "Funghi", "Mantar", "Cogumelos", "Pieczarki"),
        "Creveți" to arrayOf("Shrimp", "Креветки", "Креветки", "Crevettes", "Garnelen", "Gambas", "Gamberi", "Karides", "Camarão", "Krewetki"),
        "Căpșuni" to arrayOf("Strawberries", "Клубника", "Полуниця", "Fraises", "Erdbeeren", "Fresas", "Fragole", "Çilek", "Morangos", "Truskawki"),
        "Dovlecei" to arrayOf("Zucchini", "Кабачки", "Кабачки", "Courgettes", "Zucchini", "Calabacines", "Zucchine", "Kabak", "Curgetes", "Cukinia"),
        "Fasole neagră fiartă" to arrayOf("Cooked black beans", "Варёная чёрная фасоль", "Варена чорна квасоля", "Haricots noirs cuits", "Gekochte schwarze Bohnen", "Frijoles negros cocidos", "Fagioli neri cotti", "Haşlanmış siyah fasulye", "Feijão-preto cozido", "Gotowana czarna fasola"),
        "Iaurt grecesc" to arrayOf("Greek yogurt", "Греческий йогурт", "Грецький йогурт", "Yaourt grec", "Griechischer Joghurt", "Yogur griego", "Yogurt greco", "Yunan yoğurdu", "Iogurte grego", "Jogurt grecki"),
        "Linte fiartă" to arrayOf("Cooked lentils", "Варёная чечевица", "Варена сочевиця", "Lentilles cuites", "Gekochte Linsen", "Lentejas cocidas", "Lenticchie cotte", "Haşlanmış mercimek", "Lentilhas cozidas", "Gotowana soczewica"),
        "Mere" to arrayOf("Apples", "Яблоки", "Яблука", "Pommes", "Äpfel", "Manzanas", "Mele", "Elma", "Maçãs", "Jabłka"),
        "Miere" to arrayOf("Honey", "Мёд", "Мед", "Miel", "Honig", "Miel", "Miele", "Bal", "Mel", "Miód"),
        "Migdale" to arrayOf("Almonds", "Миндаль", "Мигдаль", "Amandes", "Mandeln", "Almendras", "Mandorle", "Badem", "Amêndoas", "Migdały"),
        "Morcovi" to arrayOf("Carrots", "Морковь", "Морква", "Carottes", "Karotten", "Zanahorias", "Carote", "Havuç", "Cenouras", "Marchewki"),
        "Nuci" to arrayOf("Walnuts", "Грецкие орехи", "Горіхи", "Noix", "Walnüsse", "Nueces", "Noci", "Ceviz", "Nozes", "Orzechy włoskie"),
        "Năut fiert" to arrayOf("Cooked chickpeas", "Варёный нут", "Варений нут", "Pois chiches cuits", "Gekochte Kichererbsen", "Garbanzos cocidos", "Ceci cotti", "Haşlanmış nohut", "Grão-de-bico cozido", "Gotowana ciecierzyca"),
        "Orez alb fiert" to arrayOf("Cooked white rice", "Варёный белый рис", "Варений білий рис", "Riz blanc cuit", "Gekochter weißer Reis", "Arroz blanco cocido", "Riso bianco cotto", "Haşlanmış beyaz pirinç", "Arroz branco cozido", "Gotowany biały ryż"),
        "Orez brun fiert" to arrayOf("Cooked brown rice", "Варёный бурый рис", "Варений бурий рис", "Riz brun cuit", "Gekochter Naturreis", "Arroz integral cocido", "Riso integrale cotto", "Haşlanmış esmer pirinç", "Arroz integral cozido", "Gotowany brązowy ryż"),
        "Ovăz" to arrayOf("Oats", "Овсянка", "Вівсянка", "Avoine", "Haferflocken", "Avena", "Avena", "Yulaf", "Aveia", "Płatki owsiane"),
        "Piept de curcan" to arrayOf("Turkey breast", "Грудка индейки", "Грудка індички", "Blanc de dinde", "Putenbrust", "Pechuga de pavo", "Petto di tacchino", "Hindi göğsü", "Peito de peru", "Pierś indyka"),
        "Piept de pui" to arrayOf("Chicken breast", "Куриная грудка", "Куряча грудка", "Blanc de poulet", "Hähnchenbrust", "Pechuga de pollo", "Petto di pollo", "Tavuk göğsü", "Peito de frango", "Pierś kurczaka"),
        "Quinoa fiartă" to arrayOf("Cooked quinoa", "Варёная киноа", "Варена кіноа", "Quinoa cuit", "Gekochte Quinoa", "Quinoa cocida", "Quinoa cotta", "Haşlanmış kinoa", "Quinoa cozida", "Gotowana komosa ryżowa"),
        "Roșii" to arrayOf("Tomatoes", "Помидоры", "Помідори", "Tomates", "Tomaten", "Tomates", "Pomodori", "Domates", "Tomates", "Pomidory"),
        "Semințe de chia" to arrayOf("Chia seeds", "Семена чиа", "Насіння чіа", "Graines de chia", "Chiasamen", "Semillas de chía", "Semi di chia", "Chia tohumu", "Sementes de chia", "Nasiona chia"),
        "Somon" to arrayOf("Salmon", "Лосось", "Лосось", "Saumon", "Lachs", "Salmón", "Salmone", "Somon", "Salmão", "Łosoś"),
        "Spanac" to arrayOf("Spinach", "Шпинат", "Шпинат", "Épinards", "Spinat", "Espinacas", "Spinaci", "Ispanak", "Espinafres", "Szpinak"),
        "Tofu" to arrayOf("Tofu", "Тофу", "Тофу", "Tofu", "Tofu", "Tofu", "Tofu", "Tofu", "Tofu", "Tofu"),
        "Ulei de măsline" to arrayOf("Olive oil", "Оливковое масло", "Оливкова олія", "Huile d'olive", "Olivenöl", "Aceite de oliva", "Olio d'oliva", "Zeytinyağı", "Azeite", "Oliwa z oliwek"),
        "Unt de arahide" to arrayOf("Peanut butter", "Арахисовая паста", "Арахісова паста", "Beurre de cacahuète", "Erdnussbutter", "Mantequilla de maní", "Burro di arachidi", "Fıstık ezmesi", "Manteiga de amendoim", "Masło orzechowe")
    )

    /** Traducerea exactă a unui ingredient (array de 10) sau null dacă nu e aici. */
    fun get(roName: String): Array<String>? = INGREDIENTS[roName]
}

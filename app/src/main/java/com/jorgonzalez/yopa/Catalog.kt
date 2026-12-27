package com.jorgonzalez.yopa

/** A category card on the main screen. [names] maps a language code to its label. */
data class Category(val id: String, val emoji: String, val names: Map<String, String>)

/**
 * One object to name. [id] is the English slug used in image file names
 * (`{category}_{id}_{index}.webp`); [names] maps a language code to the word.
 */
data class Item(val id: String, val category: String, val names: Map<String, String>)

object Catalog {
    /** Language codes, in the order of the options screen. */
    val LANGUAGES = listOf("es", "en", "fr", "de", "fi", "it", "pt", "ro")

    /** Native names shown on the options screen. */
    val LANGUAGE_NAMES = mapOf(
        "es" to "Español",
        "en" to "English",
        "fr" to "Français",
        "de" to "Deutsch",
        "fi" to "Suomi",
        "it" to "Italiano",
        "pt" to "Português",
        "ro" to "Română",
    )

    const val MIX = "mix"

    /** Synonyms accepted in addition to the main name: item id -> language -> alternatives. */
    val SYNONYMS: Map<String, Map<String, List<String>>> = mapOf(
        "trousers" to mapOf("en" to listOf("pants")),
        "car" to mapOf("en" to listOf("automobile")),
        "airplane" to mapOf("en" to listOf("plane")),
        "bicycle" to mapOf("en" to listOf("bike")),
        "fridge" to mapOf("en" to listOf("refrigerator"), "es" to listOf("frigorífico")),
        "pig" to mapOf("es" to listOf("puerco")),
        "bird" to mapOf("es" to listOf("ave")),
    )

    val categories: List<Category> = listOf(
        Category("male", "👔", names("Ropa de hombre", "Men's clothing", "Vêtements pour hommes", "Herrenkleidung", "Miesten vaatteet", "Abbigliamento da uomo", "Roupa de homem", "Îmbrăcăminte bărbați")),
        Category("female", "👗", names("Ropa de mujer", "Women's clothing", "Vêtements pour femmes", "Damenkleidung", "Naisten vaatteet", "Abbigliamento da donna", "Roupa de mulher", "Îmbrăcăminte femei")),
        Category("fruits", "🍎", names("Frutas", "Fruits", "Fruits", "Obst", "Hedelmät", "Frutta", "Frutas", "Fructe")),
        Category("vegetables", "🥕", names("Verduras", "Vegetables", "Légumes", "Gemüse", "Vihannekset", "Verdure", "Legumes", "Legume")),
        Category("legumes", "🫘", names("Legumbres", "Legumes", "Légumineuses", "Hülsenfrüchte", "Palkokasvit", "Legumi", "Leguminosas", "Leguminoase")),
        Category("liquids", "💧", names("Líquidos", "Liquids", "Liquides", "Flüssigkeiten", "Nesteet", "Liquidi", "Líquidos", "Lichide")),
        Category("appliances", "🍳", names("Electrodomésticos", "Kitchen appliances", "Électroménager", "Küchengeräte", "Keittiökoneet", "Elettrodomestici", "Eletrodomésticos", "Electrocasnice")),
        Category("transport", "🚗", names("Medios de transporte", "Means of transport", "Moyens de transport", "Verkehrsmittel", "Kulkuneuvot", "Mezzi di trasporto", "Meios de transporte", "Mijloace de transport")),
        Category("animals", "🐄", names("Animales", "Animals", "Animaux", "Tiere", "Eläimet", "Animali", "Animais", "Animale")),
        Category(MIX, "🎲", names("Mezcla", "Mix", "Mélange", "Mix", "Sekoitus", "Misto", "Mistura", "Amestec")),
    )

    val items: List<Item> = listOf(
        // Men's clothing
        item("shirt", "male", "camisa", "shirt", "chemise", "Hemd", "paita", "camicia", "camisa", "cămașă"),
        item("trousers", "male", "pantalón", "trousers", "pantalon", "Hose", "housut", "pantaloni", "calças", "pantaloni"),
        item("jacket", "male", "chaqueta", "jacket", "veste", "Jacke", "takki", "giacca", "jaqueta", "jachetă"),
        item("tie", "male", "corbata", "tie", "cravate", "Krawatte", "solmio", "cravatta", "gravata", "cravată"),
        item("socks", "male", "calcetines", "socks", "chaussettes", "Socken", "sukat", "calzini", "meias", "șosete"),
        item("shoes", "male", "zapatos", "shoes", "chaussures", "Schuhe", "kengät", "scarpe", "sapatos", "pantofi"),
        item("hat", "male", "sombrero", "hat", "chapeau", "Hut", "hattu", "cappello", "chapéu", "pălărie"),
        item("coat", "male", "abrigo", "coat", "manteau", "Mantel", "päällystakki", "cappotto", "casaco", "palton"),
        item("sweater", "male", "jersey", "sweater", "pull", "Pullover", "neule", "maglione", "camisola", "pulover"),
        item("belt", "male", "cinturón", "belt", "ceinture", "Gürtel", "vyö", "cintura", "cinto", "curea"),

        item("pajamas", "male", "pijama", "pajamas", "pyjama", "Schlafanzug", "pyjama", "pigiama", "pijama", "pijama"),
        item("vest", "male", "chaleco", "vest", "gilet sans manches", "Weste", "liivi", "gilet", "colete", "vestă"),
        item("raincoat", "male", "impermeable", "raincoat", "imperméable", "Regenmantel", "sadetakki", "impermeabile", "impermeável", "impermeabil"),
        item("cap", "male", "gorra", "cap", "casquette", "Mütze", "lakki", "berretto", "boné", "șapcă"),
        item("jeans", "male", "vaqueros", "jeans", "jean", "Jeans", "farkut", "jeans", "calças de ganga", "blugi"),

        // Women's clothing
        item("dress", "female", "vestido", "dress", "robe", "Kleid", "mekko", "vestito", "vestido", "rochie"),
        item("skirt", "female", "falda", "skirt", "jupe", "Rock", "hame", "gonna", "saia", "fustă"),
        item("blouse", "female", "blusa", "blouse", "chemisier", "Bluse", "pusero", "camicetta", "blusa", "bluză"),
        item("scarf", "female", "bufanda", "scarf", "écharpe", "Schal", "huivi", "sciarpa", "cachecol", "fular"),
        item("handbag", "female", "bolso", "handbag", "sac à main", "Handtasche", "käsilaukku", "borsa", "mala de mão", "geantă"),
        item("sandals", "female", "sandalias", "sandals", "sandales", "Sandalen", "sandaalit", "sandali", "sandálias", "sandale"),
        item("cardigan", "female", "rebeca", "cardigan", "gilet", "Strickjacke", "villatakki", "cardigan", "cardigã", "cardigan"),
        item("gloves", "female", "guantes", "gloves", "gants", "Handschuhe", "käsineet", "guanti", "luvas", "mănuși"),
        item("boots", "female", "botas", "boots", "bottes", "Stiefel", "saappaat", "stivali", "botas", "cizme"),
        item("stockings", "female", "medias", "stockings", "bas", "Strümpfe", "sukkahousut", "calze", "meias-calças", "ciorapi"),

        item("nightgown", "female", "camisón", "nightgown", "chemise de nuit", "Nachthemd", "yöpaita", "camicia da notte", "camisa de noite", "cămașă de noapte"),
        item("bikini", "female", "bikini", "bikini", "bikini", "Bikini", "bikini", "bikini", "biquíni", "bikini"),
        item("slippers", "female", "zapatillas", "slippers", "chaussons", "Hausschuhe", "tossut", "pantofole", "chinelos", "papuci"),
        item("jumpsuit", "female", "mono", "jumpsuit", "combinaison", "Overall", "haalari", "tuta", "macacão", "salopetă"),
        item("shawl", "female", "chal", "shawl", "châle", "Umschlagtuch", "sali", "scialle", "xaile", "șal"),

        // Fruits
        item("apple", "fruits", "manzana", "apple", "pomme", "Apfel", "omena", "mela", "maçã", "măr"),
        item("banana", "fruits", "plátano", "banana", "banane", "Banane", "banaani", "banana", "banana", "banană"),
        item("orange", "fruits", "naranja", "orange", "orange", "Orange", "appelsiini", "arancia", "laranja", "portocală"),
        item("pear", "fruits", "pera", "pear", "poire", "Birne", "päärynä", "pera", "pera", "pară"),
        item("grapes", "fruits", "uvas", "grapes", "raisins", "Trauben", "viinirypäleet", "uva", "uvas", "struguri"),
        item("strawberry", "fruits", "fresa", "strawberry", "fraise", "Erdbeere", "mansikka", "fragola", "morango", "căpșună"),
        item("lemon", "fruits", "limón", "lemon", "citron", "Zitrone", "sitruuna", "limone", "limão", "lămâie"),
        item("peach", "fruits", "melocotón", "peach", "pêche", "Pfirsich", "persikka", "pesca", "pêssego", "piersică"),
        item("cherry", "fruits", "cereza", "cherry", "cerise", "Kirsche", "kirsikka", "ciliegia", "cereja", "cireașă"),
        item("watermelon", "fruits", "sandía", "watermelon", "pastèque", "Wassermelone", "vesimeloni", "anguria", "melancia", "pepene verde"),

        item("pineapple", "fruits", "piña", "pineapple", "ananas", "Ananas", "ananas", "ananas", "ananás", "ananas"),
        item("kiwi", "fruits", "kiwi", "kiwi", "kiwi", "Kiwi", "kiivi", "kiwi", "kiwi", "kiwi"),
        item("plum", "fruits", "ciruela", "plum", "prune", "Pflaume", "luumu", "prugna", "ameixa", "prună"),
        item("mango", "fruits", "mango", "mango", "mangue", "Mango", "mango", "mango", "manga", "mango"),
        item("melon", "fruits", "melón", "melon", "melon", "Melone", "meloni", "melone", "melão", "pepene galben"),

        // Vegetables
        item("carrot", "vegetables", "zanahoria", "carrot", "carotte", "Karotte", "porkkana", "carota", "cenoura", "morcov"),
        item("potato", "vegetables", "patata", "potato", "pomme de terre", "Kartoffel", "peruna", "patata", "batata", "cartof"),
        item("tomato", "vegetables", "tomate", "tomato", "tomate", "Tomate", "tomaatti", "pomodoro", "tomate", "roșie"),
        item("onion", "vegetables", "cebolla", "onion", "oignon", "Zwiebel", "sipuli", "cipolla", "cebola", "ceapă"),
        item("lettuce", "vegetables", "lechuga", "lettuce", "laitue", "Salat", "salaatti", "lattuga", "alface", "salată"),
        item("cucumber", "vegetables", "pepino", "cucumber", "concombre", "Gurke", "kurkku", "cetriolo", "pepino", "castravete"),
        item("pepper", "vegetables", "pimiento", "pepper", "poivron", "Paprika", "paprika", "peperone", "pimento", "ardei"),
        item("garlic", "vegetables", "ajo", "garlic", "ail", "Knoblauch", "valkosipuli", "aglio", "alho", "usturoi"),
        item("cabbage", "vegetables", "col", "cabbage", "chou", "Kohl", "kaali", "cavolo", "couve", "varză"),
        item("eggplant", "vegetables", "berenjena", "eggplant", "aubergine", "Aubergine", "munakoiso", "melanzana", "beringela", "vinete"),

        item("zucchini", "vegetables", "calabacín", "zucchini", "courgette", "Zucchini", "kesäkurpitsa", "zucchina", "courgette", "dovlecel"),
        item("spinach", "vegetables", "espinacas", "spinach", "épinard", "Spinat", "pinaatti", "spinaci", "espinafre", "spanac"),
        item("mushroom", "vegetables", "champiñón", "mushroom", "champignon", "Pilz", "sieni", "fungo", "cogumelo", "ciuperci"),
        item("leek", "vegetables", "puerro", "leek", "poireau", "Lauch", "purjo", "porro", "alho-francês", "praz"),
        item("broccoli", "vegetables", "brócoli", "broccoli", "brocoli", "Brokkoli", "parsakaali", "broccoli", "brócolos", "broccoli"),

        // Legumes
        item("lentils", "legumes", "lentejas", "lentils", "lentilles", "Linsen", "linssit", "lenticchie", "lentilhas", "linte"),
        item("chickpeas", "legumes", "garbanzos", "chickpeas", "pois chiches", "Kichererbsen", "kikherneet", "ceci", "grão-de-bico", "năut"),
        item("white_beans", "legumes", "alubias blancas", "white beans", "haricots blancs", "weiße Bohnen", "valkoiset pavut", "fagioli bianchi", "feijão-branco", "fasole albă"),
        item("peas", "legumes", "guisantes", "peas", "petits pois", "Erbsen", "herneet", "piselli", "ervilhas", "mazăre"),
        item("kidney_beans", "legumes", "alubias rojas", "kidney beans", "haricots rouges", "Kidneybohnen", "punaiset pavut", "fagioli borlotti", "feijão-vermelho", "fasole roșie"),
        item("broad_beans", "legumes", "habas", "broad beans", "fèves", "dicke Bohnen", "härkäpavut", "fave", "favas", "bob"),
        item("soybeans", "legumes", "soja", "soybeans", "soja", "Sojabohnen", "soijapavut", "soia", "soja", "soia"),
        item("green_beans", "legumes", "judías verdes", "green beans", "haricots verts", "grüne Bohnen", "vihreät pavut", "fagiolini", "feijão-verde", "fasole verde"),
        item("black_beans", "legumes", "alubias negras", "black beans", "haricots noirs", "schwarze Bohnen", "mustat pavut", "fagioli neri", "feijão-preto", "fasole neagră"),
        item("lupins", "legumes", "altramuces", "lupins", "lupins", "Lupinen", "lupiini", "lupini", "tremoços", "lupin"),

        item("peanuts", "legumes", "cacahuete", "peanuts", "cacahuète", "Erdnüsse", "maapähkinä", "arachidi", "amendoim", "arahide"),
        item("lima_beans", "legumes", "judías de Lima", "lima beans", "haricots de Lima", "Limabohnen", "limapavut", "fagioli di Lima", "feijão-lima", "fasole lima"),
        item("mung_beans", "legumes", "judías mungo", "mung beans", "haricots mungo", "Mungbohnen", "mungpavut", "fagioli mung", "feijão-mungo", "fasole mung"),
        item("split_peas", "legumes", "guisantes partidos", "split peas", "pois cassés", "Splitterbsen", "halkoherneet", "piselli secchi", "ervilhas partidas", "mazăre uscată"),
        item("pinto_beans", "legumes", "alubias pintas", "pinto beans", "haricots pinto", "Pintobohnen", "pinto-pavut", "fagioli pinto", "feijão-carioca", "fasole pinto"),

        // Liquids
        item("olive_oil", "liquids", "aceite de oliva", "olive oil", "huile d'olive", "Olivenöl", "oliiviöljy", "olio d'oliva", "azeite", "ulei de măsline"),
        item("water", "liquids", "agua", "water", "eau", "Wasser", "vesi", "acqua", "água", "apă"),
        item("wine", "liquids", "vino", "wine", "vin", "Wein", "viini", "vino", "vinho", "vin"),
        item("vinegar", "liquids", "vinagre", "vinegar", "vinaigre", "Essig", "etikka", "aceto", "vinagre", "oțet"),
        item("sunflower_oil", "liquids", "aceite de girasol", "sunflower oil", "huile de tournesol", "Sonnenblumenöl", "auringonkukkaöljy", "olio di girasole", "óleo de girassol", "ulei de floarea-soarelui"),
        item("milk", "liquids", "leche", "milk", "lait", "Milch", "maito", "latte", "leite", "lapte"),
        item("beer", "liquids", "cerveza", "beer", "bière", "Bier", "olut", "birra", "cerveja", "bere"),
        item("orange_juice", "liquids", "zumo de naranja", "orange juice", "jus d'orange", "Orangensaft", "appelsiinimehu", "succo d'arancia", "sumo de laranja", "suc de portocale"),
        item("coffee", "liquids", "café", "coffee", "café", "Kaffee", "kahvi", "caffè", "café", "cafea"),
        item("tea", "liquids", "té", "tea", "thé", "Tee", "tee", "tè", "chá", "ceai"),

        item("sparkling_water", "liquids", "agua con gas", "sparkling water", "eau gazeuse", "Sprudelwasser", "kivennäisvesi", "acqua frizzante", "água com gás", "apă minerală"),
        item("apple_juice", "liquids", "zumo de manzana", "apple juice", "jus de pomme", "Apfelsaft", "omenamehu", "succo di mela", "sumo de maçã", "suc de mere"),
        item("soup", "liquids", "sopa", "soup", "soupe", "Suppe", "keitto", "zuppa", "sopa", "supă"),
        item("lemonade", "liquids", "limonada", "lemonade", "limonade", "Limonade", "limonadi", "limonata", "limonada", "limonadă"),
        item("soy_milk", "liquids", "leche de soja", "soy milk", "lait de soja", "Sojamilch", "soijamaito", "latte di soia", "leite de soja", "lapte de soia"),

        // Kitchen appliances
        item("fridge", "appliances", "nevera", "fridge", "réfrigérateur", "Kühlschrank", "jääkaappi", "frigorifero", "frigorífico", "frigider"),
        item("oven", "appliances", "horno", "oven", "four", "Backofen", "uuni", "forno", "forno", "cuptor"),
        item("microwave", "appliances", "microondas", "microwave", "micro-ondes", "Mikrowelle", "mikroaaltouuni", "microonde", "micro-ondas", "cuptor cu microunde"),
        item("toaster", "appliances", "tostadora", "toaster", "grille-pain", "Toaster", "leivänpaahdin", "tostapane", "torradeira", "prăjitor de pâine"),
        item("blender", "appliances", "batidora", "blender", "mixeur", "Mixer", "sauvasekoitin", "frullatore", "batedeira", "blender"),
        item("kettle", "appliances", "hervidor", "kettle", "bouilloire", "Wasserkocher", "vedenkeitin", "bollitore", "chaleira", "fierbător"),
        item("washing_machine", "appliances", "lavadora", "washing machine", "lave-linge", "Waschmaschine", "pesukone", "lavatrice", "máquina de lavar roupa", "mașină de spălat"),
        item("dishwasher", "appliances", "lavavajillas", "dishwasher", "lave-vaisselle", "Spülmaschine", "astianpesukone", "lavastoviglie", "máquina de lavar loiça", "mașină de spălat vase"),
        item("coffee_maker", "appliances", "cafetera", "coffee maker", "cafetière", "Kaffeemaschine", "kahvinkeitin", "caffettiera", "máquina de café", "espressor"),
        item("food_processor", "appliances", "robot de cocina", "food processor", "robot de cuisine", "Küchenmaschine", "keittiökone", "robot da cucina", "robot de cozinha", "robot de bucătărie"),

        item("iron", "appliances", "plancha", "iron", "fer à repasser", "Bügeleisen", "silitysrauta", "ferro da stiro", "ferro de engomar", "fier de călcat"),
        item("vacuum_cleaner", "appliances", "aspiradora", "vacuum cleaner", "aspirateur", "Staubsauger", "imuri", "aspirapolvere", "aspirador", "aspirator"),
        item("hair_dryer", "appliances", "secador", "hair dryer", "sèche-cheveux", "Föhn", "hiustenkuivaaja", "asciugacapelli", "secador de cabelo", "uscător de păr"),
        item("fan", "appliances", "ventilador", "fan", "ventilateur", "Ventilator", "tuuletin", "ventilatore", "ventoinha", "ventilator"),
        item("pressure_cooker", "appliances", "olla a presión", "pressure cooker", "autocuiseur", "Schnellkochtopf", "painekeitin", "pentola a pressione", "panela de pressão", "oală sub presiune"),

        // Means of transport
        item("car", "transport", "coche", "car", "voiture", "Auto", "auto", "automobile", "carro", "mașină"),
        item("bicycle", "transport", "bicicleta", "bicycle", "vélo", "Fahrrad", "polkupyörä", "bicicletta", "bicicleta", "bicicletă"),
        item("bus", "transport", "autobús", "bus", "bus", "Bus", "bussi", "autobus", "autocarro", "autobuz"),
        item("train", "transport", "tren", "train", "train", "Zug", "juna", "treno", "comboio", "tren"),
        item("airplane", "transport", "avión", "airplane", "avion", "Flugzeug", "lentokone", "aereo", "avião", "avion"),
        item("boat", "transport", "barco", "boat", "bateau", "Boot", "vene", "barca", "barco", "barcă"),
        item("motorcycle", "transport", "moto", "motorcycle", "moto", "Motorrad", "moottoripyörä", "moto", "mota", "motocicletă"),
        item("truck", "transport", "camión", "truck", "camion", "Lastwagen", "kuorma-auto", "camion", "camião", "camion"),
        item("taxi", "transport", "taxi", "taxi", "taxi", "Taxi", "taksi", "taxi", "táxi", "taxi"),
        item("tram", "transport", "tranvía", "tram", "tramway", "Straßenbahn", "raitiovaunu", "tram", "elétrico", "tramvai"),

        item("scooter", "transport", "patinete", "scooter", "trottinette", "Roller", "potkulauta", "monopattino", "trotinete", "trotinetă"),
        item("subway", "transport", "metro", "subway", "métro", "U-Bahn", "metro", "metropolitana", "metro", "metrou"),
        item("helicopter", "transport", "helicóptero", "helicopter", "hélicoptère", "Hubschrauber", "helikopteri", "elicottero", "helicóptero", "elicopter"),
        item("ambulance", "transport", "ambulancia", "ambulance", "ambulance", "Krankenwagen", "ambulanssi", "ambulanza", "ambulância", "ambulanță"),
        item("van", "transport", "furgoneta", "van", "camionnette", "Transporter", "pakettiauto", "furgone", "carrinha", "dubă"),

        // Animals
        item("cat", "animals", "gato", "cat", "chat", "Katze", "kissa", "gatto", "gato", "pisică"),
        item("dog", "animals", "perro", "dog", "chien", "Hund", "koira", "cane", "cão", "câine"),
        item("hamster", "animals", "hámster", "hamster", "hamster", "Hamster", "hamsteri", "criceto", "hamster", "hamster"),
        item("bird", "animals", "pájaro", "bird", "oiseau", "Vogel", "lintu", "uccello", "pássaro", "pasăre"),
        item("pig", "animals", "cerdo", "pig", "cochon", "Schwein", "sika", "maiale", "porco", "porc"),
        item("cow", "animals", "vaca", "cow", "vache", "Kuh", "lehmä", "mucca", "vaca", "vacă"),
        item("bull", "animals", "toro", "bull", "taureau", "Stier", "härkä", "toro", "touro", "taur"),
        item("sheep", "animals", "oveja", "sheep", "mouton", "Schaf", "lammas", "pecora", "ovelha", "oaie"),
        item("duck", "animals", "pato", "duck", "canard", "Ente", "ankka", "anatra", "pato", "rață"),
        item("chicken", "animals", "gallina", "chicken", "poule", "Huhn", "kana", "gallina", "galinha", "găină"),
        item("horse", "animals", "caballo", "horse", "cheval", "Pferd", "hevonen", "cavallo", "cavalo", "cal"),
        item("rabbit", "animals", "conejo", "rabbit", "lapin", "Kaninchen", "kani", "coniglio", "coelho", "iepure"),
        item("goat", "animals", "cabra", "goat", "chèvre", "Ziege", "vuohi", "capra", "cabra", "capră"),
        item("turkey", "animals", "pavo", "turkey", "dinde", "Truthahn", "kalkkuna", "tacchino", "peru", "curcan"),
        item("goose", "animals", "oca", "goose", "oie", "Gans", "hanhi", "oca", "ganso", "gâscă"),
    )

    fun itemsIn(categoryId: String): List<Item> =
        if (categoryId == MIX) items else items.filter { it.category == categoryId }

    fun category(id: String): Category = categories.first { it.id == id }

    fun categoryName(category: Category, lang: String): String =
        category.names[lang] ?: category.names.getValue("en")

    fun itemName(item: Item, lang: String): String =
        item.names[lang] ?: item.names.getValue("en")

    /** Every answer the player may give for [item] in [lang]: the name plus its synonyms. */
    fun acceptedAnswers(item: Item, lang: String): List<String> =
        listOf(itemName(item, lang)) + SYNONYMS[item.id]?.get(lang).orEmpty()

    private fun names(
        es: String, en: String, fr: String, de: String,
        fi: String, it: String, pt: String, ro: String,
    ): Map<String, String> = mapOf(
        "es" to es, "en" to en, "fr" to fr, "de" to de,
        "fi" to fi, "it" to it, "pt" to pt, "ro" to ro,
    )

    /** Items take the names in the order of [LANGUAGES]. */
    private fun item(
        id: String, category: String,
        es: String, en: String, fr: String, de: String,
        fi: String, it: String, pt: String, ro: String,
    ): Item = Item(id, category, names(es, en, fr, de, fi, it, pt, ro))
}

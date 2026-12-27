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

package uk.org.ndovu.valuedash.ui.util

/** Texts for the product screen and shop session (v1.2). FR, DE, LB and ET should be reviewed by a native speaker. */
object S2 {
    private val en = mapOf(
        "view_prices" to "See prices for this product",
        "shop_session" to "Add prices in a shop",
        "cheapest_near" to "Cheapest near you", "cheapest_now" to "Cheapest current price", "no_current" to "No current price yet.",
        "at" to "at", "per_kg" to "/ kg", "per_l" to "/ litre", "per_item" to "/ item",
        "today" to "today", "yesterday" to "yesterday", "days_ago" to "%d days ago", "weeks_ago" to "%d weeks ago", "months_ago" to "%d months ago",
        "stale" to "over 90 days old", "confirmed" to "confirmed %d×",
        "still" to "Still %s", "thanks_confirm" to "Thanks — confirmed!", "report" to "Report", "report_title" to "What is wrong?",
        "rep_wrong_price" to "Wrong price", "rep_wrong_product" to "Wrong product", "rep_wrong_shop" to "Wrong shop", "rep_other" to "Something else",
        "thanks_report" to "Thanks — a moderator will look at it.",
        "shops" to "Prices in each shop", "nutrition" to "Nutrition per 100 g", "no_nutrition" to "No nutrition values yet.",
        "photo_label" to "Photograph the nutrition label", "check_label" to "Check the values from the label",
        "check_label_help" to "Correct anything the camera misread. Leave a field empty if it isn't on the label. The photo stays on your phone — only the values you save are sent.",
        "save" to "Save", "cancel" to "Cancel", "saved" to "Saved — thank you!", "confirm_values" to "I checked — the label says this",
        "label_none" to "Couldn't read a nutrition table. Try again closer, with good light.",
        "energy_kj" to "Energy (kJ)", "energy_kcal" to "Energy (kcal)", "fat" to "Fat", "sat_fat" to "of which saturates", "carbs" to "Carbohydrate",
        "sugars" to "of which sugars", "fibre" to "Fibre", "protein" to "Protein", "salt" to "Salt",
        "healthier" to "Healthier choices for a similar price", "back" to "Back",
        "which_shop" to "Which shop are you in?", "find_shops" to "Find shops near me", "type_shop" to "Or type the shop name", "use" to "Use",
        "change_shop" to "Change shop", "in_shop" to "You are in %s",
        "scan_next" to "Point the camera at a barcode", "read_label" to "Read price from shelf label", "label_read" to "Price read from the label — please check it.",
        "label_failed" to "Couldn't read a price — type it instead.",
        "barcode" to "Barcode", "go" to "OK", "price" to "Price", "offer" to "Special offer", "name" to "Product name", "add" to "Add",
        "last_here" to "Last price here: %s (%s)", "elsewhere" to "Cheapest elsewhere: %s at %s", "new_product" to "New product — please type its name",
        "to_send" to "To send", "send_n" to "Send %d price(s)", "sent_n" to "%d price(s) saved — thank you!", "sent" to "sent",
        "check_price" to "Very different from the usual price (about %s). Is it right?", "yes_right" to "Yes, it's right",
        "offline_kept" to "No connection — your prices are kept until you send again.",
        "wanted" to "Prices wanted here", "want_old" to "price here is old", "want_missing" to "priced in %d other shop(s)", "want_only" to "only priced at %s",
        "team" to "Class or team code", "team_ok" to "Team: %s", "team_unknown" to "Unknown code — check it with your teacher.", "team_help" to "Your teacher gives you this code. Enter it once: your prices then count towards your class total. Nobody can see who added which price.",
        "impact" to "Your prices were looked at %d times this week."
    )
    private val fr = mapOf(
        "view_prices" to "Voir les prix de ce produit", "shop_session" to "Ajouter des prix en magasin",
        "cheapest_near" to "Le moins cher près de toi", "cheapest_now" to "Prix actuel le plus bas", "no_current" to "Pas encore de prix actuel.",
        "at" to "chez", "per_kg" to "/ kg", "per_l" to "/ litre", "per_item" to "/ pièce",
        "today" to "aujourd’hui", "yesterday" to "hier", "days_ago" to "il y a %d jours", "weeks_ago" to "il y a %d semaines", "months_ago" to "il y a %d mois",
        "stale" to "plus de 90 jours", "confirmed" to "confirmé %d×",
        "still" to "Toujours %s", "thanks_confirm" to "Merci — confirmé !", "report" to "Signaler", "report_title" to "Quel est le problème ?",
        "rep_wrong_price" to "Mauvais prix", "rep_wrong_product" to "Mauvais produit", "rep_wrong_shop" to "Mauvais magasin", "rep_other" to "Autre chose",
        "thanks_report" to "Merci — un modérateur va regarder.",
        "shops" to "Prix dans chaque magasin", "nutrition" to "Valeurs pour 100 g", "no_nutrition" to "Pas encore de valeurs nutritionnelles.",
        "photo_label" to "Photographier le tableau nutritionnel", "check_label" to "Vérifie les valeurs de l’étiquette",
        "check_label_help" to "Corrige ce que la caméra a mal lu. Laisse vide ce qui n’est pas sur l’étiquette. La photo reste sur ton téléphone — seules les valeurs enregistrées sont envoyées.",
        "save" to "Enregistrer", "cancel" to "Annuler", "saved" to "Enregistré — merci !", "confirm_values" to "J’ai vérifié — c’est sur l’étiquette",
        "label_none" to "Tableau nutritionnel illisible. Réessaie plus près, avec une bonne lumière.",
        "energy_kj" to "Énergie (kJ)", "energy_kcal" to "Énergie (kcal)", "fat" to "Matières grasses", "sat_fat" to "dont saturés", "carbs" to "Glucides",
        "sugars" to "dont sucres", "fibre" to "Fibres", "protein" to "Protéines", "salt" to "Sel",
        "healthier" to "Choix plus sains pour un prix similaire", "back" to "Retour",
        "which_shop" to "Dans quel magasin es-tu ?", "find_shops" to "Trouver des magasins proches", "type_shop" to "Ou tape le nom du magasin", "use" to "Utiliser",
        "change_shop" to "Changer de magasin", "in_shop" to "Tu es chez %s",
        "scan_next" to "Vise un code-barres avec la caméra", "read_label" to "Lire le prix sur l’étiquette du rayon", "label_read" to "Prix lu sur l’étiquette — vérifie-le.",
        "label_failed" to "Prix illisible — tape-le.",
        "barcode" to "Code-barres", "go" to "OK", "price" to "Prix", "offer" to "Promotion", "name" to "Nom du produit", "add" to "Ajouter",
        "last_here" to "Dernier prix ici : %s (%s)", "elsewhere" to "Le moins cher ailleurs : %s chez %s", "new_product" to "Nouveau produit — tape son nom",
        "to_send" to "À envoyer", "send_n" to "Envoyer %d prix", "sent_n" to "%d prix enregistré(s) — merci !", "sent" to "envoyé",
        "check_price" to "Très différent du prix habituel (environ %s). Est-ce correct ?", "yes_right" to "Oui, c’est correct",
        "offline_kept" to "Pas de connexion — tes prix sont gardés jusqu’au prochain envoi.",
        "wanted" to "Prix recherchés ici", "want_old" to "le prix ici est ancien", "want_missing" to "prix dans %d autre(s) magasin(s)", "want_only" to "prix seulement chez %s",
        "team" to "Code de classe ou d’équipe", "team_ok" to "Équipe : %s", "team_unknown" to "Code inconnu — vérifie-le avec ton enseignant.", "team_help" to "Ton enseignant te donne ce code. Saisis-le une fois : tes prix comptent alors pour le total de ta classe. Personne ne peut voir qui a ajouté quel prix.",
        "impact" to "Tes prix ont été consultés %d fois cette semaine."
    )
    private val de = mapOf(
        "view_prices" to "Preise für dieses Produkt ansehen", "shop_session" to "Preise im Geschäft erfassen",
        "cheapest_near" to "Am günstigsten in deiner Nähe", "cheapest_now" to "Günstigster aktueller Preis", "no_current" to "Noch kein aktueller Preis.",
        "at" to "bei", "per_kg" to "/ kg", "per_l" to "/ Liter", "per_item" to "/ Stück",
        "today" to "heute", "yesterday" to "gestern", "days_ago" to "vor %d Tagen", "weeks_ago" to "vor %d Wochen", "months_ago" to "vor %d Monaten",
        "stale" to "älter als 90 Tage", "confirmed" to "%d× bestätigt",
        "still" to "Immer noch %s", "thanks_confirm" to "Danke — bestätigt!", "report" to "Melden", "report_title" to "Was stimmt nicht?",
        "rep_wrong_price" to "Falscher Preis", "rep_wrong_product" to "Falsches Produkt", "rep_wrong_shop" to "Falsches Geschäft", "rep_other" to "Etwas anderes",
        "thanks_report" to "Danke — es wird geprüft.",
        "shops" to "Preise in jedem Geschäft", "nutrition" to "Nährwerte pro 100 g", "no_nutrition" to "Noch keine Nährwerte.",
        "photo_label" to "Nährwerttabelle fotografieren", "check_label" to "Werte vom Etikett prüfen",
        "check_label_help" to "Korrigiere, was die Kamera falsch gelesen hat. Lass Felder leer, die nicht auf dem Etikett stehen. Das Foto bleibt auf deinem Handy — nur die gespeicherten Werte werden gesendet.",
        "save" to "Speichern", "cancel" to "Abbrechen", "saved" to "Gespeichert — danke!", "confirm_values" to "Geprüft — so steht es auf dem Etikett",
        "label_none" to "Keine Nährwerttabelle erkannt. Versuch es näher und mit gutem Licht.",
        "energy_kj" to "Brennwert (kJ)", "energy_kcal" to "Brennwert (kcal)", "fat" to "Fett", "sat_fat" to "davon gesättigte", "carbs" to "Kohlenhydrate",
        "sugars" to "davon Zucker", "fibre" to "Ballaststoffe", "protein" to "Eiweiß", "salt" to "Salz",
        "healthier" to "Gesündere Alternativen zum ähnlichen Preis", "back" to "Zurück",
        "which_shop" to "In welchem Geschäft bist du?", "find_shops" to "Geschäfte in der Nähe finden", "type_shop" to "Oder Namen des Geschäfts eingeben", "use" to "Übernehmen",
        "change_shop" to "Geschäft wechseln", "in_shop" to "Du bist bei %s",
        "scan_next" to "Kamera auf einen Barcode richten", "read_label" to "Preis vom Regaletikett lesen", "label_read" to "Preis vom Etikett gelesen — bitte prüfen.",
        "label_failed" to "Kein Preis erkannt — bitte eintippen.",
        "barcode" to "Barcode", "go" to "OK", "price" to "Preis", "offer" to "Angebot", "name" to "Produktname", "add" to "Hinzufügen",
        "last_here" to "Letzter Preis hier: %s (%s)", "elsewhere" to "Anderswo am günstigsten: %s bei %s", "new_product" to "Neues Produkt — bitte Namen eingeben",
        "to_send" to "Zu senden", "send_n" to "%d Preis(e) senden", "sent_n" to "%d Preis(e) gespeichert — danke!", "sent" to "gesendet",
        "check_price" to "Weicht stark vom üblichen Preis ab (etwa %s). Stimmt das?", "yes_right" to "Ja, stimmt",
        "offline_kept" to "Keine Verbindung — deine Preise bleiben bis zum nächsten Senden gespeichert.",
        "wanted" to "Hier gesuchte Preise", "want_old" to "Preis hier ist alt", "want_missing" to "Preis in %d anderen Geschäft(en)", "want_only" to "nur bei %s erfasst",
        "team" to "Klassen- oder Team-Code", "team_ok" to "Team: %s", "team_unknown" to "Unbekannter Code — frag deine Lehrkraft.", "team_help" to "Deine Lehrkraft gibt dir diesen Code. Gib ihn einmal ein: Deine Preise zählen dann für die Summe deiner Klasse. Niemand sieht, wer welchen Preis eingetragen hat.",
        "impact" to "Deine Preise wurden diese Woche %d-mal angesehen."
    )
    private val lb = mapOf(
        "view_prices" to "Präisser fir dëse Produit kucken", "shop_session" to "Präisser am Buttek aginn",
        "cheapest_near" to "Am bëllegsten an denger Géigend", "cheapest_now" to "Bëllegsten aktuelle Präis", "no_current" to "Nach keen aktuelle Präis.",
        "at" to "bei", "per_kg" to "/ kg", "per_l" to "/ Liter", "per_item" to "/ Stéck",
        "today" to "haut", "yesterday" to "gëschter", "days_ago" to "virun %d Deeg", "weeks_ago" to "virun %d Wochen", "months_ago" to "virun %d Méint",
        "stale" to "méi al wéi 90 Deeg", "confirmed" to "%d× bestätegt",
        "still" to "Ëmmer nach %s", "thanks_confirm" to "Merci — bestätegt!", "report" to "Mellen", "report_title" to "Wat stëmmt net?",
        "rep_wrong_price" to "Falsche Präis", "rep_wrong_product" to "Falsche Produit", "rep_wrong_shop" to "Falsche Buttek", "rep_other" to "Eppes anescht",
        "thanks_report" to "Merci — e Moderator kuckt sech dat un.",
        "shops" to "Präisser an all Buttek", "nutrition" to "Nährwäerter pro 100 g", "no_nutrition" to "Nach keng Nährwäerter.",
        "photo_label" to "Nährwäerttabell fotograféieren", "check_label" to "Wäerter vum Etikett iwwerpréiwen",
        "check_label_help" to "Verbesser, wat d’Kamera falsch gelies huet. Looss eidel, wat net um Etikett steet. D’Foto bleift op dengem Handy — just déi gespäichert Wäerter ginn geschéckt.",
        "save" to "Späicheren", "cancel" to "Ofbriechen", "saved" to "Gespäichert — merci!", "confirm_values" to "Iwwerpréift — sou steet et um Etikett",
        "label_none" to "Keng Nährwäerttabell erkannt. Probéier méi no a mat gudder Luucht.",
        "energy_kj" to "Energie (kJ)", "energy_kcal" to "Energie (kcal)", "fat" to "Fett", "sat_fat" to "dovu gesättegt", "carbs" to "Kuelenhydrater",
        "sugars" to "dovun Zocker", "fibre" to "Fibren", "protein" to "Protein", "salt" to "Salz",
        "healthier" to "Méi gesond Alternativen fir en ähnleche Präis", "back" to "Zréck",
        "which_shop" to "A wéi engem Buttek bass du?", "find_shops" to "Butteker an der Géigend fannen", "type_shop" to "Oder den Numm vum Buttek aginn", "use" to "Iwwerhuelen",
        "change_shop" to "Buttek wiesselen", "in_shop" to "Du bass bei %s",
        "scan_next" to "Kamera op e Barcode riichten", "read_label" to "Präis vum Regaletikett liesen", "label_read" to "Präis vum Etikett gelies — kuck w.e.g. no.",
        "label_failed" to "Kee Präis erkannt — gëff en an.",
        "barcode" to "Barcode", "go" to "OK", "price" to "Präis", "offer" to "Offer", "name" to "Numm vum Produit", "add" to "Derbäisetzen",
        "last_here" to "Leschte Präis hei: %s (%s)", "elsewhere" to "Soss am bëllegsten: %s bei %s", "new_product" to "Neie Produit — gëff den Numm an",
        "to_send" to "Ze schécken", "send_n" to "%d Präis(er) schécken", "sent_n" to "%d Präis(er) gespäichert — merci!", "sent" to "geschéckt",
        "check_price" to "Ganz anescht wéi de gewéinleche Präis (ongeféier %s). Stëmmt dat?", "yes_right" to "Jo, stëmmt",
        "offline_kept" to "Keng Verbindung — deng Präisser bleiwe bis zum nächste Schécken gespäichert.",
        "wanted" to "Präisser déi hei gesicht ginn", "want_old" to "Präis hei ass al", "want_missing" to "Präis an %d anere Buttek(en)", "want_only" to "just bei %s aginn",
        "team" to "Klassen- oder Team-Code", "team_ok" to "Team: %s", "team_unknown" to "Onbekannte Code — fro däi Schoulmeeschter.", "team_help" to "Däi Schoulmeeschter gëtt dir dëse Code. Gëff en eemol an: deng Präisser zielen dann fir den Total vun denger Klass. Keen gesäit, wien wéi ee Präis aginn huet.",
        "impact" to "Deng Präisser goufen dës Woch %d Mol ugekuckt."
    )
    private val et = mapOf(
        "view_prices" to "Vaata selle toote hindu", "shop_session" to "Lisa hinnad poes",
        "cheapest_near" to "Odavaim sinu lähedal", "cheapest_now" to "Odavaim praegune hind", "no_current" to "Praegust hinda veel pole.",
        "at" to "poes", "per_kg" to "/ kg", "per_l" to "/ liiter", "per_item" to "/ tk",
        "today" to "täna", "yesterday" to "eile", "days_ago" to "%d päeva tagasi", "weeks_ago" to "%d nädalat tagasi", "months_ago" to "%d kuud tagasi",
        "stale" to "üle 90 päeva vana", "confirmed" to "kinnitatud %d×",
        "still" to "Endiselt %s", "thanks_confirm" to "Aitäh — kinnitatud!", "report" to "Teata", "report_title" to "Mis on valesti?",
        "rep_wrong_price" to "Vale hind", "rep_wrong_product" to "Vale toode", "rep_wrong_shop" to "Vale pood", "rep_other" to "Midagi muud",
        "thanks_report" to "Aitäh — moderaator vaatab selle üle.",
        "shops" to "Hinnad igas poes", "nutrition" to "Toiteväärtus 100 g kohta", "no_nutrition" to "Toiteväärtusi veel pole.",
        "photo_label" to "Pildista toitumisalase teabe tabelit", "check_label" to "Kontrolli sildi väärtusi",
        "check_label_help" to "Paranda, mida kaamera valesti luges. Jäta tühjaks, mida sildil pole. Foto jääb sinu telefoni — saadetakse ainult salvestatud väärtused.",
        "save" to "Salvesta", "cancel" to "Tühista", "saved" to "Salvestatud — aitäh!", "confirm_values" to "Kontrollisin — sildil on nii",
        "label_none" to "Tabelit ei õnnestunud lugeda. Proovi lähemalt ja hea valgusega.",
        "energy_kj" to "Energia (kJ)", "energy_kcal" to "Energia (kcal)", "fat" to "Rasvad", "sat_fat" to "millest küllastunud", "carbs" to "Süsivesikud",
        "sugars" to "millest suhkrud", "fibre" to "Kiudained", "protein" to "Valgud", "salt" to "Sool",
        "healthier" to "Tervislikumad valikud sarnase hinnaga", "back" to "Tagasi",
        "which_shop" to "Millises poes sa oled?", "find_shops" to "Leia lähedal olevad poed", "type_shop" to "Või sisesta poe nimi", "use" to "Kasuta",
        "change_shop" to "Vaheta poodi", "in_shop" to "Oled poes %s",
        "scan_next" to "Suuna kaamera ribakoodile", "read_label" to "Loe hind riiulisildilt", "label_read" to "Hind loeti sildilt — kontrolli seda.",
        "label_failed" to "Hinda ei õnnestunud lugeda — sisesta see.",
        "barcode" to "Ribakood", "go" to "OK", "price" to "Hind", "offer" to "Pakkumine", "name" to "Toote nimi", "add" to "Lisa",
        "last_here" to "Viimane hind siin: %s (%s)", "elsewhere" to "Mujal odavaim: %s poes %s", "new_product" to "Uus toode — sisesta nimi",
        "to_send" to "Saatmiseks", "send_n" to "Saada %d hinda", "sent_n" to "%d hinda salvestatud — aitäh!", "sent" to "saadetud",
        "check_price" to "Erineb tavalisest hinnast palju (umbes %s). Kas see on õige?", "yes_right" to "Jah, on õige",
        "offline_kept" to "Ühendus puudub — hinnad jäävad alles järgmise saatmiseni.",
        "wanted" to "Siin otsitavad hinnad", "want_old" to "hind siin on vana", "want_missing" to "hind %d teises poes", "want_only" to "hind ainult poes %s",
        "team" to "Klassi või meeskonna kood", "team_ok" to "Meeskond: %s", "team_unknown" to "Tundmatu kood — küsi õpetajalt.", "team_help" to "Selle koodi annab sulle õpetaja. Sisesta see üks kord: sinu hinnad lähevad siis klassi kokkuvõttesse. Keegi ei näe, kes millise hinna lisas.",
        "impact" to "Sinu hindu vaadati sel nädalal %d korda."
    )

    fun t(key: String, lang: AppLanguage): String {
        val map = when (lang) {
            AppLanguage.EN -> en
            AppLanguage.FR -> fr
            AppLanguage.DE -> de
            AppLanguage.ET -> et
            AppLanguage.LB -> lb
        }
        return map[key] ?: en[key] ?: key
    }

    fun f(key: String, lang: AppLanguage, vararg args: Any): String = String.format(t(key, lang), *args)

    fun age(days: Int?, lang: AppLanguage): String = when {
        days == null -> ""
        days == 0 -> t("today", lang)
        days == 1 -> t("yesterday", lang)
        days < 14 -> f("days_ago", lang, days)
        days < 60 -> f("weeks_ago", lang, (days + 3) / 7)
        else -> f("months_ago", lang, (days + 15) / 30)
    }

    fun money(v: Double, currency: String = "EUR"): String {
        val symbol = when (currency) { "EUR" -> "€"; "GBP" -> "£"; "USD" -> "$"; else -> "$currency " }
        return symbol + String.format(java.util.Locale.US, "%.2f", v)
    }
}

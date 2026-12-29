package uk.org.ndovu.valuedash.ui.util

import java.util.Locale

/**
 * Texts added in ValueDash 1.4.2 (fixes from the PrimeTestLab report Nº 13407).
 * FR, DE, LB and ET should be reviewed by a native speaker.
 */
object S3 {
    private val en = mapOf(
        "loc_not_found" to "We couldn’t find “%s”. Check the spelling, or try a nearby town or a postcode.",
        "loc_offline" to "We couldn’t look up that place. Check your internet connection and try again.",
        "gps_none" to "Your phone hasn’t found its position yet. Try again in a moment, or type your town below.",
        "dup_item" to "“%s” is already in your basket.",
        "save_title" to "Save this shopping list",
        "save_text" to "Give the list a name so you can tell your lists apart, for example “Weekly shop” or “Party”.",
        "save_label" to "List name",
        "save_btn" to "Save list",
        "save_default" to "List of %d items",
        "cancel" to "Cancel",
        "none_title" to "No prices found nearby yet",
        "none_body" to "Nobody has logged prices for %1\$s within %2\$d km of %3\$s yet.",
        "none_checking" to "Looking for the nearest shop with prices…",
        "none_nearest" to "The nearest shop with community prices is %1\$s, about %2\$d km away.",
        "none_far" to "There are no shops with community prices near this area yet.",
        "none_wider" to "Search within %d km",
        "none_help" to "You can help: add the prices you see next time you shop, and they will show up for everyone.",
        "none_add" to "Add prices in a shop"
    )
    private val fr = mapOf(
        "loc_not_found" to "Nous n’avons pas trouvé « %s ». Vérifie l’orthographe ou essaie une ville proche ou un code postal.",
        "loc_offline" to "Impossible de rechercher ce lieu. Vérifie ta connexion internet et réessaie.",
        "gps_none" to "Ton téléphone n’a pas encore trouvé sa position. Réessaie dans un instant ou tape ta ville ci-dessous.",
        "dup_item" to "« %s » est déjà dans ton panier.",
        "save_title" to "Enregistrer cette liste de courses",
        "save_text" to "Donne un nom à la liste pour reconnaître tes listes, par exemple « Courses de la semaine » ou « Fête ».",
        "save_label" to "Nom de la liste",
        "save_btn" to "Enregistrer",
        "save_default" to "Liste de %d articles",
        "cancel" to "Annuler",
        "none_title" to "Pas encore de prix à proximité",
        "none_body" to "Personne n’a encore enregistré de prix pour %1\$s à moins de %2\$d km de %3\$s.",
        "none_checking" to "Recherche du magasin le plus proche avec des prix…",
        "none_nearest" to "Le magasin le plus proche avec des prix de la communauté est %1\$s, à environ %2\$d km.",
        "none_far" to "Il n’y a pas encore de magasin avec des prix de la communauté près de cette zone.",
        "none_wider" to "Chercher dans un rayon de %d km",
        "none_help" to "Tu peux aider : ajoute les prix que tu vois lors de tes prochaines courses, ils seront visibles par tous.",
        "none_add" to "Ajouter des prix en magasin"
    )
    private val de = mapOf(
        "loc_not_found" to "Wir konnten „%s“ nicht finden. Prüfe die Schreibweise oder versuche einen Nachbarort oder eine Postleitzahl.",
        "loc_offline" to "Der Ort konnte nicht gesucht werden. Prüfe deine Internetverbindung und versuche es noch einmal.",
        "gps_none" to "Dein Handy hat seine Position noch nicht gefunden. Versuche es gleich noch einmal oder gib unten deinen Ort ein.",
        "dup_item" to "„%s“ ist schon in deinem Warenkorb.",
        "save_title" to "Diese Einkaufsliste speichern",
        "save_text" to "Gib der Liste einen Namen, damit du deine Listen auseinanderhalten kannst, z. B. „Wocheneinkauf“ oder „Party“.",
        "save_label" to "Name der Liste",
        "save_btn" to "Liste speichern",
        "save_default" to "Liste mit %d Artikeln",
        "cancel" to "Abbrechen",
        "none_title" to "In der Nähe noch keine Preise",
        "none_body" to "Im Umkreis von %2\$d km um %3\$s hat noch niemand Preise für %1\$s eingetragen.",
        "none_checking" to "Suche das nächste Geschäft mit Preisen…",
        "none_nearest" to "Das nächste Geschäft mit Community-Preisen ist %1\$s, etwa %2\$d km entfernt.",
        "none_far" to "In der Nähe dieser Gegend gibt es noch keine Geschäfte mit Community-Preisen.",
        "none_wider" to "Im Umkreis von %d km suchen",
        "none_help" to "Du kannst helfen: Trag beim nächsten Einkauf die Preise ein, die du siehst – dann sehen sie alle.",
        "none_add" to "Preise im Geschäft eintragen"
    )
    private val lb = mapOf(
        "loc_not_found" to "Mir hunn „%s“ net fonnt. Kuck d’Schreifweis no, oder probéier eng Uertschaft an der Géigend oder eng Postleitzuel.",
        "loc_offline" to "Mir konnten déi Plaz net sichen. Kuck deng Internetverbindung a probéier nach eng Kéier.",
        "gps_none" to "Däin Handy huet seng Positioun nach net fonnt. Probéier gläich nach eng Kéier, oder gëff ënnen deng Uertschaft an.",
        "dup_item" to "„%s“ ass schonn an dengem Kuerf.",
        "save_title" to "Dës Akafslëscht späicheren",
        "save_text" to "Gëff der Lëscht en Numm, fir deng Lëschten auserneen ze halen, z. B. „Wochenakaf“ oder „Party“.",
        "save_label" to "Numm vun der Lëscht",
        "save_btn" to "Lëscht späicheren",
        "save_default" to "Lëscht mat %d Saachen",
        "cancel" to "Ofbriechen",
        "none_title" to "An der Géigend nach keng Präisser",
        "none_body" to "Am Ëmkrees vun %2\$d km ëm %3\$s huet nach keen Präisser fir %1\$s aginn.",
        "none_checking" to "Sichen de nooste Buttek mat Präisser…",
        "none_nearest" to "De nooste Buttek mat Communautéspräisser ass %1\$s, ongeféier %2\$d km ewech.",
        "none_far" to "An der Géigend vun dëser Plaz gëtt et nach keng Butteker mat Communautéspräisser.",
        "none_wider" to "Am Ëmkrees vun %d km sichen",
        "none_help" to "Du kanns hëllefen: gëff beim nächsten Akaf d’Präisser an, déi s du gesäis – da gesinn se all.",
        "none_add" to "Präisser am Buttek aginn"
    )
    private val et = mapOf(
        "loc_not_found" to "Me ei leidnud kohta „%s“. Kontrolli õigekirja või proovi lähedalasuvat linna või postiindeksit.",
        "loc_offline" to "Seda kohta ei õnnestunud otsida. Kontrolli internetiühendust ja proovi uuesti.",
        "gps_none" to "Sinu telefon pole veel oma asukohta leidnud. Proovi kohe uuesti või sisesta allpool oma linn.",
        "dup_item" to "„%s“ on juba sinu ostukorvis.",
        "save_title" to "Salvesta see ostunimekiri",
        "save_text" to "Anna nimekirjale nimi, et neid eristada, näiteks „Nädala sisseost“ või „Pidu“.",
        "save_label" to "Nimekirja nimi",
        "save_btn" to "Salvesta nimekiri",
        "save_default" to "Nimekiri, %d toodet",
        "cancel" to "Tühista",
        "none_title" to "Lähedal pole veel hindu",
        "none_body" to "Keegi pole veel lisanud hindu toodetele %1\$s %2\$d km raadiuses kohast %3\$s.",
        "none_checking" to "Otsin lähimat poodi, kus on hinnad…",
        "none_nearest" to "Lähim pood kogukonna hindadega on %1\$s, umbes %2\$d km kaugusel.",
        "none_far" to "Selle piirkonna lähedal pole veel ühtegi poodi kogukonna hindadega.",
        "none_wider" to "Otsi %d km raadiuses",
        "none_help" to "Saad aidata: lisa järgmisel ostukorral nähtud hinnad ja need on kõigile nähtavad.",
        "none_add" to "Lisa hinnad poes"
    )

    private fun map(l: AppLanguage) = when (l) {
        AppLanguage.EN -> en; AppLanguage.FR -> fr; AppLanguage.DE -> de; AppLanguage.LB -> lb; AppLanguage.ET -> et
    }

    fun t(key: String, l: AppLanguage): String = map(l)[key] ?: en[key] ?: key
    fun f(key: String, l: AppLanguage, vararg args: Any): String = String.format(Locale.ROOT, t(key, l), *args)
}

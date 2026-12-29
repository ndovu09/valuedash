package uk.org.ndovu.valuedash.ui.dialogs

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import uk.org.ndovu.valuedash.ui.util.AppLanguage

/** Address of the ValueDash part of the privacy policy. */
const val PRIVACY_POLICY_URL = "https://ndovu.org.uk/soundbrief/privacy.html#valuedash"

/**
 * Short privacy notes shown in the app (welcome screen and the shield button on the main screen).
 * They summarise Section 2 of the privacy policy; keep both in step.
 * FR, DE, LB and ET should be reviewed by a native speaker.
 */
object PrivacyText {
    private val en = mapOf(
        "title" to "Your privacy",
        "link" to "How ValueDash uses your data",
        "points" to listOf(
            "No account" to "You need no account. The app makes a random nickname (like User_MT40GE) on your phone and sends it with the prices you add, to stop spam. It is shown publicly only if you switch on the leaderboard.",
            "Prices are public" to "Prices you add are published with the product, the shop and the day. Never type your name or other personal details.",
            "Camera" to "Barcodes and labels are read on your phone (Google ML Kit). Photos are never uploaded — only the numbers you check and save.",
            "Location" to "Used only when you ask, to find shops and prices near you. It is sent to our server ndovu.org.uk, which rounds it to about 100 m and does not keep it, and to OpenStreetMap to name nearby shops. No background tracking.",
            "Look-ups" to "Barcodes go to Open Food Facts and UPCitemdb, and product names to Open Prices and Open Price Engine, to find names and prices. Your searches go to ndovu.org.uk; we count search words, not who searched.",
            "On your phone" to "Your basket, saved lists, settings, fuel figures and team code stay on your phone. Clear the app’s storage or uninstall it to delete them.",
            "No adverts" to "ValueDash shows no adverts and contains no advertising or analytics code.",
            "Questions" to "To have prices removed or ask anything about your data, email j.dyson@orange.fr."
        ),
        "policy" to "Full privacy policy",
        "close" to "Close",
        "loc_title" to "Location access",
        "loc_body" to "ValueDash uses your location to find shops and prices near you and to work out distances and fuel costs. Your position is sent to our server ndovu.org.uk, which rounds it to about 100 m and does not keep it, and to OpenStreetMap to list nearby shops. It is used only while you use the app, never in the background, and we do not link it to you. You can type a town instead.",
        "loc_ok" to "Continue",
        "loc_no" to "Not now"
    )
    private val fr = mapOf(
        "title" to "Ta vie privée",
        "link" to "Comment ValueDash utilise tes données",
        "points" to listOf(
            "Aucun compte" to "Tu n’as besoin d’aucun compte. L’appli crée sur ton téléphone un pseudo aléatoire (comme User_MT40GE) et l’envoie avec les prix que tu ajoutes, pour bloquer le spam. Il n’est affiché publiquement que si tu actives le classement.",
            "Les prix sont publics" to "Les prix que tu ajoutes sont publiés avec le produit, le magasin et le jour. N’écris jamais ton nom ni d’autres données personnelles.",
            "Caméra" to "Les codes-barres et les étiquettes sont lus sur ton téléphone (Google ML Kit). Les photos ne sont jamais envoyées — seulement les chiffres que tu vérifies et enregistres.",
            "Position" to "Utilisée seulement quand tu le demandes, pour trouver les magasins et les prix près de toi. Elle est envoyée à notre serveur ndovu.org.uk, qui l’arrondit à environ 100 m et ne la garde pas, et à OpenStreetMap pour nommer les magasins proches. Aucun suivi en arrière-plan.",
            "Recherches" to "Les codes-barres vont à Open Food Facts et UPCitemdb, et les noms de produits à Open Prices et Open Price Engine, pour trouver noms et prix. Tes recherches vont à ndovu.org.uk ; nous comptons les mots cherchés, pas qui les cherche.",
            "Sur ton téléphone" to "Ton panier, tes listes, tes réglages, tes données de carburant et ton code d’équipe restent sur ton téléphone. Efface les données de l’appli ou désinstalle-la pour les supprimer.",
            "Aucune publicité" to "ValueDash n’affiche aucune publicité et ne contient aucun code publicitaire ni de mesure d’audience.",
            "Questions" to "Pour faire retirer des prix ou poser une question sur tes données, écris à j.dyson@orange.fr."
        ),
        "policy" to "Politique de confidentialité complète",
        "close" to "Fermer",
        "loc_title" to "Accès à la position",
        "loc_body" to "ValueDash utilise ta position pour trouver les magasins et les prix près de toi et calculer les distances et le carburant. Ta position est envoyée à notre serveur ndovu.org.uk, qui l’arrondit à environ 100 m et ne la garde pas, et à OpenStreetMap pour lister les magasins proches. Elle n’est utilisée que pendant que tu te sers de l’appli, jamais en arrière-plan, et nous ne la relions pas à toi. Tu peux aussi taper le nom d’une ville.",
        "loc_ok" to "Continuer",
        "loc_no" to "Pas maintenant"
    )
    private val de = mapOf(
        "title" to "Deine Privatsphäre",
        "link" to "Wie ValueDash deine Daten nutzt",
        "points" to listOf(
            "Kein Konto" to "Du brauchst kein Konto. Die App erzeugt auf deinem Handy einen zufälligen Spitznamen (z. B. User_MT40GE) und sendet ihn mit den Preisen, die du einträgst, um Spam zu stoppen. Er wird nur öffentlich gezeigt, wenn du die Rangliste einschaltest.",
            "Preise sind öffentlich" to "Preise, die du einträgst, werden mit Produkt, Geschäft und Tag veröffentlicht. Gib nie deinen Namen oder andere persönliche Daten ein.",
            "Kamera" to "Barcodes und Etiketten werden auf deinem Handy gelesen (Google ML Kit). Fotos werden nie hochgeladen — nur die Zahlen, die du prüfst und speicherst.",
            "Standort" to "Nur genutzt, wenn du es möchtest, um Geschäfte und Preise in deiner Nähe zu finden. Er wird an unseren Server ndovu.org.uk gesendet, der ihn auf etwa 100 m rundet und nicht speichert, und an OpenStreetMap, um Geschäfte in der Nähe zu benennen. Keine Ortung im Hintergrund.",
            "Abfragen" to "Barcodes gehen an Open Food Facts und UPCitemdb, Produktnamen an Open Prices und Open Price Engine, um Namen und Preise zu finden. Deine Suchen gehen an ndovu.org.uk; wir zählen Suchwörter, nicht wer gesucht hat.",
            "Auf deinem Handy" to "Warenkorb, gespeicherte Listen, Einstellungen, Spritwerte und Team-Code bleiben auf deinem Handy. Lösche die App-Daten oder deinstalliere die App, um sie zu entfernen.",
            "Keine Werbung" to "ValueDash zeigt keine Werbung und enthält keinen Werbe- oder Analysecode.",
            "Fragen" to "Um Preise entfernen zu lassen oder Fragen zu deinen Daten zu stellen, schreib an j.dyson@orange.fr."
        ),
        "policy" to "Vollständige Datenschutzerklärung",
        "close" to "Schließen",
        "loc_title" to "Standortzugriff",
        "loc_body" to "ValueDash nutzt deinen Standort, um Geschäfte und Preise in deiner Nähe zu finden und Entfernungen und Spritkosten zu berechnen. Deine Position wird an unseren Server ndovu.org.uk gesendet, der sie auf etwa 100 m rundet und nicht speichert, und an OpenStreetMap, um Geschäfte in der Nähe aufzulisten. Sie wird nur genutzt, während du die App verwendest, nie im Hintergrund, und wir verknüpfen sie nicht mit dir. Du kannst stattdessen auch einen Ort eingeben.",
        "loc_ok" to "Weiter",
        "loc_no" to "Jetzt nicht"
    )
    private val lb = mapOf(
        "title" to "Deng Privatsphär",
        "link" to "Wéi ValueDash deng Donnéeë benotzt",
        "points" to listOf(
            "Keen Account" to "Du brauchs keen Account. D’App mécht op dengem Handy e zoufällege Spëtznumm (wéi User_MT40GE) a schéckt e mat de Präisser, déi s du agëss, fir Spam ze stoppen. E gëtt just ëffentlech gewisen, wann s du de Classement aschalts.",
            "Präisser sinn ëffentlech" to "Präisser, déi s du agëss, gi mam Produit, dem Buttek an dem Dag publizéiert. Gëff ni däin Numm oder aner perséinlech Donnéeën an.",
            "Kamera" to "Barcoden an Etikette ginn op dengem Handy gelies (Google ML Kit). Fotoe ginn ni eropgelueden — just d’Zuelen, déi s du iwwerpréifs a späichers.",
            "Standuert" to "Just benotzt, wann s du et wëlls, fir Butteker a Präisser no bei dir ze fannen. E gëtt un eise Server ndovu.org.uk geschéckt, deen en op ongeféier 100 m ofrënnt an net behält, an un OpenStreetMap, fir Butteker an der Géigend ze nennen. Keen Tracking am Hannergrond.",
            "Sichen" to "Barcoden ginn un Open Food Facts an UPCitemdb, Produitnimm un Open Prices an Open Price Engine, fir Nimm a Präisser ze fannen. Deng Sichen ginn un ndovu.org.uk; mir zielen d’Sichwierder, net wien gesicht huet.",
            "Op dengem Handy" to "Däi Kuerf, deng Lëschten, deng Astellungen, deng Sprit-Wäerter an däin Team-Code bleiwen op dengem Handy. Läsch d’Donnéeë vun der App oder deinstalléier se, fir alles ze läschen.",
            "Keng Reklamm" to "ValueDash weist keng Reklamm an huet kee Reklamm- oder Analyse-Code.",
            "Froen" to "Fir Präisser läschen ze loossen oder eppes iwwer deng Donnéeën ze froen: j.dyson@orange.fr."
        ),
        "policy" to "Komplett Dateschutzerklärung",
        "close" to "Zoumaachen",
        "loc_title" to "Zougrëff op de Standuert",
        "loc_body" to "ValueDash benotzt däi Standuert, fir Butteker a Präisser no bei dir ze fannen an Distanzen a Spritkäschten ze rechnen. Deng Positioun gëtt un eise Server ndovu.org.uk geschéckt, deen se op ongeféier 100 m ofrënnt an net behält, an un OpenStreetMap, fir Butteker an der Géigend opzelëschten. Se gëtt just benotzt, wärend s du d’App benotz, ni am Hannergrond, a mir verbanne se net mat dir. Du kanns och eng Uertschaft aginn.",
        "loc_ok" to "Weider",
        "loc_no" to "Elo net"
    )
    private val et = mapOf(
        "title" to "Sinu privaatsus",
        "link" to "Kuidas ValueDash sinu andmeid kasutab",
        "points" to listOf(
            "Kontot pole vaja" to "Kontot pole vaja. Rakendus loob sinu telefonis juhusliku hüüdnime (nt User_MT40GE) ja saadab selle koos sinu lisatud hindadega, et rämpsu peatada. Seda näidatakse avalikult ainult siis, kui lülitad edetabeli sisse.",
            "Hinnad on avalikud" to "Sinu lisatud hinnad avaldatakse koos toote, poe ja päevaga. Ära kunagi sisesta oma nime ega muid isikuandmeid.",
            "Kaamera" to "Ribakoodid ja sildid loetakse sinu telefonis (Google ML Kit). Fotosid ei laadita kunagi üles — ainult numbrid, mida sa kontrollid ja salvestad.",
            "Asukoht" to "Kasutatakse ainult siis, kui sa seda soovid, et leida lähedal olevaid poode ja hindu. See saadetakse meie serverisse ndovu.org.uk, mis ümardab selle umbes 100 meetrini ega salvesta seda, ning OpenStreetMapile, et lähedal olevaid poode nimetada. Taustal jälgimist pole.",
            "Päringud" to "Ribakoodid lähevad Open Food Factsi ja UPCitemdb-sse ning tootenimed Open Pricesi ja Open Price Engine’i, et leida nimesid ja hindu. Sinu otsingud lähevad ndovu.org.uk-sse; me loeme otsingusõnu, mitte seda, kes otsis.",
            "Sinu telefonis" to "Sinu ostukorv, salvestatud nimekirjad, seaded, kütuseandmed ja meeskonna kood jäävad sinu telefoni. Nende kustutamiseks tühjenda rakenduse andmed või desinstalli rakendus.",
            "Reklaame pole" to "ValueDash ei näita reklaame ega sisalda reklaami- ega analüütikakoodi.",
            "Küsimused" to "Hindade eemaldamiseks või oma andmete kohta küsimiseks kirjuta aadressil j.dyson@orange.fr."
        ),
        "policy" to "Täielik privaatsuspoliitika",
        "close" to "Sulge",
        "loc_title" to "Juurdepääs asukohale",
        "loc_body" to "ValueDash kasutab sinu asukohta, et leida lähedal olevaid poode ja hindu ning arvutada vahemaid ja kütusekulu. Sinu asukoht saadetakse meie serverisse ndovu.org.uk, mis ümardab selle umbes 100 meetrini ega salvesta seda, ning OpenStreetMapile, et lähedal olevad poed loetleda. Seda kasutatakse ainult rakenduse kasutamise ajal, mitte kunagi taustal, ja me ei seo seda sinuga. Võid ka sisestada linna nime.",
        "loc_ok" to "Jätka",
        "loc_no" to "Mitte praegu"
    )

    private fun map(lang: AppLanguage): Map<String, Any> = when (lang) {
        AppLanguage.EN -> en
        AppLanguage.FR -> fr
        AppLanguage.DE -> de
        AppLanguage.LB -> lb
        AppLanguage.ET -> et
    }

    fun t(key: String, lang: AppLanguage): String = (map(lang)[key] ?: en[key]) as? String ?: key

    @Suppress("UNCHECKED_CAST")
    fun points(lang: AppLanguage): List<Pair<String, String>> = map(lang)["points"] as List<Pair<String, String>>
}

@Composable
fun PrivacyNotesDialog(lang: AppLanguage, onDismiss: () -> Unit) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(PrivacyText.t("title", lang)) },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PrivacyText.points(lang).forEach { (head, body) ->
                    Column {
                        Text(head, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Text(body, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                TextButton(onClick = {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_POLICY_URL)))
                }) { Text(PrivacyText.t("policy", lang)) }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(PrivacyText.t("close", lang)) } }
    )
}

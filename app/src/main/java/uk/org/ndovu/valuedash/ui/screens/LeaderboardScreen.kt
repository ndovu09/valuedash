package uk.org.ndovu.valuedash.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.SwitchDefaults
import androidx.compose.foundation.layout.size
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.selection.toggleable
import uk.org.ndovu.valuedash.data.remote.LeaderboardMeDto
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import uk.org.ndovu.valuedash.data.remote.LeaderboardDto
import uk.org.ndovu.valuedash.data.remote.ValueDashApi
import uk.org.ndovu.valuedash.ui.util.AppLanguage

/** Texts for the leaderboard (v1.4). FR, DE, LB and ET should be reviewed by a native speaker. */
object LB {
    private val en = mapOf(
        "title" to "Leaderboard", "intro" to "Who is adding the most prices? Every price helps families in the area compare shops.",
        "week" to "This week", "month" to "30 days", "all" to "All time",
        "teams" to "Classes and teams", "people" to "People", "team_only" to "Only my class",
        "prices" to "prices", "no_teams" to "No class or team has added prices in this period yet.",
        "no_people" to "Nobody on the leaderboard has added prices in this period yet.",
        "opt" to "Show my nickname (%s) on the leaderboard",
        "opt_help" to "Only your random nickname and how many prices you added are shown — never which prices. You can switch it off at any time.",
        "me" to "You: %d prices, place %d.", "me_off" to "You: %d prices — not shown in the list yet.",
        "opt_title" to "Want to appear on the leaderboard?", "opt_button" to "Show my nickname (%s)",
        "me_none" to "You have not added prices in this period yet.", "error" to "Couldn't load the leaderboard. Check your connection.",
        "teachers" to "Teachers: make a class code on the website", "back" to "Back"
    )
    private val fr = mapOf(
        "title" to "Classement", "intro" to "Qui ajoute le plus de prix ? Chaque prix aide les familles de la région à comparer les magasins.",
        "week" to "Cette semaine", "month" to "30 jours", "all" to "Depuis le début",
        "teams" to "Classes et équipes", "people" to "Personnes", "team_only" to "Seulement ma classe",
        "prices" to "prix", "no_teams" to "Aucune classe ou équipe n’a encore ajouté de prix sur cette période.",
        "no_people" to "Personne du classement n’a encore ajouté de prix sur cette période.",
        "opt" to "Afficher mon pseudo (%s) dans le classement",
        "opt_help" to "Seuls ton pseudo aléatoire et ton nombre de prix sont affichés — jamais quels prix. Tu peux le désactiver à tout moment.",
        "me" to "Toi : %d prix, place %d.", "me_off" to "Toi : %d prix — pas encore affiché dans la liste.",
        "opt_title" to "Tu veux apparaître dans le classement ?", "opt_button" to "Afficher mon pseudo (%s)",
        "me_none" to "Tu n’as pas encore ajouté de prix sur cette période.", "error" to "Impossible de charger le classement. Vérifie ta connexion.",
        "teachers" to "Enseignants : créez un code de classe sur le site", "back" to "Retour"
    )
    private val de = mapOf(
        "title" to "Rangliste", "intro" to "Wer trägt die meisten Preise ein? Jeder Preis hilft Familien in der Gegend, Geschäfte zu vergleichen.",
        "week" to "Diese Woche", "month" to "30 Tage", "all" to "Gesamt",
        "teams" to "Klassen und Teams", "people" to "Personen", "team_only" to "Nur meine Klasse",
        "prices" to "Preise", "no_teams" to "In diesem Zeitraum hat noch keine Klasse und kein Team Preise eingetragen.",
        "no_people" to "In diesem Zeitraum hat noch niemand aus der Rangliste Preise eingetragen.",
        "opt" to "Meinen Spitznamen (%s) in der Rangliste zeigen",
        "opt_help" to "Gezeigt werden nur dein zufälliger Spitzname und wie viele Preise du eingetragen hast — nie welche. Du kannst es jederzeit ausschalten.",
        "me" to "Du: %d Preise, Platz %d.", "me_off" to "Du: %d Preise — noch nicht in der Liste sichtbar.",
        "opt_title" to "Willst du in der Rangliste erscheinen?", "opt_button" to "Meinen Spitznamen (%s) zeigen",
        "me_none" to "Du hast in diesem Zeitraum noch keine Preise eingetragen.", "error" to "Die Rangliste konnte nicht geladen werden. Prüfe deine Verbindung.",
        "teachers" to "Lehrkräfte: Klassen-Code auf der Website erstellen", "back" to "Zurück"
    )
    private val lb = mapOf(
        "title" to "Classement", "intro" to "Wien gëtt déi meeschte Präisser an? All Präis hëlleft de Famillen aus der Géigend, Butteker ze vergläichen.",
        "week" to "Dës Woch", "month" to "30 Deeg", "all" to "Insgesamt",
        "teams" to "Klassen an Teams", "people" to "Leit", "team_only" to "Just meng Klass",
        "prices" to "Präisser", "no_teams" to "An dëser Period huet nach keng Klass an keen Team Präisser aginn.",
        "no_people" to "An dëser Period huet nach keen aus dem Classement Präisser aginn.",
        "opt" to "Mäi Spëtznumm (%s) am Classement weisen",
        "opt_help" to "Gewise ginn just däi zoufällege Spëtznumm a wéi vill Präisser s du aginn hues — ni wéi eng. Du kanns et ëmmer ausschalten.",
        "me" to "Du: %d Präisser, Plaz %d.", "me_off" to "Du: %d Präisser — nach net an der Lëscht ze gesinn.",
        "opt_title" to "Wëlls du am Classement stoen?", "opt_button" to "Mäi Spëtznumm (%s) weisen",
        "me_none" to "Du hues an dëser Period nach keng Präisser aginn.", "error" to "De Classement konnt net gelueden ginn. Kuck deng Verbindung.",
        "teachers" to "Enseignanten: Klassen-Code op der Websäit maachen", "back" to "Zréck"
    )
    private val et = mapOf(
        "title" to "Edetabel", "intro" to "Kes lisab kõige rohkem hindu? Iga hind aitab piirkonna peredel poode võrrelda.",
        "week" to "See nädal", "month" to "30 päeva", "all" to "Kogu aeg",
        "teams" to "Klassid ja meeskonnad", "people" to "Inimesed", "team_only" to "Ainult minu klass",
        "prices" to "hinda", "no_teams" to "Selles ajavahemikus pole ükski klass ega meeskond veel hindu lisanud.",
        "no_people" to "Selles ajavahemikus pole keegi edetabelist veel hindu lisanud.",
        "opt" to "Näita minu hüüdnime (%s) edetabelis",
        "opt_help" to "Näidatakse ainult sinu juhuslikku hüüdnime ja seda, mitu hinda sa lisasid — mitte kunagi milliseid. Saad selle igal ajal välja lülitada.",
        "me" to "Sina: %d hinda, koht %d.", "me_off" to "Sina: %d hinda — nimekirjas veel ei näidata.",
        "opt_title" to "Kas soovid edetabelis olla?", "opt_button" to "Näita minu hüüdnime (%s)",
        "me_none" to "Sa pole selles ajavahemikus veel hindu lisanud.", "error" to "Edetabelit ei õnnestunud laadida. Kontrolli ühendust.",
        "teachers" to "Õpetajad: looge klassi kood veebilehel", "back" to "Tagasi"
    )

    private fun map(l: AppLanguage) = when (l) {
        AppLanguage.EN -> en; AppLanguage.FR -> fr; AppLanguage.DE -> de; AppLanguage.LB -> lb; AppLanguage.ET -> et
    }

    fun t(key: String, l: AppLanguage): String = map(l)[key] ?: en[key] ?: key
    fun f(key: String, l: AppLanguage, vararg args: Any): String = String.format(t(key, l), *args)
}

private const val TEACHERS_URL = "https://ndovu.org.uk/grocery/teachers.html"

@Composable
fun LeaderboardScreen(
    userAlias: String,
    teamCode: String,
    currentLanguage: AppLanguage,
    onBack: () -> Unit
) {
    val lang = currentLanguage
    val context = LocalContext.current
    val api = remember { ValueDashApi.create() }
    val scope = rememberCoroutineScope()
    var period by remember { mutableStateOf("week") }
    var teamOnly by remember { mutableStateOf(false) }
    var data by remember { mutableStateOf<LeaderboardDto?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf(false) }
    var reloadTick by remember { mutableStateOf(0) }
    var optBusy by remember { mutableStateOf(false) }

    LaunchedEffect(period, teamOnly, reloadTick) {
        loading = true
        val r = withContext(Dispatchers.IO) {
            runCatching {
                api.leaderboard(period = period, team = if (teamOnly && teamCode.isNotBlank()) teamCode else null, username = userAlias).body()?.data
            }.getOrNull()
        }
        error = r == null
        if (r != null) data = r
        loading = false
    }

    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { TextButton(onClick = onBack) { Text("← " + LB.t("back", lang)) } }
        item {
            Text(LB.t("title", lang), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(LB.t("intro", lang), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("week", "month", "all").forEach { p ->
                    FilterChip(selected = period == p, onClick = { period = p }, label = { Text(LB.t(p, lang)) })
                }
            }
        }
        if (loading && data == null) item { CircularProgressIndicator() }
        if (error && data == null) item { Text(LB.t("error", lang), color = MaterialTheme.colorScheme.error) }

        val d = data
        if (d != null) {
            // Opt-in card sits at the top so it is seen before the lists.
            item {
                OptInCard(
                    me = d.me,
                    userAlias = userAlias,
                    lang = lang,
                    busy = optBusy,
                    onChange = { on ->
                        optBusy = true
                        scope.launch {
                            withContext(Dispatchers.IO) {
                                runCatching { api.leaderboardOptIn(body = mapOf("username" to userAlias, "on" to on)) }
                            }
                            optBusy = false
                            reloadTick++
                        }
                    }
                )
            }

            item { Text(LB.t("teams", lang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
            if (d.teams.isEmpty()) item { Text(LB.t("no_teams", lang), style = MaterialTheme.typography.bodySmall) }
            items(d.teams) { t -> BoardRow(t.rank, t.name, t.prices, LB.t("prices", lang), highlight = false) }

            item { Text(LB.t("people", lang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
            if (teamCode.isNotBlank()) {
                item {
                    FilterChip(selected = teamOnly, onClick = { teamOnly = !teamOnly },
                        label = { Text(LB.t("team_only", lang) + (d.team?.name?.let { " ($it)" } ?: "")) })
                }
            }
            if (d.people.isEmpty()) item { Text(LB.t("no_people", lang), style = MaterialTheme.typography.bodySmall) }
            items(d.people) { p -> BoardRow(p.rank, p.nickname, p.prices, LB.t("prices", lang), highlight = p.nickname == userAlias) }
        }
        item {
            TextButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(TEACHERS_URL))) }) {
                Text(LB.t("teachers", lang))
            }
        }
    }
}

/**
 * Leaderboard opt-in.
 * OFF: outlined card with a heading and a full-width button, so it is easy to spot.
 * ON:  calmer card with a clearly visible switch, so opting out stays just as easy.
 */
@Composable
private fun OptInCard(
    me: LeaderboardMeDto?,
    userAlias: String,
    lang: AppLanguage,
    busy: Boolean,
    onChange: (Boolean) -> Unit
) {
    val on = me?.on == true
    val cs = MaterialTheme.colorScheme
    val status = when {
        me == null || me.prices == 0 -> LB.t("me_none", lang)
        on && me.rank != null -> LB.f("me", lang, me.prices, me.rank)
        else -> LB.f("me_off", lang, me.prices)
    }

    if (!on) {
        Card(
            Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = cs.surface),
            border = BorderStroke(2.dp, cs.primary)
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(LB.t("opt_title", lang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = cs.primary)
                Text(status, fontWeight = FontWeight.Bold)
                Text(LB.t("opt_help", lang), style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                Button(onClick = { onChange(true) }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                    if (busy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = cs.onPrimary)
                    else Text(LB.f("opt_button", lang, userAlias))
                }
            }
        }
    } else {
        Card(
            Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFDFF3E4)),
            border = BorderStroke(1.dp, cs.outline)
        ) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    // Whole row is tappable, not just the switch.
                    Modifier.fillMaxWidth().toggleable(value = true, enabled = !busy, role = Role.Switch, onValueChange = { onChange(it) }),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(LB.f("opt", lang, userAlias), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = Color(0xFF1B1B1B))
                    Switch(
                        checked = true,
                        onCheckedChange = null,
                        enabled = !busy,
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = cs.primary,
                            checkedThumbColor = cs.onPrimary,
                            uncheckedTrackColor = Color.White,
                            uncheckedBorderColor = cs.outline,
                            uncheckedThumbColor = cs.outline
                        )
                    )
                }
                Text(status, fontWeight = FontWeight.Bold, color = Color(0xFF1B1B1B))
                Text(LB.t("opt_help", lang), style = MaterialTheme.typography.bodySmall, color = Color(0xFF444444))
            }
        }
    }
}

@Composable
private fun BoardRow(rank: Int, name: String, prices: Int, unit: String, highlight: Boolean) {
    Row(
        Modifier.fillMaxWidth()
            .background(if (highlight) Color(0xFFDFF3E4) else Color.Transparent, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("$rank", Modifier.width(32.dp), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(name, Modifier.weight(1f), fontWeight = if (highlight) FontWeight.Bold else FontWeight.Normal)
        Text("$prices $unit", textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
    }
}

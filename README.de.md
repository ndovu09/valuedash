# ValueDash

[English](README.md) · [Français](README.fr.md) · **Deutsch** · [Lëtzebuergesch](README.lb.md)

ValueDash ist eine Android-App, mit der Familien in und um Luxemburg Lebensmittelpreise vergleichen können. Schülerinnen, Schüler und Familien scannen oder tippen Preise im Geschäft ein; die App schlägt dann den günstigsten Weg vor, eine Einkaufsliste zu kaufen – einschließlich des Benzins für die Fahrt.

Die Preise liegen auf dem ValueDash-Server (ndovu.org.uk/grocery). **Dieses Repository enthält nur den Code der App – keine Preise, Spitznamen oder Standorte.**

## Die App bauen

1. Den Ordner in Android Studio öffnen und Gradle synchronisieren lassen.
2. Optional: Um Open Price Engine als zusätzliche Preisquelle zu nutzen, den Schlüssel in `local.properties` eintragen (diese Datei wird nie veröffentlicht):

   ```properties
   openPriceEngine.apiKey=dein-schluessel
   ```

   Ohne Schlüssel funktioniert die App trotzdem und lässt diese Quelle weg.
3. Die Unit-Tests ausführen: `./gradlew testDebugUnitTest`

## Automatische Prüfungen auf GitHub

Jeder Push und jeder Pull Request startet diese Prüfungen (Reiter **Actions**):

| Prüfung | Worauf sie achtet | Wo die Ergebnisse stehen |
|---|---|---|
| **Android app** | Die App lässt sich bauen; die Unit-Tests bestehen; Android Lint (Fehler, Sicherheit, Barrierefreiheit) | Actions; Lint-Funde unter Security → Code scanning |
| **CodeQL** | Sicherheitsprobleme im Kotlin-Code und in den Workflows | Security → Code scanning |
| **Security** | Veröffentlichte Schlüssel oder Passwörter in der ganzen Historie (Gitleaks); neue Bibliotheken mit Schwachstellen in Pull Requests | Actions |
| **Gradle wrapper** | Die Gradle-Wrapper-Datei stammt wirklich von Gradle | Actions |
| **Dependabot** | Veraltete oder unsichere Bibliotheken und Actions | Pull Requests; Security → Dependabot |

Um zusätzlich die Tests auf einem Emulator laufen zu lassen, die Repository-Variable `RUN_EMULATOR` auf `true` setzen (Settings → Secrets and variables → Actions → Variables).

## Ein Sicherheitsproblem melden

Bitte kein öffentliches Issue anlegen. Siehe [SECURITY.md](SECURITY.md).

# ValueDash

[English](README.md) · [Français](README.fr.md) · [Deutsch](README.de.md) · **Lëtzebuergesch**

<!-- Native-speaker review still to do -->

ValueDash ass eng Android-App, mat där Famillen zu Lëtzebuerg an an der Géigend d'Präisser vun de Courses vergläiche kënnen. Schüler a Famillen scannen oder tippen d'Präisser am Geschäft an; d'App proposéiert dann de bëllegste Wee, fir eng Akafslëscht ze kafen – mam Bensin fir do hinzefueren.

D'Präisser sinn um ValueDash-Server (ndovu.org.uk/grocery). **An dësem Repository ass just de Code vun der App – keng Präisser, Spëtznimm oder Plazen.**

## D'App bauen

1. Den Dossier an Android Studio opmaachen a Gradle synchroniséiere loossen.
2. Fräiwëlleg: Fir Open Price Engine als zousätzlech Präisquell ze notzen, de Schlëssel an `local.properties` androen (dëse Fichier gëtt ni publizéiert):

   ```properties
   openPriceEngine.apiKey=däi-schlëssel
   ```

   Ouni Schlëssel funktionéiert d'App trotzdeem a léisst dës Quell ewech.
3. D'Unit-Tester lafe loossen: `./gradlew testDebugUnitTest`

## Automatesch Kontrollen op GitHub

All Push an all Pull Request start dës Kontrollen (Reider **Actions**):

| Kontroll | Wat se kontrolléiert | Wou d'Resultater stinn |
|---|---|---|
| **Android app** | D'App léisst sech bauen; d'Unit-Tester ginn duer; Android Lint (Feeler, Sécherheet, Accessibilitéit) | Actions; Lint-Resultater ënner Security → Code scanning |
| **CodeQL** | Sécherheetsproblemer am Kotlin-Code an an de Workflows | Security → Code scanning |
| **Security** | Publizéiert Schlësselen oder Passwierder an der ganzer Historique (Gitleaks); nei Bibliothéike mat Schwachstellen a Pull Requests | Actions |
| **Gradle wrapper** | De Gradle-Wrapper-Fichier ass wierklech dee vu Gradle | Actions |
| **Dependabot** | Al oder onsécher Bibliothéiken an Actions | Pull Requests; Security → Dependabot |

Fir och d'Tester op engem Emulator lafen ze loossen, d'Repository-Variabel `RUN_EMULATOR` op `true` setzen (Settings → Secrets and variables → Actions → Variables).

## E Sécherheetsproblem mellen

W.e.g. keen ëffentlechen Issue opmaachen. Kuckt [SECURITY.md](SECURITY.md).

# ValueDash

**English** · [Français](README.fr.md) · [Deutsch](README.de.md) · [Lëtzebuergesch](README.lb.md)

ValueDash is an Android app that helps families around Luxembourg compare grocery prices. Pupils and families scan or type in prices in shops; the app then suggests the cheapest way to buy a shopping list, counting the fuel needed to get there.

The prices are kept on the ValueDash server (ndovu.org.uk/grocery). **This repository holds only the app's code — no prices, nicknames or locations.**

## Building the app

1. Open the folder in Android Studio and let Gradle sync.
2. Optional: to use the Open Price Engine as an extra price source, add your key to `local.properties` (this file is never committed):

   ```properties
   openPriceEngine.apiKey=your-key-here
   ```

   Without a key the app still works and skips that source.
3. Run the unit tests: `./gradlew testDebugUnitTest`

## Automatic checks on GitHub

Every push and pull request runs these checks (see the **Actions** tab):

| Check | What it looks for | Where results appear |
|---|---|---|
| **Android app** | The app builds; unit tests pass; Android Lint (bugs, security, accessibility) | Actions; Lint findings in Security → Code scanning |
| **CodeQL** | Security problems in the Kotlin code and the workflows | Security → Code scanning |
| **Security** | Leaked keys or passwords anywhere in the history (Gitleaks); vulnerable new libraries in pull requests | Actions |
| **Gradle wrapper** | The Gradle wrapper jar is Gradle's own | Actions |
| **Dependabot** | Out-of-date or vulnerable libraries and actions | Pull requests; Security → Dependabot |

To also run the on-device tests on an emulator, set the repository variable `RUN_EMULATOR` to `true` (Settings → Secrets and variables → Actions → Variables).

## Reporting a security problem

Please don't open a public issue. See [SECURITY.md](SECURITY.md).

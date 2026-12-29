# ValueDash

[English](README.md) · **Français** · [Deutsch](README.de.md) · [Lëtzebuergesch](README.lb.md)

ValueDash est une application Android qui aide les familles au Luxembourg et aux alentours à comparer les prix des courses. Les élèves et les familles scannent ou saisissent des prix en magasin ; l'application propose ensuite la façon la moins chère d'acheter une liste de courses, en comptant le carburant nécessaire pour s'y rendre.

Les prix sont conservés sur le serveur ValueDash (ndovu.org.uk/grocery). **Ce dépôt ne contient que le code de l'application — aucun prix, pseudo ni lieu.**

## Compiler l'application

1. Ouvrez le dossier dans Android Studio et laissez Gradle se synchroniser.
2. Facultatif : pour utiliser Open Price Engine comme source de prix supplémentaire, ajoutez votre clé dans `local.properties` (ce fichier n'est jamais publié) :

   ```properties
   openPriceEngine.apiKey=votre-cle
   ```

   Sans clé, l'application fonctionne et ignore cette source.
3. Lancez les tests unitaires : `./gradlew testDebugUnitTest`

## Vérifications automatiques sur GitHub

Chaque envoi (push) et chaque pull request lance ces vérifications (onglet **Actions**) :

| Vérification | Ce qu'elle cherche | Où voir les résultats |
|---|---|---|
| **Android app** | L'application se compile ; les tests unitaires passent ; Android Lint (bogues, sécurité, accessibilité) | Actions ; résultats Lint dans Security → Code scanning |
| **CodeQL** | Problèmes de sécurité dans le code Kotlin et les workflows | Security → Code scanning |
| **Security** | Clés ou mots de passe divulgués dans tout l'historique (Gitleaks) ; nouvelles bibliothèques vulnérables dans les pull requests | Actions |
| **Gradle wrapper** | Le fichier jar du wrapper Gradle est bien celui de Gradle | Actions |
| **Dependabot** | Bibliothèques et actions obsolètes ou vulnérables | Pull requests ; Security → Dependabot |

Pour lancer aussi les tests sur appareil dans un émulateur, réglez la variable du dépôt `RUN_EMULATOR` sur `true` (Settings → Secrets and variables → Actions → Variables).

## Signaler un problème de sécurité

Merci de ne pas ouvrir de ticket public. Voir [SECURITY.md](SECURITY.md).

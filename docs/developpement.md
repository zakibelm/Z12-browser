> Documentation historique de la 1.4.0. Pour la variante 1.5.0-test, consulter [les instructions actuelles](../INSTALLATION_1.5.0_TEST.md).

# Développement et validation

[Accueil](../README.md) · [Guide utilisateur](guide.md)

## Compiler

Prépare Git, un JDK 21, la plateforme Android SDK 37.2 et les Build Tools 37.0.0. Installe également les Platform Tools pour utiliser ADB. Définis `ANDROID_HOME` sur le dossier du SDK. Le premier lancement du wrapper Gradle nécessite Internet.

```bash
git clone https://github.com/zakibelm/Z12-browser.git
cd Z12-browser
java -version
bash gradlew :app:assembleDebug
```

Sous Windows, utilise `gradlew.bat :app:assembleDebug`. Les réglages sont dans [app/build.gradle.kts](../app/build.gradle.kts). La version 1.4.0 produit un APK sous `app/build/outputs/apk/debug/` et une copie renommée sous `app/build/renamedApks/debug/`.

## Vérifier l’APK

Pour la copie renommée, depuis la racine du projet sous Linux ou macOS, exécute ces commandes. Adapte la variable APK pour contrôler un autre fichier.

```bash
APK=app/build/renamedApks/debug/z12-Browser-1.4.0_debug.apk
TOOLS="$ANDROID_HOME/build-tools/37.0.0"
"$TOOLS/apksigner" verify --verbose --print-certs "$APK"
"$TOOLS/aapt2" dump badging "$APK" | head -n 5
```

Vérifie les valeurs `app.z12.browser`, `versionCode=5`, `versionName=1.4.0` et `minSdkVersion=29`. Compare le certificat à celui d’un APK de confiance. L’empreinte SHA-256 du **certificat de test** des versions 1.0.0, 1.1.0, 1.2.0, 1.3.0 et 1.4.0 distribuées initialement est la suivante.

```text
16d2fd9e59a9aa7465a2ace8ea7280e64ac2f49e4664bf6b8d32ab3d5fe7068b
```

Une compilation locale peut produire une autre empreinte. Garde la clé de publication et ses mots de passe hors du dépôt. Le profil release lit `RELEASE_STORE_FILE`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS` et `RELEASE_KEY_PASSWORD`. Conserve la même clé pour les mises à jour d’une même distribution.

## Tests

```bash
bash gradlew :app:testDebugUnitTest
"$ANDROID_HOME/platform-tools/adb" devices
bash gradlew :app:connectedDebugAndroidTest
```

La dernière commande nécessite un émulateur ou un téléphone de test autorisé. [Z12CapacityTest](../app/src/androidTest/java/com/kododake/aabrowser/Z12CapacityTest.kt) vérifie douze raccourcis, la réutilisation d’une case vide et la restauration de douze onglets avec leur index actif.

Pour la version 1.4.0, la compilation debug et la signature ont été vérifiées. Les scénarios suivants restent à valider sur appareil.

| Essai | Résultat attendu |
| --- | --- |
| Charger un MP3 direct et revenir à l’accueil Android | Le son continue et les commandes multimédias répondent. |
| Mettre en pause puis revenir au lecteur | Le son reste en pause. |
| Débrancher un casque pendant la lecture | La lecture se suspend si Android signale le changement de sortie. |
| À l’arrêt, sélectionner la vidéo puis quitter et rouvrir le lecteur | L’image revient si le système l’autorise. |
| Simuler une restriction vidéo sur un émulateur Automotive | L’image disparaît et reste masquée tant que la restriction est active. |
| Scanner le QR sur un second appareil | La même adresse s’ouvre dans une session indépendante. |

## Vérifier l’intégration AA Anything

[AAAnythingLink.kt](../app/src/main/java/com/kododake/aabrowser/AAAnythingLink.kt) contrôle le paquet `com.kododake.aaanything`, le niveau Android (API 35 minimum), le code de version (4 minimum), le certificat et la présence d’une activité de lancement. L’application externe ne fait pas partie de la compilation.

| Référence officielle 1.0.3 | Empreinte SHA-256 |
| --- | --- |
| Fichier AAAnything-1.0.3.apk | `e5e67c71bbcd08abaeefc6bcccd81ee2685264f2fa0c28171929d821347613fc` |
| Certificat de signature | `c030d01d59536f21e060176a6494cba353c5c48ff82a6629ccfba9b2a91520b1` |

Sur appareil de test, vérifier que le bouton **Ouvrir** reste absent sous Android 14, sans application installée, avec un certificat différent ou avec une version trop ancienne. Sous Android 15 ou plus, tester le retour depuis GitHub après installation et le lancement de la version officielle sans transmission de la page courante.

## Tester le service Android Auto

Sur un appareil de test, vérifier au démarrage à froid que **Diagnostic Android Auto** indique « OK, test audio disponible » sans modifier la date du dernier accès du véhicule. Charger un flux puis vérifier la présence de la piste et le retour du test après **Stop**. Refaire le test avec le [Desktop Head Unit](https://developer.android.com/training/cars/testing/dhu) ou une voiture stationnée. Vérifier séparément le lanceur et la lecture.

## Repères dans le code

- [AutoProbe](../app/src/main/java/com/kododake/aabrowser/AutoProbe.kt) ouvre un client MediaBrowser local et contrôle la session et le catalogue.

- [RideActivity](../app/src/main/java/com/kododake/aabrowser/RideActivity.kt) récupère la source WebView et gère la surface vidéo et les commandes vocales.
- [RideService et RideBrowser](../app/src/main/java/com/kododake/aabrowser/RideService.kt) gèrent le lecteur, la priorité audio, la session multimédia et la connexion des clients automobiles.
- [VehicleVideoPolicy](../app/src/main/java/com/kododake/aabrowser/VehicleVideoPolicy.kt) lit les restrictions sur Android Automotive OS. La bibliothèque `android.car` est facultative sur téléphone.
- [AndroidManifest.xml](../app/src/main/AndroidManifest.xml) déclare les autorisations et les services. Le nom de paquet Kotlin historique diffère de l’identifiant Android installé.


## Comparaison des APK

Dans AABrowser 3.5 et z12 Browser 1.3.0, le descripteur automobile contient `media`. L’original déclare aussi la catégorie jeu, les filtres de navigation, `CAR_LAUNCHER` et `distractionOptimized`. Ces déclarations ne correspondent pas aux fonctions du navigateur z12. La 1.4.0 conserve un service audio et réserve l’interface web au téléphone. La [documentation Android Auto](https://developer.android.com/training/cars/parked/auto) ne propose pas la catégorie navigateur sur cette plateforme.

Pour distinguer les étapes, le service journalise la demande de racine et la lecture des enfants séparément. Le premier événement peut survenir sans le second. Un catalogue vide au démarrage était un problème de contenu dans la 1.3.0. Il ne suffit pas à expliquer une absence de demande de connexion.

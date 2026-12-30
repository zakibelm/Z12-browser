# Z12 Browser 1.5.0-test

Cette variante teste le retour du navigateur dans le lanceur automobile, avec une identité séparée de l'ancien lecteur audio. Elle ne constitue pas une validation sur le RAV4.

## Installer sans perdre la version précédente

1. Conserve AABrowser et Z12 1.4.0 installés.
2. Installe l'APK de test sur le Samsung Fold3 (Android 15 minimum).
3. Ouvre **Z12 Browser Test** une fois sur le téléphone. Ses favoris, cookies et comptes sont séparés des autres applications.
4. Véhicule stationné en P, reconnecte Android Auto. Pour une application de test installée manuellement, le réglage **Sources inconnues** d'Android Auto doit être actif comme lors du premier essai AABrowser.
5. Cherche **Z12 Browser Test** dans le lanceur. Le lecteur audio de cette variante reste privé au téléphone : il n'est plus publié comme entrée concurrente dans Android Auto. L'ancienne application Z12 1.4.0 peut toujours afficher son propre lecteur audio.
6. Ouvre le navigateur et vérifie son accueil, puis une page de ton choix. Le raccourci ChatGPT est un lien vers le site Web, sans intégration native à l'application installée.
7. Si l'entrée n'apparaît pas après reconnexion, redémarre le téléphone une fois et réessaie. Si elle reste absente, conserve une capture du lanceur et du diagnostic : ce résultat invalide la compatibilité de cette variante sur cette configuration ; il ne prouve pas une panne de la voiture.

Ne désinstalle pas la 1.4.0 pour résoudre un conflit de signature : cette variante porte un autre identifiant. Elle est signée avec une nouvelle clé de test et ne remplace pas la 1.4.0.

## Changements et limites

Le manifeste réintroduit le lancement d'activité automobile et la catégorie d'application présents dans la base AABrowser. Il ne réintroduit pas ses déclarations de navigation routière ou `distractionOptimized`. Le cycle `onPause` reste actif. Les restrictions de l'hôte sont conservées ; le navigateur et la vidéo sont destinés au stationnement.

Les sources correspondant à l'APK sont livrées sous GPLv3 avec les notices originales. La préparation d'applications propriétaire d'AA Anything n'est pas intégrée. Cette version n'annonce pas l'accès universel aux applications.

Pour compiler avec Android SDK 37.2, Build Tools 37 et Java 21 : `./gradlew :app:assembleDebug :app:testDebugUnitTest`. Configurer `sdk.dir` localement. Le fichier `gradle-daemon-jvm.properties` de l'amont n'est pas nécessaire si le Java 21 installé convient.

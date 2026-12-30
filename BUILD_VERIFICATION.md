# Vérification — Z12 Browser 1.5.0-test

Base Z12 : commit 7a8a211.

- Compilation : `:app:assembleDebug` réussie.
- Tests JVM : 6 tests, 0 échec ou erreur.
- Identifiant installé : `app.z12.browser.preview`.
- Version : `1.5.0-test`, code 6, Android 15 minimum.
- Manifeste de l’APK vérifié : entrée CAR_LAUNCHER présente, service audio privé, aucun filtre MediaBrowserService public.
- Dernière version du diagnostic retrouvée dans le DEX compilé.
- Signature APK vérifiée par apksigner ; certificat de test.
- SHA-256 APK : `8aa2f8bc002f6e50e9673d1b3cd75d46c04bb50981ffd14871b3dc20a785c02b`.
- SHA-256 certificat : `c603f06f27325c7851c778f9a262e15f354331a677b5b00d4757ca3c43725ae4`.

Aucun essai sur téléphone physique, émulateur ou Toyota n’a été effectué ici. Ces contrôles ne prouvent pas encore l’apparition dans le lanceur du RAV4.

La variante conserve le mécanisme de stationnement de l’hôte et n’ajoute pas de déclaration distractionOptimized ou de catégorie de navigation routière. Elle restaure le point d’entrée automobile du navigateur, sans publier un lecteur audio concurrent. Elle ne reproduit pas le moteur propriétaire d’AA Anything.

Le paquet est signé en mode test et ne remplace pas l’application 1.4.0. Lire INSTALLATION_1.5.0_TEST.md.

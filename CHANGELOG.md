# Historique de z12 Browser

## 1.4.0 · version de test 5

- Piste de test locale de deux secondes quand aucun flux n’est chargé. Lecture uniquement sur sélection.
- Diagnostic séparant connexion Android Auto, consultation du catalogue, autres clients automobiles et demandes refusées.
- La présence de l’icône dans le lanceur reste à vérifier sur le véhicule.

## 1.3.0 · version de test 4

- Android Auto reçoit uniquement le service audio. Suppression des déclarations de lancement de l’activité web en voiture et du niveau minimal de la bibliothèque de modèles automobiles.
- Initialisation de l’état de lecture au démarrage à froid et actualisation du catalogue au chargement et à l’arrêt du flux.
- Diagnostic local et horodatage de la dernière demande du catalogue par Android Auto. Visibilité sur véhicule à confirmer.

## 1.2.0 · version de test 3

- Ajout d’une entrée permanente AA Anything dans le menu avec vérification de la version et du certificat avant ouverture.
- Liens de l’accueil et des paramètres dirigés vers la publication officielle 1.0.3.
- Installation séparée et facultative sur Android 15 ou plus. Aucun APK tiers embarqué.

## 1.1.0 · version de test 2

- Lecteur de flux HTTPS directs en arrière-plan avec notification et commandes vocales en français.
- Audio seul par défaut et gestion de l’image selon le cycle de vie du lecteur et les restrictions Android Automotive OS.
- Accès au partage par QR code depuis le menu passager.
- Retrait des déclarations de navigation GPS et d’optimisation du navigateur pour la conduite.

## 1.0.0 · version de test 1

- Création du dérivé de [AABrowser 3.5](https://github.com/kododake/AABrowser/tree/d805f0c) avec l’identifiant `app.z12.browser` et une icône distincte.
- Minimum Android déclaré abaissé à Android 10.
- Retrait des plafonds de six raccourcis et huit onglets, ainsi que du suivi Umami.

## Notes héritées du projet AABrowser

Ces notes proviennent du dépôt d’origine. Leur statut de publication concerne AABrowser.

### Unreleased
- Added new User Agent profiles (Firefox, Edge, Samsung Internet).
- Added a Custom User Agent profile with user-defined string.

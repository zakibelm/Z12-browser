# z12 Browser 1.1.0

Version de test Android 10+ • app.z12.browser • versionCode 2

## Utilisation
1. À l’arrêt, lance une piste dans une page, puis ouvre le menu et choisis « Lecteur • Audio en conduite ». Le lecteur met en pause le premier média HTTPS détecté et propose son adresse et sa position. Tu peux aussi coller une adresse HTTPS directe.
2. Appuie sur « Charger ». Le mode audio seul est sélectionné par défaut. Utilise la notification multimédia pour faire une pause, reprendre ou arrêter. Le son peut continuer quand tu quittes le lecteur. « Stop » libère le flux.
3. Sur le téléphone, « Voix » ouvre le service de reconnaissance du système. Dis « lecture », « pause », « stop » ou « audio seul ». La reconnaissance peut transmettre ta voix au fournisseur configuré. En voiture, privilégie les commandes multimédias du système. Leur disponibilité dépend du véhicule et de l’assistant installé.
4. Une fois stationné, « Vidéo à l’arrêt » affiche l’image du flux courant. La sortie vidéo se détache lors de la mise en pause de l’activité et se rattache à son retour si tu avais sélectionné la vidéo. La lecture audio continue sans recommencer au début. Une pause volontaire reste une pause.
5. Pour un passager, ouvre « Passager • QR de la page » avant le départ. Le passager scanne le code sur son téléphone ou sa tablette et ouvre la page dans son propre navigateur. Le QR partage l’adresse, sans les cookies ni une session synchronisée. Évite de partager les liens privés contenant un jeton d’accès.

## Compatibilité
- Android Auto projeté contrôle la disponibilité de l’activité. Le téléphone ne reçoit ici aucun signal fiable de stationnement. Le retour de l’activité peut avoir une autre cause. Le mode audio seul reste sélectionné jusqu’au choix manuel de la vidéo.
- Sur Android Automotive OS, le lecteur tient aussi compte des restrictions vidéo fournies par le véhicule. En l’absence de ces informations sur Automotive OS, il garde la vidéo désactivée.
- Le service de lecture et les commandes concernent le lecteur intégré. Les flux protégés, les adresses blob, les lecteurs dans une iframe, les sites nécessitant des cookies ou un en-tête particulier et certains flux en direct peuvent être incompatibles. Les formats dépendent du MediaPlayer du téléphone.
- Cette version retire les déclarations de navigation GPS et d’optimisation pour la conduite du navigateur. La présence de l’application dans Android Auto dépend de l’hôte, de la distribution et des règles de Google. Aucun test sur véhicule ni sur appareil physique.


Version indépendante de [AABrowser 3.5 par Kododake et ses contributeurs](https://github.com/kododake/AABrowser/tree/d805f0c). Licence GPL v3, voir LICENSE. Les liens de dons et de sponsoring intégrés concernent le projet original.

## Modifications du 30 décembre 2026

- Identifiant Android distinct `app.z12.browser`, icône z12 et nom personnalisé.
- Android 10 (API 29) minimum déclaré. Les versions antérieures à Android 15 restent expérimentales.
- Un emplacement supplémentaire apparaît quand la page d’accueil est pleine.
- Ouverture et restauration des onglets sans plafond fixe. Chaque onglet consomme de la mémoire.
- Suppression du suivi Umami. Les sites consultés et leurs services tiers peuvent toujours collecter des données.

## Compilation

Utiliser JDK 21, le SDK Android 37.2 et les outils de compilation 37.0.0. Configurer ANDROID_HOME puis lancer `bash gradlew :app:assembleDebug`. Le résultat de test se trouve dans app/build/outputs/apk/debug. Conserver sa propre clé de signature pour les mises à jour.

## Vérification sur appareil

Installer à côté de l’original. Épingler sept sites différents, déplacer le dernier puis rouvrir l’application. Activer la restauration, ouvrir neuf onglets puis relancer. Tester une vidéo HTML5 en plein écran sur un véhicule stationné. Les règles Android Auto, les autorisations du système, les certificats et les DRM restent applicables. Ne pas utiliser en conduisant.

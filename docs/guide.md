> Documentation historique de la 1.4.0. Pour la variante 1.5.0-test, consulter [les instructions actuelles](../INSTALLATION_1.5.0_TEST.md).

# Guide utilisateur de z12 Browser 1.4.0

[Accueil](../README.md) · [Compiler le projet](developpement.md)

## Installation

Android 10 (API 29) est le minimum déclaré. La compatibilité avec Android 10 à 14 reste expérimentale. Mets Android System WebView à jour avant les essais.

1. Utilise un APK provenant d’une source de confiance. Les archives **Source code** de GitHub contiennent le projet à compiler. Pour vérifier un APK sur ordinateur, suis le [guide technique](developpement.md#vérifier-lapk).
2. Ouvre l’APK sur le téléphone. Si nécessaire, autorise temporairement l’installation depuis l’application qui ouvre le fichier. Révoque ensuite cette autorisation.
3. Lance **z12 Browser**. L’identifiant `app.z12.browser` permet de conserver AABrowser à côté. Les favoris des deux applications restent séparés.
4. Pour mettre à jour une installation existante, utilise un APK signé avec la même clé. Les APK de test 1.0.0, 1.1.0, 1.2.0, 1.3.0 et 1.4.0 fournis ensemble ont la même signature. Une compilation personnelle peut utiliser une autre clé.

> Le bouton de mise à jour intégré pointe encore vers AABrowser. Vérifie les [publications z12 Browser](https://github.com/zakibelm/Z12-browser/releases) avant toute installation.

## Tester le lanceur Android Auto

La liste « Renseignements sur version et autorisations » recense des paquets détectés. Elle ne garantit pas leur présence dans « Personnaliser le lanceur ». Google réserve actuellement la [catégorie navigateur](https://developer.android.com/training/cars/parked) à Android Automotive OS. Le service proposé à Android Auto par z12 est un lecteur audio.

1. Véhicule stationné, installe la 1.4.0 par-dessus la 1.3.0. Conserve AABrowser pour comparer. Ouvre z12 sur ton téléphone.
2. Pour un APK installé depuis GitHub, vérifie l’option de test **Sources inconnues** dans les paramètres développeur d’Android Auto. Si ce menu est absent, ouvre **Android Auto → Version**, puis touche dix fois **Renseignements sur version et autorisations**, confirme et ouvre **⋮ → Paramètres développeur**. Ce réglage propre à Android Auto autorise aussi les autres applications de test compatibles. Limite son utilisation à l’essai et désactive-le ensuite. [Documentation Google](https://developer.android.com/training/cars/testing#unknown-sources).
3. Ouvre **Diagnostic Android Auto** sans charger de flux. Le résultat attendu est « OK, test audio disponible ». Les deux bips sont disponibles dans le catalogue sans connexion Internet. Le diagnostic ne les joue pas.
4. Reconnecte le téléphone au véhicule stationné. Consulte **Personnaliser le lanceur**. Si z12 apparaît, coche-le et ouvre-le depuis le véhicule. Sélectionne **Test audio • Deux bips** à volume modéré. Si une piste est chargée, elle remplace le test jusqu’à **Stop**.
5. Ferme et rouvre le diagnostic sur le téléphone. Compare les horaires au moment de la connexion. Si l’icône manque, conserve une capture de ce résultat et précise si la liaison était USB ou sans fil.

| Indication | Interprétation |
| --- | --- |
| Test local OK | Le téléphone lit le catalogue de z12. Cela ne confirme pas la visibilité dans le lanceur. |
| Connexion | Le paquet Android Auto a demandé la racine du service. |
| Catalogue | Android Auto a demandé la liste des pistes. |
| Autre client auto autorisé | Une autre application automobile reconnue a demandé la racine. |
| Client inconnu refusé | Un client hors liste a sollicité le service. Le refus ne peut pas être attribué à Android Auto avec cette seule information. |
| Tiret | Aucun événement de ce type enregistré depuis la mise à jour. Le service ne voit pas les décisions internes du lanceur. |

Le diagnostic conserve localement la dernière date de chaque catégorie, sans URL, nom du client refusé ni historique détaillé. La connexion de test de z12 ne modifie pas ces dates.

## Application compagnon AA Anything

AA Anything est une application propriétaire de Kododake soumise à [ses propres conditions](https://aaanything.kododake.com/terms.html). Elle nécessite Android 15 ou plus. z12 Browser reste utilisable indépendamment sur les versions Android prises en charge.

1. Sur le téléphone, véhicule stationné, ouvre le menu de z12 Browser et choisis **AA Anything • 1.0.3**.
2. Si l’application manque, touche **GitHub • 1.0.3**. Dans la [publication officielle](https://github.com/kododake/AAAnything/releases/tag/v1.0.3), ouvre **Assets** et sélectionne **AAAnything-1.0.3.apk**. Vérifie les conditions et les autorisations avant de choisir de l’installer.
3. Reviens dans z12 Browser et ouvre de nouveau le menu **AA Anything • 1.0.3**. Une fois le certificat vérifié, touche **Ouvrir**. Si une version plus récente est reconnue, conserve-la.
4. Si le certificat est inconnu, le lancement depuis z12 reste bloqué. Vérifie la provenance du fichier. Si l’application est désactivée, consulte les paramètres Android.

Le bouton ouvre l’écran principal d’AA Anything. Les deux applications restent séparées. z12 ne transmet ni l’adresse en cours ni les cookies, n’installe aucun paquet automatiquement et ne modifie aucune application tierce. La disponibilité de la projection dépend du véhicule et d’Android Auto.

## Écouter en arrière-plan

À l’arrêt, démarre le média sur la page. Ouvre **Lecteur • Audio en conduite**. Le navigateur cherche d’abord un média en cours de lecture, puis le premier élément audio ou vidéo de la page. S’il détecte une source HTTPS directe, il met le média web en pause et propose son adresse au lecteur. Sinon, colle une adresse directe dans le champ.

Appuie sur **Charger**. Pour une piste dont la durée est connue, le lecteur tente de reprendre près de la position précédente. Reviens à l’accueil Android pour continuer l’écoute. **Pause** conserve la piste. **Stop** libère le flux et retire la notification. Pour changer de source quand le champ est masqué, appuie sur **Stop**.

## Commandes vocales

Sur le téléphone, touche **Voix**, puis prononce une commande. La reconnaissance s’ouvre à la demande. Elle nécessite un service vocal compatible.

| À prononcer | Effet |
| --- | --- |
| « Lecture » ou « Reprendre » | Relance la piste chargée |
| « Pause » | Suspend la lecture |
| « Stop » ou « Arrêter » | Ferme le flux |
| « Audio seul » | Masque la vidéo |

En conduite, utilise les commandes multimédias du véhicule si elles sont disponibles. Le bouton **Voix** du lecteur fonctionne indépendamment de l’assistant de la voiture.

## Vidéo et systèmes embarqués

Une fois stationné, sélectionne **Vidéo à l’arrêt** pour afficher un flux vidéo compatible. Quand Android met l’écran du lecteur en pause, le lecteur détache l’image. À son retour, il peut réafficher l’image si la vidéo était sélectionnée et reste autorisée. Une pause volontaire de la piste reste active.

- **Android Auto projeté depuis un téléphone** — Le retour à l’écran du lecteur ne prouve pas que la voiture est stationnée. Cette version ne détecte pas directement la vitesse ni la position du sélecteur de vitesses.
- **Android Automotive OS intégré au véhicule** — Le lecteur consulte les restrictions du véhicule. Si le signal est indisponible ou si le véhicule interdit la vidéo, l’image reste masquée.

## Partager avec un passager

Avant le départ, ouvre **Passager • QR de la page**. Le passager scanne le code avec son téléphone ou sa tablette. Son navigateur ouvre le lien. Il peut devoir se connecter à son propre compte. Les cookies et la position de lecture ne sont pas synchronisés.

## Dépannage

| Symptôme | Vérification |
| --- | --- |
| Champ de lecture vide | Vérifie que le lien HTTPS mène au média. Les sources `blob:`, les lecteurs intégrés dans une iframe et les pages exigeant des cookies peuvent empêcher la détection. |
| Flux inaccessible ou incompatible | Essaie un MP3 HTTPS direct que tu contrôles. La prise en charge de MP4 et HLS dépend des codecs et du lecteur Android. Les DRM restent applicables. |
| L’application n’apparaît pas dans Android Auto | Vérifie sa disponibilité dans les réglages du lanceur Android Auto. L’hôte et le mode de distribution peuvent exclure les APK de test. |
| Installation refusée | Vérifie la version Android, l’identifiant, le numéro de version et le certificat. Une désinstallation peut effacer les données locales. |
| Le son se coupe | Vérifie la sortie Bluetooth et la notification. Le lecteur peut se mettre en pause lors d’une déconnexion audio ou quand une autre application prend la priorité. |

## Confidentialité

La voix peut être transmise au fournisseur de reconnaissance configuré. Les sites et flux reçoivent les requêtes nécessaires à la lecture. L’application demande aussi certaines autorisations selon les fonctionnalités utilisées, notamment le microphone, la localisation et le réseau local. Accorde uniquement celles dont tu as besoin.

Le QR code contient l’adresse de la page, y compris les paramètres éventuels. Évite de partager une adresse privée ou un lien signé. Pour [signaler un problème](https://github.com/zakibelm/Z12-browser/issues), indique le modèle du téléphone, les versions Android et WebView, le système embarqué et les étapes suivies. Masque les identifiants et les liens privés.

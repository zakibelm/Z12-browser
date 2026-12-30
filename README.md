# z12 Browser

Navigateur Android basé sur WebView avec un lecteur audio séparé. Ouvre une page, récupère l’adresse d’un flux HTTPS compatible et continue à l’écouter en arrière-plan.

**1.4.0 · Version de test · Android 10 minimum déclaré · GPL v3**

[Guide utilisateur](docs/guide.md) · [Compilation et tests](docs/developpement.md) · [Historique](CHANGELOG.md) · [Licence](LICENSE)

> [!IMPORTANT]
> Prépare la lecture avant le départ. Utilise le navigateur et la vidéo uniquement lorsque le véhicule est stationné. Android Auto décide si l’application peut apparaître sur l’écran du véhicule. Cette version n’a pas été testée sur téléphone physique ni en voiture.

## Android Auto sur téléphone

La version 1.4.0 présente uniquement le service audio à Android Auto. Le navigateur et le lecteur vidéo restent sur le téléphone. Sans flux chargé, le catalogue propose deux bips de test hors ligne. Le menu **Diagnostic Android Auto** permet de tester le service et de vérifier si Android Auto a demandé le catalogue. [Tester le lanceur et interpréter les résultats](docs/guide.md#tester-le-lanceur-android-auto).

## Installer et essayer

1. Si tu disposes de l’APK de test, [vérifie son origine et installe-le](docs/guide.md#installation). Tu peux aussi [compiler le projet](docs/developpement.md#compiler).
2. Dans le menu, ouvre **Lecteur • Audio en conduite**. Colle l’adresse HTTPS directe d’un fichier MP3 accessible sans connexion à un compte.
3. Appuie sur **Charger**, puis reviens à l’accueil Android. Utilise la notification multimédia pour suspendre ou arrêter la lecture.

**Mises à jour** — En 1.4.0, le bouton intégré consulte encore les versions du projet AABrowser. Pour z12 Browser, vérifie les [publications de ce dépôt](https://github.com/zakibelm/Z12-browser/releases). Une publication peut ne contenir que les sources.

## Que permet cette version ?

| Fonction | Comportement |
| --- | --- |
| [AA Anything](docs/guide.md#application-compagnon-aa-anything) | Depuis le menu, vérifie la version installée et ouvre l’application compagnon de Kododake sur Android 15 ou plus. Installation séparée. |
| Accueil et onglets | Les raccourcis et les onglets n’ont plus de plafond fixe. La mémoire disponible reste une limite. |
| Audio | Le lecteur Android prend en charge les flux directs compatibles. Les lecteurs web protégés peuvent empêcher le transfert. |
| Voix | Le bouton **Voix** lance la reconnaissance en français pour la lecture, la pause, l’arrêt et le mode audio seul. |
| Vidéo | Le lecteur démarre en audio seul. La réapparition de l’image dépend du mode choisi et des restrictions du système. |
| Passager | Un QR code ouvre la page sur un deuxième appareil, avec sa propre session. |

## Origine et confidentialité

Ce projet dérive de [AABrowser 3.5, par Kododake et ses contributeurs](https://github.com/kododake/AABrowser/tree/d805f0c). Les liens de soutien intégrés concernent le projet d’origine. Le code est distribué sous [GNU GPL v3](LICENSE).

Le suivi Umami de l’application a été retiré. Les sites, les fournisseurs de flux et le service vocal peuvent traiter des données. Consulte la [section sur la confidentialité](docs/guide.md#confidentialité) avant de partager un lien ou un rapport de bug.

# z12 Browser

Navigateur Android basé sur WebView avec un lecteur audio séparé. Ouvre une page, récupère l’adresse d’un flux HTTPS compatible et continue à l’écouter en arrière-plan.

**1.5.0-test · Android 15 minimum · Variante de test séparée · GPL v3**

[Installation de cette version et limites](INSTALLATION_1.5.0_TEST.md)

[Guide utilisateur](docs/guide.md) · [Compilation et tests](docs/developpement.md) · [Historique](CHANGELOG.md) · [Licence](LICENSE)

> [!IMPORTANT]
> Prépare la lecture avant le départ. Utilise le navigateur et la vidéo uniquement lorsque le véhicule est stationné. Android Auto décide si l’application peut apparaître sur l’écran du véhicule. Cette version n’a pas été testée sur téléphone physique ni en voiture.

## Android Auto sur téléphone

Cette variante restaure l’entrée de lancement de l’activité du navigateur pour un essai en stationnement, en reprenant les déclarations pertinentes d’AABrowser. Cherche **Z12 Browser Test** dans le lanceur. Le service audio reste privé au téléphone et ne concurrence plus cette entrée dans Android Auto. La compilation ne démontre pas l’acceptation de cette variante par le système du véhicule.

## Installer et essayer

Consulte [INSTALLATION_1.5.0_TEST.md](INSTALLATION_1.5.0_TEST.md). La variante `app.z12.browser.preview` s’installe à côté de la 1.4.0 ; aucune désinstallation ni migration automatique des données.

**Mises à jour** — Les liens consultent désormais les publications du dépôt Z12. L’APK de cette variante est livré séparément et ne doit pas être remplacé par un APK plus ancien du dépôt.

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

# 8. Bilan

## 8.1 Ce qui a été réalisé

| Objectif | État |
|---|---|
| API REST sécurisée (JWT, rôles gestionnaire et administrateur) | Réalisé |
| Règles métier : statut calculé (90 jours), dates, avenant, référence unique | Réalisé et testé |
| API publique en lecture seule et demandes de partenariat | Réalisé et testé |
| Site public fidèle à la maquette 01 | Réalisé |
| Tableau de bord, recherche multicritère, fiche, formulaire, cartographie (maquettes 02 à 06) | Réalisé |
| Export CSV de la recherche, export PNG de la carte | Réalisé |
| Gestion des partenaires, des modèles de documents, des demandes de partenariat et des comptes | Réalisé |
| Données de démonstration | Réalisé (13 partenaires fictifs, 18 accords) |
| Documentation du projet | Réalisé (le présent dossier) |

## 8.2 Difficultés rencontrées

**Prise en main de JHipster.** JHipster génère en une commande des centaines de fichiers. Il nous a fallu du temps
pour comprendre ce qui était généré (entités, DTO, mappers, `Criteria`, `QueryService`…) et **où ajouter notre propre code**
sans tout casser. Nous avons choisi de garder le code généré tel quel autant que possible et de mettre le code métier
dans des classes séparées (`AccordRegles`, `FicheAccordService`, `TableauDeBordService`…), commentées en français.

**Adapter la sécurité aux rôles.** Par défaut, JHipster autorise tout utilisateur connecté à utiliser l'API.
Nous avons ajouté le rôle `ROLE_GESTIONNAIRE` et restreint `/api/**` à ce rôle. Conséquence : une partie des tests générés
échouaient, car leur utilisateur de test n'avait pas ce rôle ; nous avons dû les adapter.

**Un statut à la fois stocké et calculé.** Le statut « échéance proche » dépend de la date du jour : il change
sans que personne ne modifie l'accord. Nous l'avons stocké en base (pour pouvoir filtrer dessus dans la recherche)
et nous le recalculons à chaque enregistrement, au démarrage de l'application et chaque nuit (tâche planifiée).
Pour tester ce calcul, nous avons dû passer la date du jour en paramètre.

**Enregistrer un accord complet en une fois.** Le formulaire (maquette 05) contient l'accord, éventuellement un nouveau
partenaire, la version scannée et le comité avec ses membres. Avec les seuls services CRUD générés, il aurait fallu
enchaîner plusieurs requêtes, et une erreur au milieu aurait laissé des données incomplètes. Nous avons écrit un point
d'accès unique (`POST /api/accords/formulaire`) qui enregistre tout dans **une seule transaction**.

**Reproduire fidèlement le design.** Les maquettes HTML fixaient des tailles, couleurs et espacements précis.
Les transformer en composants Angular réutilisables tout en restant fidèles au pixel près a demandé beaucoup d'allers-retours.
La **carte du monde animée** a été la partie la plus délicate : projection des coordonnées GPS, courbes de Bézier,
animations, et respect de `prefers-reduced-motion`.

**Les fichiers.** Il a fallu choisir comment transmettre la version scannée (encodage base64 dans le JSON) et comment
l'ouvrir dans le navigateur alors que l'API est protégée par un jeton : un simple lien `<a href>` n'envoie pas le jeton,
nous passons donc par `HttpClient` pour récupérer le fichier.

**La connexion refusée (erreur 403).** La difficulté qui m'a personnellement pris le plus de temps est apparue à la fin,
en testant l'application dans GitHub Codespaces : la page de connexion affichait « Le serveur ne répond pas » alors que
le backend tournait bien. En regardant l'onglet *Réseau* du navigateur, j'ai vu que la requête recevait en réalité une
erreur 403 : la configuration CORS du backend n'autorisait pas l'adresse publique de Codespaces. J'ai d'abord corrigé
le message affiché (pour distinguer mauvais mot de passe, serveur arrêté et refus du serveur), puis j'ai réglé le problème
à la source en faisant passer les appels par le proxy d'Angular, qui présente au backend l'origine autorisée
`http://localhost:4200`. J'en retiens qu'un message d'erreur trop général fait perdre beaucoup de temps.

## 8.3 Limites de la version actuelle

- Les écrans **Partenaires**, **Modèles de documents** et **Administration** n'avaient pas de maquette : ils réutilisent
  les composants des autres écrans, mais leur mise en page n'a pas été validée comme celle des maquettes 01 à 06.
- La **création d'un compte utilisateur** n'a pas d'écran : avec JHipster, elle envoie un e-mail d'activation,
  et aucun serveur d'e-mail n'est configuré. Elle se fait pour l'instant par l'API d'administration (Swagger).
- Les **coordonnées GPS** d'un partenaire sont saisies à la main ; un partenaire créé depuis le formulaire d'accord
  n'en a pas et n'apparaît sur la carte qu'une fois complété dans l'écran « Partenaires ».
- Les demandes de partenariat ne peuvent être que marquées « traitées » : la réponse au demandeur se fait par e-mail,
  en dehors de l'application.
- Les **membres de comité** n'ont pas de compte et ne peuvent pas consulter les accords qu'ils suivent.
- Les fichiers sont stockés **dans la base de données** : c'est simple, mais la base grossira vite avec beaucoup de scans.
- Aucune **notification** n'est envoyée lorsqu'une échéance approche : il faut consulter le tableau de bord.
- L'application n'a **pas été déployée** sur un serveur : elle fonctionne en local.
- Il n'y a pas de tests de bout en bout automatisés (voir [07-tests.md](07-tests.md)).
- L'interface est en français uniquement (le backend prévoit l'anglais, pas le frontend).

## 8.4 Perspectives

1. **Notifications d'échéance par e-mail** : la tâche planifiée qui recalcule les statuts chaque nuit pourrait envoyer
   un e-mail au gestionnaire et au président du comité 90, 60 et 30 jours avant la fin d'un accord
   (JHipster fournit déjà un `MailService`).
2. **Création de comptes** depuis l'écran « Administration », avec envoi de l'e-mail d'activation une fois un serveur
   d'e-mail configuré ; **géocodage automatique** des villes partenaires (coordonnées GPS trouvées à partir du nom).
3. **Espace membre de comité** : un rôle `ROLE_COMITE` donnant accès en lecture aux accords suivis et la possibilité
   de déposer des comptes rendus.
4. **Déploiement** : construire une image Docker du backend, servir le frontend compilé, une base PostgreSQL de production
   avec des identifiants fournis par variables d'environnement, HTTPS, et une intégration continue (GitHub Actions)
   qui lance les tests à chaque `push`.
5. **Stockage des fichiers** hors de la base (dossier serveur ou stockage objet) pour les gros volumes.
6. **Tests de bout en bout** avec Playwright ou Cypress sur les parcours principaux.
7. **Version anglaise** de l'interface pour les partenaires internationaux.
8. **Statistiques avancées** : évolution du nombre d'accords par année, activités réalisées par domaine.

## 8.5 Apports personnels

**Sur le plan technique**, j'ai compris concrètement l'organisation en couches d'une application Spring Boot
(contrôleur, service, dépôt, entité, DTO) et l'intérêt de ne pas mettre les règles métier dans les contrôleurs.
JHipster m'a appris à lire du code que je n'avais pas écrit avant d'y ajouter le mien. Côté Angular, j'ai pratiqué
les composants standalone, les formulaires réactifs avec des validateurs personnalisés et les appels HTTP protégés
par un jeton JWT. J'ai aussi découvert Liquibase pour faire évoluer la base sans la recréer, et Testcontainers pour tester
avec une vraie base PostgreSQL.

**Sur l'organisation**, découper le projet en phases (backend, site public, espace gestionnaire, tests, documentation)
m'a évité de tout commencer en même temps. Faire de petits commits avec des messages clairs m'a permis de retrouver
facilement quand et pourquoi une modification avait été faite. Partir de maquettes validées a aussi évité de longues
hésitations sur l'interface.

**Si je recommençais**, j'écrirais les tests de bout en bout dès le début plutôt que de vérifier les parcours à la main,
et je testerais plus tôt l'application dans les conditions réelles d'utilisation (autre machine, autre adresse),
ce qui m'aurait fait découvrir le problème de CORS bien avant la fin. Je tiendrais aussi le journal de bord
de façon plus régulière.

## 8.6 Conclusion

Ce projet nous a permis de réaliser une application web complète, de l'analyse des besoins jusqu'aux tests,
pour un besoin réel du Service de la Coopération de l'UNCHK. L'application centralise les accords, applique
automatiquement les règles de gestion, signale les échéances proches et met en valeur les partenariats de l'université
auprès du public. Les limites listées ci-dessus constituent une base de travail claire pour une version suivante.

Sur le plan personnel, ce projet a été ma première application complète en Java. Il m'a montré qu'un logiciel utile
ne se limite pas au code : il faut comprendre le besoin du service, respecter des règles de gestion précises,
tester, documenter et pouvoir expliquer chaque choix. Je termine ce projet plus à l'aise avec Spring Boot et Angular,
et avec l'envie de le voir un jour déployé et utilisé par le Service de la Coopération.

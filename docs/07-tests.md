# 7. Tests

## 7.1 Stratégie

Nous avons testé l'application à trois niveaux :

| Niveau | Ce que l'on vérifie | Outils |
|---|---|---|
| **Tests unitaires backend** | Les règles métier, sans base de données ni serveur | JUnit 5, AssertJ |
| **Tests d'intégration backend** | Les contrôleurs REST de bout en bout : requête HTTP → sécurité → service → base PostgreSQL → réponse JSON | JUnit 5, Spring Boot Test, MockMvc, **Testcontainers** (une vraie base PostgreSQL dans Docker) |
| **Tests unitaires frontend** | Les fonctions de validation, l'export CSV et quelques composants | Vitest (outil de test d'Angular) |
| **Tests manuels** | Les parcours complets dans le navigateur | Scénarios décrits au § 7.5 |

Nous avons choisi de concentrer nos propres tests sur le **code métier que nous avons écrit** : les règles de gestion
(statut calculé, dates, avenant), la sécurité de l'API et le formulaire complet. Le code CRUD généré par JHipster
est déjà couvert par les tests que JHipster génère avec lui ; nous les avons gardés et adaptés à nos rôles
(un utilisateur doit avoir le rôle gestionnaire pour accéder à l'API métier).

Le choix de **ne pas mettre la logique métier dans les contrôleurs** mais dans une classe à part (`AccordRegles`)
nous a permis de la tester avec de simples appels de méthode, en passant la date du jour en paramètre
pour que les tests ne dépendent pas de la date à laquelle on les lance.

## 7.2 Tests unitaires du backend : `AccordReglesTest`

Fichier : `backend/src/test/java/sn/unchk/cooperation/service/AccordReglesTest.java`, soit **15 tests**.

| Groupe | Cas testé | Résultat attendu |
|---|---|---|
| Calcul du statut | Date de fin dans plus de 90 jours | `ACTIF` |
| | Date de fin dans moins de 90 jours | `ECHEANCE_PROCHE` |
| | Limite : 89 jours / 90 jours | `ECHEANCE_PROCHE` / `ACTIF` |
| | L'accord se termine aujourd'hui | `ECHEANCE_PROCHE` |
| | Date de fin dépassée | `EXPIRE` |
| | Sans date de fin | `ACTIF` |
| | Accord en négociation | garde `EN_NEGOCIATION` |
| | Accord « en cours » | vrai pour `ACTIF` et `ECHEANCE_PROCHE` |
| Validations | Accord valide | aucune erreur |
| | Date de fin avant la date de signature | erreur |
| | Date de fin égale à la date de signature | erreur |
| | Sans date de fin | aucune erreur |
| | Avenant sans accord parent | erreur |
| | Avenant avec accord parent | aucune erreur |
| | Accord qui serait son propre parent | erreur |

Les cas **limites** (89 / 90 jours, fin aujourd'hui, dates égales) sont importants : c'est là que se cachent
les erreurs de type `<` au lieu de `<=`.

### `ActiviteReglesTest` : règle des activités (3 tests)

| Cas testé | Résultat attendu |
|---|---|
| Activité réalisée sans date de réalisation | erreur `activitesansdaterealisation` |
| Activité réalisée avec sa date | aucune erreur |
| Activité programmée sans date de réalisation | aucune erreur |

## 7.3 Tests d'intégration du backend

### `SitePublicResourceIT` : API publique et sécurité (10 tests)

| Test | Vérification |
|---|---|
| Les accords publics sont accessibles sans connexion | `GET /api/public/accords` renvoie 200, seuls les accords `visiblePublic` |
| Les partenaires, statistiques et modèles sont publics | `GET /api/public/...` renvoie 200 |
| Une demande de partenariat est enregistrée sans connexion | `POST /api/public/demandes-partenariat` renvoie 201 |
| Une demande avec un e-mail invalide est refusée | Erreur 400 |
| L'API métier est refusée sans connexion | `GET /api/accords` renvoie 401 |
| L'API métier est refusée à un simple utilisateur | rôle `ROLE_USER` renvoie 403 |
| Le gestionnaire accède au tableau de bord | `GET /api/dashboard` renvoie 200 |
| Une référence en double est refusée | Erreur 400 `error.referenceexiste` |
| Un avenant sans parent est refusé | Erreur 400 `error.avenantsansparent` |
| Le statut est calculé automatiquement | un accord enregistré avec une fin dans 30 jours devient `ECHEANCE_PROCHE` |

### `FicheAccordResourceIT` : formulaire complet et recherche (10 tests)

| Test | Vérification |
|---|---|
| Création complète | référence automatique, version scannée et comité enregistrés en une fois |
| Le document peut être téléchargé | `GET /api/document-accords/{id}/fichier` renvoie le fichier |
| Un brouillon sans date de fin | reste `EN_NEGOCIATION` |
| Un accord définitif sans date de fin | refusé |
| Un comité sans président | refusé |
| Un scan dans un format non accepté | refusé |
| La modification | conserve la référence et remplace les membres du comité |
| Création avec un nouveau partenaire | le partenaire est créé avec l'accord |
| Recherche par mot-clé et par région | `recherche.contains` et `region.equals` renvoient les bons accords |
| Prochaine référence | suit la dernière référence de l'année |

### `GestionPartenairesIT` : écrans Partenaires et demandes (4 tests)

| Test | Vérification |
|---|---|
| Un partenaire avec des accords ne peut pas être supprimé | `DELETE /api/partenaires/{id}` renvoie 400 `error.partenaireavecaccords`, le partenaire est toujours en base |
| Un partenaire sans accord peut être supprimé | Réponse 204, le partenaire n'est plus en base |
| Le gestionnaire consulte et traite les demandes | `GET /api/demandes-partenariat` renvoie 200 ; `PATCH …?traitee=true` : la demande est marquée traitée en base |
| Les demandes sont refusées à un simple utilisateur | rôle `ROLE_USER` renvoie 403 |

### Tests générés par JHipster

JHipster génère un test d'intégration par contrôleur (création, lecture, modification, suppression, filtres)
et des tests techniques (sécurité JWT, architecture en couches avec ArchUnit…).
Nous les avons conservés ; certains ont été adaptés car l'utilisateur de test doit avoir le rôle `ROLE_GESTIONNAIRE`.

## 7.4 Tests unitaires du frontend

Commande : `cd frontend && npm test`, soit **20 tests** dans 10 fichiers.

| Fichier | Vérification |
|---|---|
| `regles-formulaire.spec.ts` | Date de fin postérieure à la signature ; accord parent obligatoire pour un avenant ; partenaire existant ou nouveau partenaire avec son pays ; président obligatoire dès qu'un membre est saisi ; format et taille de la version scannée ; date de réalisation obligatoire pour une activité réalisée |
| `export-csv.spec.ts` | Les valeurs contenant `;` ou des guillemets sont correctement protégées dans le CSV |
| `world-map.spec.ts` | Dakar est placé à la position de la maquette (45,16 % ; 48,02 %) ; une courbe est tracée vers chaque ville sauf Dakar |
| `status-badge.spec.ts` | La pastille « Échéance proche » est orange |
| `section-accords.spec.ts` | Les 3 accords les plus récents sont affichés ; la recherche ignore les accents (« senegal » trouve « Sénégal ») et le filtre par type fonctionne |
| `section-partenaires.spec.ts` | Calcul des initiales affichées dans la pastille d'un partenaire |
| `modeles-documents.spec.ts` | Un modèle doit être un PDF, DOC ou DOCX de 10 Mo au maximum |
| `administration.spec.ts` | Le profil (administrateur, gestionnaire, aucun) est déduit des rôles ; changer de profil conserve `ROLE_USER` |
| `connexion.spec.ts` | Le message d’erreur distingue mauvais identifiants (401), serveur arrêté et refus du serveur (403…) |
| `app.spec.ts` | Le composant racine se crée |

Les règles du formulaire sont testées côté frontend **et** côté backend : le frontend les vérifie pour aider l'utilisateur
pendant la saisie, et le backend les revérifie car on ne peut pas faire confiance à ce qu'envoie un navigateur.

## 7.5 Tests manuels (recette)

| N° | Scénario | Résultat attendu | Résultat obtenu |
|---|---|---|---|
| R-01 | Ouvrir le site public sans être connecté | Chiffres clés, partenaires, carte, accords publics et modèles affichés | |
| R-02 | Filtrer les partenaires par « Europe » | Seuls les partenaires européens s'affichent | |
| R-03 | Envoyer une demande de partenariat | Message de confirmation | |
| R-04 | Ouvrir `/admin/tableau-de-bord` sans être connecté | Redirection vers `/connexion` | |
| R-05 | Se connecter avec un mauvais mot de passe | Message d'erreur | |
| R-06 | Se connecter en `fatou.diop` | Tableau de bord affiché | |
| R-07 | Créer un accord avec une date de fin avant la signature | Message d'erreur, accord non créé | |
| R-08 | Créer un avenant sans accord parent | Message d'erreur | |
| R-09 | Créer un accord complet avec scan PDF et comité | Fiche de l'accord affichée avec le PDF et le comité | |
| R-10 | Joindre un fichier de plus de 10 Mo | Message d'erreur | |
| R-11 | Rechercher « lyon » avec le statut « Actif » | Accords actifs avec un partenaire lyonnais | |
| R-12 | Exporter la recherche en CSV et l'ouvrir dans Excel | Accents et colonnes corrects | |
| R-13 | Créer un accord qui se termine dans 30 jours | Statut « Échéance proche », visible dans les échéances du tableau de bord | |
| R-14 | Cocher « visible sur le site public » sur un accord | L'accord apparaît dans les accords récents du site public | |
| R-15 | Cliquer sur une ville de la cartographie puis exporter en PNG | Panneau de détail mis à jour, image téléchargée | |
| R-16 | Se déconnecter puis revenir sur `/admin/accords` | Redirection vers `/connexion` | |
| R-17 | Ajouter un partenaire avec ses coordonnées GPS | Il apparaît dans la liste (« Placé ») et sur la cartographie | |
| R-18 | Chercher le bouton « Supprimer » d'un partenaire qui a des accords | Le bouton n'est pas proposé | |
| R-19 | Envoyer une demande depuis le site public, puis la marquer comme traitée | La demande apparaît dans « Partenaires », puis passe en « Traitée » | |
| R-20 | Ajouter un modèle publié, puis le retirer du site | Il apparaît puis disparaît des « Documents à télécharger » du site public | |
| R-21 | Désactiver le compte `ousmane.ndiaye` (en tant que `mariama.sall`) puis tenter de se connecter avec | Connexion refusée | |
| R-22 | Se connecter en `fatou.diop` et ouvrir `/admin/administration` | Entrée absente du menu, redirection vers le tableau de bord | |
| R-23 | Jouer le parcours de démonstration complet (guide utilisateur § 6.11) : convention signée, scan, recherche, comité, activité et son déroulement, fiche complète | Chaque étape donne le résultat attendu du § 6.11 | |

La colonne « Résultat obtenu » est à remplir lors de la recette.

## 7.6 Résultats

Dernière exécution (6 décembre 2026) :

| Commande | Résultat |
|---|---|
| `./mvnw verify` (backend) | **102 tests unitaires** et **358 tests d'intégration** réussis, 0 échec (dont les 15 + 3 + 10 + 10 + 4 tests écrits par nous) |
| `npm test` (frontend) | **20 tests** réussis dans 10 fichiers, 0 échec |
| `npm run build` (frontend) | compilation de production réussie |
| Parcours de démonstration (§ 6.11 du guide) | joué de bout en bout dans un navigateur (Chromium piloté par script) : 7 étapes réussies, aucune erreur dans la console |

## 7.7 Limites

- Il n'y a pas de **tests de bout en bout** automatisés (qui piloteraient un navigateur, avec Cypress ou Playwright) :
  les parcours complets sont vérifiés manuellement (§ 7.5).
- Les composants Angular des écrans du gestionnaire ne sont pas tous testés unitairement : nous avons testé
  en priorité la **logique** (validations, export) plutôt que l'affichage.
- Les tests d'intégration nécessitent **Docker** (Testcontainers) ; sans Docker, seuls les tests unitaires (`./mvnw test`)
  peuvent être lancés.

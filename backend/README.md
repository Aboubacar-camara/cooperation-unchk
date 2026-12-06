# Backend — API de gestion des accords de coopération (UNCHK)

API REST de la plateforme du **Service de la Coopération** de l'Université numérique Cheikh Hamidou Kane.
Elle a été générée avec **JHipster 9** (option `skipClient` : pas de frontend généré) à partir du modèle
[`cooperation.jdl`](cooperation.jdl), puis complétée par le code métier (commenté en français).

## Prérequis

| Outil | Version |
|---|---|
| JDK | 21 ou plus (développé avec Java 25) |
| PostgreSQL | 15 ou plus (ou Docker) |
| Maven | inutile : le *Maven Wrapper* `./mvnw` est fourni |

## 1. Créer la base de données de développement

Avec Docker (le plus simple) :

```bash
docker run -d --name coop-postgres -p 5432:5432 \
  -e POSTGRES_DB=cooperation -e POSTGRES_USER=coop_user -e POSTGRES_PASSWORD=coop_pass_2026 postgres:17
```

Ou avec un PostgreSQL installé localement :

```sql
CREATE USER coop_user WITH PASSWORD 'coop_pass_2026';
CREATE DATABASE cooperation OWNER coop_user;
```

Ces identifiants sont ceux du **profil de développement** uniquement (`src/main/resources/config/application-dev.yml`).

## 2. Lancer l'API

```bash
./mvnw            # démarre l'API sur http://localhost:8080 (profil dev)
```

Au premier démarrage, **Liquibase** crée les tables et charge les **données de démonstration**
(contexte `dev`) : 13 partenaires fictifs des maquettes (Lyon, Bamako, Dakar, Montréal, Kigali, Séoul…)
avec les coordonnées GPS de leur ville, 18 accords, comités de suivi, activités et modèles de documents.
Le statut des accords (actif, échéance proche, expiré) est **recalculé au démarrage** puis chaque nuit.

Autres commandes :

```bash
./mvnw -DskipTests compile   # vérifier la compilation
./mvnw test                  # tests unitaires
./mvnw verify                # tests unitaires + tests d'intégration (nécessite Docker : Testcontainers)
```

## 3. Comptes de test

| Identifiant | Mot de passe | Rôles |
|---|---|---|
| `admin` | `admin` | `ROLE_ADMIN`, `ROLE_GESTIONNAIRE` |
| `gestionnaire` | `gestionnaire` | `ROLE_GESTIONNAIRE` |

Pour obtenir un jeton JWT :

```bash
curl -X POST http://localhost:8080/api/authenticate \
  -H "Content-Type: application/json" \
  -d '{"username":"gestionnaire","password":"gestionnaire"}'
# → {"id_token":"eyJ..."} à envoyer ensuite dans l'en-tête  Authorization: Bearer eyJ...
```

## 4. Documentation de l'API (Swagger)

Connecté en **admin**, la documentation interactive est disponible sur
<http://localhost:8080/admin/docs> (description OpenAPI brute : `/v3/api-docs`).

## 5. Principales adresses

| Méthode | URL | Accès | Description |
|---|---|---|---|
| POST | `/api/authenticate` | public | Connexion, renvoie un jeton JWT |
| GET | `/api/public/partenaires` | public | Partenaires (site public, cartographie) |
| GET | `/api/public/accords` | public | Accords marqués « visibles sur le site public » |
| GET | `/api/public/statistiques` | public | Chiffres clés (accords actifs, partenaires, pays, régions) |
| GET | `/api/public/modeles` | public | Modèles de documents publiés |
| GET | `/api/public/modeles/{id}/fichier` | public | Téléchargement d'un modèle |
| GET | `/api/dashboard` | gestionnaire | Indicateurs du tableau de bord |
| GET/POST/PUT/PATCH/DELETE | `/api/accords`, `/api/partenaires`, `/api/activites`, `/api/comite-suivis`, `/api/membre-comites`, `/api/document-accords`, `/api/modele-documents` | gestionnaire | Gestion des données (CRUD JHipster) |
| GET | `/api/accords?intitule.contains=…&type.equals=…&statut.equals=…` | gestionnaire | Recherche multicritère paginée |
| — | `/api/admin/**` | admin | Gestion des utilisateurs |

## 6. Règles métier

Elles se trouvent dans `service/AccordRegles.java` (testées par `AccordReglesTest`) et sont appliquées par `AccordService` :

- **Statut calculé** : date de fin dépassée → `EXPIRE` ; à moins de 90 jours → `ECHEANCE_PROCHE` ; sinon `ACTIF`
  (un accord `EN_NEGOCIATION` garde son statut) ;
- la **date de fin** doit être postérieure à la date de signature ;
- un **avenant** doit obligatoirement avoir un accord parent ;
- la **référence** d'un accord est unique.

Une règle non respectée renvoie une erreur **400** avec un message en français et un code (`error.referenceexiste`,
`error.datefininvalide`, `error.avenantsansparent`, `error.parentinvalide`).

## 7. Organisation du code (`src/main/java/sn/unchk/cooperation/`)

| Dossier | Rôle |
|---|---|
| `domain/` | Entités JPA (`Accord`, `Partenaire`, `Activite`…) et énumérations |
| `repository/` | Accès aux données (Spring Data JPA) |
| `service/` | Logique métier ; `dto/` objets échangés avec le frontend ; `mapper/` conversions MapStruct |
| `web/rest/` | Contrôleurs REST (`/api/...`) |
| `security/`, `config/` | Sécurité JWT, rôles, CORS (autorise `http://localhost:4200`), configuration |

Fichiers ajoutés au code généré : `AccordRegles`, `RegleMetierException`, `SitePublicService`, `TableauDeBordService`,
`SitePublicResource`, `TableauDeBordResource`, les DTO publics (`*PublicDTO`, `TableauDeBordDTO`),
le changelog Liquibase `20261206000000_donnees_demonstration.xml` et le dossier `liquibase/demo/`.

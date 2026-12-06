# 4. API REST

Le backend expose une API REST au format **JSON** sur `http://localhost:8080`.
La documentation interactive complète (Swagger UI) est disponible en profil `dev`, connecté en administrateur,
sur <http://localhost:8080/admin/docs>.

## 4.1 Conventions

- **Authentification** : on obtient un jeton par `POST /api/authenticate`, puis on l'envoie dans chaque requête
  protégée avec l'en-tête `Authorization: Bearer <jeton>`.
- **Codes de retour** : `200` (succès), `201` (création), `204` (suppression), `400` (règle métier ou donnée invalide),
  `401` (non connecté), `403` (rôle insuffisant), `404` (introuvable).
- **Pagination** : `?page=0&size=20&sort=dateSignature,desc` ; le nombre total de résultats est renvoyé dans l'en-tête
  `X-Total-Count`.
- **Erreurs métier** : réponse `400` avec un message en français et un code, par exemple `error.datefininvalide`.

Rôles : **public** = sans connexion ; **gestionnaire** = `ROLE_GESTIONNAIRE` ou `ROLE_ADMIN` ; **admin** = `ROLE_ADMIN`.

## 4.2 Authentification

| Méthode | URL | Rôle requis | Description |
|---|---|---|---|
| POST | `/api/authenticate` | public | Connexion ; corps `{"username","password","rememberMe"}` ; renvoie `{"id_token": "..."}` |
| GET | `/api/account` | connecté | Informations sur l'utilisateur connecté (identifiant, nom, rôles) |

## 4.3 API publique (site public)

| Méthode | URL | Rôle requis | Description |
|---|---|---|---|
| GET | `/api/public/statistiques` | public | Chiffres clés : accords actifs, partenaires, pays, répartition par région |
| GET | `/api/public/partenaires` | public | Partenaires avec ville, région et coordonnées GPS (liste et carte) |
| GET | `/api/public/accords` | public | Accords **visibles sur le site public** uniquement |
| GET | `/api/public/modeles` | public | Modèles de documents **publiés** |
| GET | `/api/public/modeles/{id}/fichier` | public | Téléchargement du fichier d'un modèle |
| POST | `/api/public/demandes-partenariat` | public | Formulaire « Devenir partenaire » (établissement, e-mail, projet) |

## 4.4 Espace gestionnaire

### Écrans spécifiques (code ajouté au code généré)

| Méthode | URL | Rôle requis | Description |
|---|---|---|---|
| GET | `/api/dashboard` | gestionnaire | Indicateurs du tableau de bord : KPI, accords par type, par région, échéances < 90 jours, activités récentes |
| GET | `/api/accords/{id}/fiche` | gestionnaire | Fiche complète : accord, partenaire, activités, documents, comité et membres, avenants |
| GET | `/api/accords/prochaine-reference` | gestionnaire | Prochaine référence libre, par exemple `AC-2026-019` |
| POST | `/api/accords/formulaire` | gestionnaire | Création d'un accord complet **en une transaction** : nouveau partenaire éventuel, accord, version scannée (base64), comité de suivi |
| PUT | `/api/accords/{id}/formulaire` | gestionnaire | Modification d'un accord complet (la référence ne change pas) |
| GET | `/api/document-accords/{id}/fichier` | gestionnaire | Contenu d'un document joint (ouverture du PDF) |
| GET | `/api/demandes-partenariat` | gestionnaire | Demandes reçues par le formulaire « Devenir partenaire », les plus récentes d'abord |
| PATCH | `/api/demandes-partenariat/{id}?traitee=true` | gestionnaire | Marque une demande comme traitée (`traitee=false` pour la remettre à traiter) |

### Recherche multicritère des accords

| Méthode | URL | Rôle requis | Description |
|---|---|---|---|
| GET | `/api/accords` | gestionnaire | Liste paginée et filtrable |
| GET | `/api/accords/count` | gestionnaire | Nombre d'accords correspondant aux mêmes filtres |

Filtres disponibles (format JHipster `champ.opérateur=valeur`), combinables entre eux :

| Filtre | Exemple | Effet |
|---|---|---|
| `recherche.contains` | `recherche.contains=lyon` | Mot-clé cherché dans l'intitulé, la référence, le nom, le pays et la ville du partenaire (filtre ajouté par nous) |
| `intitule.contains` | `intitule.contains=mobilité` | Mot dans l'intitulé |
| `type.equals` | `type.equals=ACCORD_CADRE` | Type d'accord |
| `domaine.equals` | `domaine.equals=RECHERCHE` | Domaine de coopération |
| `region.equals` | `region.equals=EUROPE` | Région du partenaire (filtre ajouté par nous) |
| `statut.equals` / `statut.in` | `statut.in=ACTIF,ECHEANCE_PROCHE` | Statut |
| `dateSignature.greaterThan` | `dateSignature.greaterThan=2024-01-01` | Signé après une date |

Exemple :

```
GET /api/accords?recherche.contains=dakar&type.equals=CONVENTION_SPECIFIQUE&statut.equals=ACTIF&page=0&size=10&sort=dateSignature,desc
```

### Gestion des données (CRUD généré par JHipster)

Chaque entité possède les mêmes opérations :

| Méthode | URL | Description |
|---|---|---|
| GET | `/api/<entités>` | Liste (paginée pour les accords et les partenaires) |
| GET | `/api/<entités>/{id}` | Détail |
| POST | `/api/<entités>` | Création |
| PUT | `/api/<entités>/{id}` | Modification complète |
| PATCH | `/api/<entités>/{id}` | Modification partielle |
| DELETE | `/api/<entités>/{id}` | Suppression |

avec `<entités>` = `accords`, `partenaires`, `activites`, `comite-suivis`, `membre-comites`, `document-accords`,
`modele-documents`. Rôle requis : **gestionnaire**. Les règles métier (dates, avenant, référence unique, statut calculé)
s'appliquent aussi à `POST` et `PUT /api/accords`. `DELETE /api/partenaires/{id}` renvoie une erreur 400
(`error.partenaireavecaccords`) si le partenaire a des accords. `POST`, `PUT` et `PATCH /api/activites` refusent
une activité `REALISEE` sans `dateRealisation` (`error.activitesansdaterealisation`). Le déroulement d'une activité
est enregistré par `PUT /api/activites/{id}` (statut, date de réalisation, lieu, compte rendu dans `description`).

## 4.5 Administration

| Méthode | URL | Rôle requis | Description |
|---|---|---|---|
| GET / POST / PUT / DELETE | `/api/admin/users` | admin | Gestion des comptes utilisateurs (généré par JHipster) ; utilisé par l'écran « Administration » (`PUT /api/admin/users/{login}`) |
| GET | `/api/authorities` | admin | Liste des rôles |
| GET | `/admin/docs` | admin | Documentation Swagger |

## 4.6 Exemple complet avec `curl`

```bash
# 1. Connexion
TOKEN=$(curl -s -X POST http://localhost:8080/api/authenticate \
  -H "Content-Type: application/json" \
  -d '{"username":"fatou.diop","password":"Gestion2026!"}' | grep -o '"id_token" *: *"[^"]*"' | cut -d'"' -f4)

# 2. Tableau de bord
curl -s http://localhost:8080/api/dashboard -H "Authorization: Bearer $TOKEN"

# 3. Accords européens actifs
curl -s "http://localhost:8080/api/accords?region.equals=EUROPE&statut.equals=ACTIF" -H "Authorization: Bearer $TOKEN"

# 4. Sans jeton, l'API métier est refusée (401)
curl -i http://localhost:8080/api/accords
```

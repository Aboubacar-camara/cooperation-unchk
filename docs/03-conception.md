# 3. Conception

## 3.1 Modèle de données

Le modèle de données est décrit dans le fichier [`backend/cooperation.jdl`](../backend/cooperation.jdl),
écrit en **JDL** (*JHipster Domain Language*). Ce fichier est notre **source de vérité** : JHipster s'en sert pour générer
les entités JPA, les tables (changelogs Liquibase), les DTO, les services et les contrôleurs REST.

### Diagramme de classes

```mermaid
classDiagram
    direction LR

    class Partenaire {
        +String nom
        +String sigle
        +TypeOrganisme typeOrganisme
        +String pays
        +String ville
        +Region region
        +Double latitude
        +Double longitude
        +String siteWeb
        +String email
    }

    class Accord {
        +String reference  «unique»
        +String intitule
        +TypeAccord type
        +DomaineCooperation domaine
        +String objet
        +LocalDate dateSignature
        +LocalDate dateEntreeVigueur
        +LocalDate dateFin
        +Reconduction reconduction
        +StatutAccord statut
        +Boolean visiblePublic
    }

    class DocumentAccord {
        +String nomFichier
        +TypeDocument typeDocument
        +byte[] fichier
    }

    class Activite {
        +String titre
        +String description
        +LocalDate datePrevue
        +LocalDate dateRealisation
        +StatutActivite statut
        +String lieu
    }

    class ComiteSuivi {
        +String nom
        +LocalDate dateCreation
    }

    class MembreComite {
        +String nomComplet
        +String fonction
        +RoleComite role
        +Etablissement etablissement
        +String email
    }

    class ModeleDocument {
        +String titre
        +TypeModele type
        +byte[] fichier
        +Boolean publie
    }

    class DemandePartenariat {
        +String etablissement
        +String email
        +String projet
        +Instant dateDemande
        +Boolean traitee
    }

    Partenaire "1" --> "0..*" Accord : signe
    Accord "0..*" --> "0..1" Accord : accordParent
    Accord "1" *-- "0..*" DocumentAccord : documents
    Accord "1" *-- "0..*" Activite : activités
    Accord "1" -- "0..1" ComiteSuivi : suivi par
    ComiteSuivi "1" *-- "0..*" MembreComite : membres
```

Les énumérations utilisées sont :

| Énumération | Valeurs |
|---|---|
| `Region` | SENEGAL, AFRIQUE, EUROPE, AMERIQUES, ASIE |
| `TypeOrganisme` | UNIVERSITE, INSTITUT, ENTREPRISE, ORGANISATION, COLLECTIVITE |
| `TypeAccord` | ACCORD_CADRE, CONVENTION_SPECIFIQUE, MEMORANDUM, AVENANT |
| `DomaineCooperation` | FORMATION, RECHERCHE, MOBILITE, STAGES |
| `Reconduction` | AUCUNE, TACITE, EXPRESSE |
| `StatutAccord` | EN_NEGOCIATION, ACTIF, ECHEANCE_PROCHE, EXPIRE |
| `TypeDocument` | VERSION_SIGNEE, AVENANT, COMPTE_RENDU, AUTRE |
| `RoleComite` | PRESIDENT, CO_PRESIDENT, SECRETAIRE, MEMBRE |
| `Etablissement` | UNCHK, PARTENAIRE |
| `StatutActivite` | PROGRAMMEE, REALISEE, ANNULEE |
| `TypeModele` | MODELE_ACCORD, MODELE_AVENANT, LISTE_CONVENTIONS, AUTRE |

> **Analyse détaillée, classe par classe** : ouvrir [`analyse-diagramme-de-classes.html`](analyse-diagramme-de-classes.html)
> dans un navigateur. Le diagramme y est cliquable ; chaque classe a sa fiche (attributs avec type et contraintes,
> relations avec cardinalités et clé étrangère, règles métier, écrans concernés), suivie d'une synthèse des relations
> et des 11 énumérations. Utile comme support de soutenance.

### Explication des entités

- **Partenaire** : l'organisme avec lequel l'UNCHK signe des accords (université, institut, entreprise, organisation,
  collectivité). Nous y avons ajouté la `region` et les coordonnées GPS (`latitude`, `longitude`) de la ville :
  elles servent aux statistiques par zone et à placer le partenaire sur la carte.
- **Accord** : l'entité centrale. Sa `reference` (par exemple `AC-2026-019`) est unique. Le champ `statut` est stocké
  en base mais **calculé** par le service à partir de la date de fin (règle des 90 jours) ; le stocker permet de filtrer
  rapidement les accords par statut dans la recherche. `visiblePublic` indique si l'accord apparaît sur le site public.
- **DocumentAccord** : un fichier rattaché à un accord, en particulier la **version scannée signée**. Le contenu du fichier
  est stocké en base (type `Blob`) : c'est plus simple à mettre en place qu'un stockage de fichiers séparé.
- **Activite** : une action menée dans le cadre d'un accord (mobilité, séminaire, formation…), programmée ou réalisée.
- **ComiteSuivi** et **MembreComite** : le comité chargé de suivre la mise en œuvre d'un accord et ses membres,
  issus de l'UNCHK ou de l'établissement partenaire.
- **ModeleDocument** : un modèle (accord type, avenant type…) que le service propose au téléchargement ;
  seuls les modèles `publie = true` sont visibles sur le site public.
- **DemandePartenariat** : une demande envoyée par le formulaire « Devenir partenaire » du site public.
  Cette entité n'est pas dans le JDL : nous l'avons écrite à la main car elle ne fait pas partie du cœur métier
  (pas de CRUD généré ni de DTO MapStruct). Le gestionnaire la consulte et la marque comme traitée depuis l'écran « Partenaires ».

### Explication des relations

| Relation | Cardinalité | Signification |
|---|---|---|
| Partenaire → Accord | 1 – N | Un partenaire peut signer plusieurs accords ; un accord a exactement un partenaire. |
| Accord → Accord (`accordParent`) | N – 1 (réflexive) | Un **avenant** modifie un accord existant : il référence son accord parent. Un accord peut avoir plusieurs avenants. |
| Accord → DocumentAccord | 1 – N | Un accord possède plusieurs documents (version signée, comptes rendus…). |
| Accord → Activite | 1 – N | Un accord donne lieu à plusieurs activités. |
| Accord ↔ ComiteSuivi | 1 – 1 | Chaque accord a **au plus** un comité de suivi ; un comité suit un seul accord. |
| ComiteSuivi → MembreComite | 1 – N | Un comité compte plusieurs membres. |

## 3.2 Architecture générale

Nous avons **séparé** l'application en deux projets indépendants, chacun dans son dossier :

- `backend/` : une **API REST** Spring Boot qui contient les données, les règles métier et la sécurité ;
- `frontend/` : une **application Angular** qui s'exécute dans le navigateur et appelle l'API en JSON.

```mermaid
flowchart LR
    subgraph Navigateur
        SP["Site public<br/>(visiteur)"]
        EG["Espace gestionnaire<br/>(gestionnaire, admin)"]
    end

    subgraph Frontend["Frontend Angular (port 4200)"]
        CMP["Composants<br/>features/ + shared/"]
        SRV["Services API<br/>+ intercepteur JWT"]
    end

    subgraph Backend["Backend Spring Boot (port 8080)"]
        API["API REST /api/**"]
    end

    DB[("PostgreSQL<br/>base cooperation")]

    SP --> CMP
    EG --> CMP
    CMP --> SRV
    SRV -- "HTTP + JSON<br/>Authorization: Bearer &lt;JWT&gt;" --> API
    API -- "JPA / SQL" --> DB
```

Cette séparation présente plusieurs avantages : chaque partie peut être développée, testée et lancée séparément ;
l'API pourrait servir plus tard à une application mobile ; et le rôle de chaque partie est clair
(le backend garantit les règles, le frontend s'occupe de l'affichage).

En développement, Angular redirige les appels `/api/...` vers le port 8080 grâce à un **proxy**
(`frontend/proxy.conf.json`). Le backend autorise aussi `http://localhost:4200` dans sa configuration **CORS**.

### Architecture en couches du backend

```mermaid
flowchart TB
    C["<b>web/rest</b><br/>Contrôleurs REST<br/>AccordResource, FicheAccordResource,<br/>SitePublicResource, TableauDeBordResource…"]
    S["<b>service</b><br/>Logique métier et transactions<br/>AccordService, AccordRegles, FicheAccordService,<br/>TableauDeBordService, SitePublicService…"]
    M["<b>service/dto + service/mapper</b><br/>Objets échangés avec le frontend<br/>(conversion par MapStruct)"]
    R["<b>repository</b><br/>Accès aux données (Spring Data JPA)<br/>AccordRepository, PartenaireRepository…"]
    D["<b>domain</b><br/>Entités JPA et énumérations"]
    DB[("PostgreSQL")]
    SEC["<b>security + config</b><br/>JWT, rôles, CORS"]

    C --> S
    S --> M
    S --> R
    R --> D
    D --> DB
    SEC -. "filtre chaque requête" .-> C
```

| Couche | Rôle | Exemple |
|---|---|---|
| `web/rest` | Reçoit la requête HTTP, appelle le service, renvoie la réponse et le code HTTP | `FicheAccordResource` : `POST /api/accords/formulaire` |
| `service` | Contient les règles métier et ouvre les transactions | `AccordRegles.calculerStatut(...)`, `FicheAccordService.enregistrer(...)` |
| `service/dto` | Objets transmis au frontend : on n'expose pas directement les entités | `AccordDTO`, `FicheAccordDTO`, `TableauDeBordDTO` |
| `service/mapper` | Conversion entité ↔ DTO générée par MapStruct | `AccordMapper` |
| `repository` | Requêtes en base sans écrire de SQL | `AccordRepository extends JpaRepository` |
| `domain` | Classes Java correspondant aux tables | `Accord`, `Partenaire` |

Chaque couche ne parle qu'à la couche juste en dessous. Ainsi, les règles métier sont à **un seul endroit**
(`service/`) et peuvent être testées sans démarrer le serveur (voir [07-tests.md](07-tests.md)).

### Organisation du frontend

```
frontend/src/app/
├── core/       → ce qui n'est pas visuel : modèles TypeScript, services API, authentification (JWT, intercepteur, garde)
├── shared/     → composants réutilisables : menu latéral, en-tête, carte KPI, pastille de statut, carte du monde
└── features/   → les écrans : public/ (site public), auth/ (connexion), admin/ (espace gestionnaire)
```

Les composants Angular sont **standalone** (sans module) et utilisent les **signaux** pour l'état de l'écran.
Les formulaires utilisent les **Reactive Forms** : un `FormGroup` par section et un `FormArray` pour les membres du comité.

## 3.3 Choix techniques

| Technologie | Pourquoi nous l'avons choisie |
|---|---|
| **Java + Spring Boot** | Technologie imposée par le cours et très utilisée en entreprise. Spring Boot fournit un serveur web intégré, l'injection de dépendances et une configuration par défaut qui évite beaucoup de code technique. |
| **JHipster 9** | À partir d'un seul fichier JDL, il génère les entités, les tables, les DTO, les services, les contrôleurs, la sécurité JWT et des tests. Cela nous a fait gagner beaucoup de temps sur le code répétitif (CRUD) pour nous concentrer sur le **code métier**. Nous avons utilisé l'option `skipClient` car nous voulions écrire nous-mêmes le frontend pour respecter le design. |
| **PostgreSQL** | Base de données relationnelle libre, robuste et gratuite. Nos données sont fortement liées (partenaire, accord, comité…) : un modèle relationnel convient bien. Nous utilisons la même base en développement et en production pour éviter les surprises. |
| **Liquibase** | Crée et fait évoluer les tables avec des fichiers versionnés dans Git ; il charge aussi les données de démonstration (contexte `dev`). |
| **Spring Data JPA** | Évite d'écrire le SQL des opérations courantes ; les filtres de recherche de JHipster (`Criteria`) s'appuient dessus. |
| **MapStruct** | Génère à la compilation la conversion entre entités et DTO, sans code écrit à la main. |
| **JWT** (JSON Web Token) | Authentification **sans session** adaptée à une API REST séparée du frontend : après connexion, le navigateur envoie le jeton dans chaque requête, et le serveur vérifie sa signature et les rôles qu'il contient. |
| **Angular** | Framework imposé par le cours, structuré (composants, services, routage, formulaires) et écrit en TypeScript, ce qui détecte beaucoup d'erreurs à la compilation. |
| **SCSS sans bibliothèque UI** | Le design de l'UNCHK a été validé à l'avance : une bibliothèque comme Angular Material aurait imposé son propre style. Les couleurs et polices de `DESIGN.md` sont des **variables CSS** (`frontend/src/styles/_variables.scss`). |
| **JUnit 5, Testcontainers, Vitest** | Outils de test fournis par JHipster (backend) et Angular (frontend). |

## 3.4 Sécurité

```mermaid
sequenceDiagram
    actor G as Gestionnaire
    participant F as Frontend Angular
    participant B as Backend Spring Boot

    G->>F: identifiant + mot de passe
    F->>B: POST /api/authenticate
    B-->>F: { id_token: "eyJ..." }
    F->>F: conserve le jeton (localStorage ou sessionStorage)
    G->>F: ouvre /admin/accords
    F->>F: authGuard vérifie le rôle
    F->>B: GET /api/accords<br/>Authorization: Bearer eyJ...
    B->>B: vérifie la signature et le rôle
    B-->>F: 200 + liste des accords
```

| Adresse | Accès |
|---|---|
| `GET /api/public/**`, `POST /api/public/demandes-partenariat`, `POST /api/authenticate` | Tout le monde |
| `/api/admin/**` | `ROLE_ADMIN` |
| autres `/api/**` | `ROLE_GESTIONNAIRE` ou `ROLE_ADMIN` |

La garde Angular (`authGuard`) améliore seulement le confort (elle évite d'afficher une page vide) :
la **vraie protection** est faite par le backend, qui refuse toute requête sans jeton valide.

## 3.5 Design

Le design a été défini et validé avant le développement (`docs/design/DESIGN.md` et six maquettes HTML).
Les couleurs sont tirées du logo de l'UNCHK (bleu `#086FB7`, vert `#00A346`, orange `#E08121`, marine `#214254`),
les titres utilisent **Barlow Condensed** en majuscules et le texte **Nunito**. Le motif signature est
une **barre tricolore** bleu / vert / orange.

La **cartographie** est un composant partagé (`shared/world-map`) utilisé par le site public et l'espace gestionnaire.
Elle place chaque ville par une projection simple (`x = (longitude + 180) / 360`, `y = (80 − latitude) / 136`)
et trace des courbes animées depuis Dakar vers chaque partenaire.

# Plateforme de gestion des accords de coopération — UNCHK

Application web du **Service de la Coopération** de l'**Université numérique Cheikh Hamidou Kane** (UNCHK, Sénégal),
réalisée dans le cadre du **Projet Opérationnel de Master 1 Génie Logiciel**.

Elle permet de gérer les accords de coopération de l'université (accords-cadres, conventions spécifiques, mémorandums,
avenants), leurs partenaires, leurs documents, leurs comités de suivi et leurs activités, et d'en publier une partie
sur un **site public**.

## Fonctionnalités

**Site public** (sans compte)

- chiffres clés, partenaires filtrables par région, cartographie animée des partenariats ;
- accords récents rendus publics, modèles de documents à télécharger ;
- formulaire « Devenir partenaire ».

**Espace gestionnaire** (connexion JWT)

- tableau de bord : indicateurs, répartitions, échéances à moins de 90 jours, activités récentes ;
- recherche multicritère paginée avec export CSV ;
- fiche complète d'un accord : activités, version scannée, comité de suivi, avenants ;
- formulaire d'accord en 6 sections avec comité de suivi dynamique ;
- cartographie filtrable avec export PNG ;
- gestion des partenaires (dont leurs coordonnées GPS) et traitement des demandes de partenariat ;
- gestion des modèles de documents publiés sur le site public ;
- administration des comptes utilisateurs (réservée à l'administrateur).

**Règles métier** : statut calculé (« échéance proche » à moins de 90 jours), date de fin postérieure à la signature,
avenant rattaché à un accord parent, référence unique générée automatiquement.

## Captures d'écran

| Site public | Tableau de bord |
|---|---|
| ![Site public](docs/captures/01-site-public-accueil.png) | ![Tableau de bord](docs/captures/06-tableau-de-bord.png) |
| **Fiche accord** | **Cartographie** |
| ![Fiche accord](docs/captures/09-fiche-accord.png) | ![Cartographie](docs/captures/10-cartographie.png) |

## Technologies

| Partie | Technologies |
|---|---|
| Backend | Java 25 (compatible 21+), Spring Boot, JHipster 9, Spring Data JPA, Liquibase, Spring Security + JWT, MapStruct, JUnit 5 |
| Base de données | PostgreSQL |
| Frontend | Angular (composants standalone, Reactive Forms), SCSS sans bibliothèque d'interface |

## Démarrage rapide

Prérequis : JDK 21+, Node.js 22+, PostgreSQL ou Docker.

```bash
# 1. Base de données (identifiants de développement uniquement)
docker run -d --name coop-postgres -p 5432:5432 \
  -e POSTGRES_DB=cooperation -e POSTGRES_USER=coop_user -e POSTGRES_PASSWORD=coop_pass_2026 postgres:17

# 2. Backend → http://localhost:8080
cd backend
./mvnw

# 3. Frontend (dans un second terminal) → http://localhost:4200
cd frontend
npm install
npm start
```

Comptes de démonstration : `mariama.sall` / `Admin2026!` (administratrice) et `fatou.diop` / `Gestion2026!` (gestionnaire) —
liste complète dans [docs/05-installation-et-lancement.md](docs/05-installation-et-lancement.md#56-comptes-de-test).

Le détail (installation sans Docker, problèmes fréquents) se trouve dans
[docs/05-installation-et-lancement.md](docs/05-installation-et-lancement.md).

## Structure du dépôt

```
cooperation-unchk/
├── backend/          # API REST Spring Boot générée par JHipster (sans client) — voir backend/README.md
│   └── cooperation.jdl   # modèle de données (source de vérité des entités)
├── frontend/         # application Angular : site public + espace gestionnaire — voir frontend/README.md
├── docs/             # documentation du projet
│   ├── design/       # charte graphique (DESIGN.md) et maquettes HTML validées
│   └── captures/     # captures d'écran
├── CLAUDE.md         # consignes du projet
└── README.md
```

## Documentation

| Document | Contenu |
|---|---|
| [01 — Présentation](docs/01-presentation.md) | Contexte, problématique, objectifs |
| [02 — Analyse des besoins](docs/02-analyse-des-besoins.md) | Acteurs, besoins, cas d'utilisation |
| [03 — Conception](docs/03-conception.md) | Diagramme de classes, architecture, choix techniques |
| [Analyse du diagramme de classes](docs/analyse-diagramme-de-classes.html) | Page interactive : chaque classe, ses attributs et ses relations, une par une (à ouvrir dans un navigateur) |
| [04 — API REST](docs/04-api-rest.md) | Principaux points d'accès de l'API |
| [05 — Installation et lancement](docs/05-installation-et-lancement.md) | Prérequis, base de données, lancement |
| [06 — Guide utilisateur](docs/06-guide-utilisateur.md) | Parcours pas à pas |
| [07 — Tests](docs/07-tests.md) | Stratégie et résultats des tests |
| [08 — Bilan](docs/08-bilan.md) | Difficultés, limites, perspectives |
| [Journal de bord](docs/journal-de-bord.md) | Suivi hebdomadaire |
| [Vidéo de démonstration](docs/video/demonstration-application.mp4) | Parcours complet de l'application en 4 minutes, avec le [texte de présentation](docs/video/texte-de-presentation.md) |
| [Version PDF du dossier](docs/pdf/) | Les parties 01 à 08 en PDF, une par fichier, et l'annexe « Diagramme de classes UML » (diagramme complet et validation face au code) |
| [Charte graphique](docs/design/DESIGN.md) | Couleurs, typographie, composants, maquettes |

## Auteur

Aboubacar Camara — Master 1 Génie Logiciel, Université numérique Cheikh Hamidou Kane.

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


## Technologies

| Partie | Technologies |
|---|---|
| Backend | Java 25 (compatible 21+), Spring Boot, JHipster 9, Spring Data JPA, Liquibase, Spring Security + JWT, MapStruct, JUnit 5 |
| Base de données | PostgreSQL |
| Frontend | Angular (composants standalone, Reactive Forms), SCSS sans bibliothèque d'interface |

## Démarrage rapide

Prérequis : JDK 21+, Node.js 22+, PostgreSQL ou Docker.

# 1. Base de données (identifiants de développement uniquement)
docker run -d --name coop-postgres -p 5432:5432 \
  -e POSTGRES_DB=cooperation -e POSTGRES_USER=coop_user -e POSTGRES_PASSWORD=coop_pass_2026 postgres:17

```bash
java -version
docker --version
docker start coop-postgres

# 2. Backend → http://localhost:8080
cd backend
./mvnw

# 3. Frontend (dans un second terminal) → http://localhost:4200
cd frontend
npm install
npm start
```

Comptes de démonstration : `admin` / `Admin2026!` (administratrice) et `fatou.diop` / `Gestion2026!` (gestionnaire) —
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
```

## Auteur

Aboubacar Camara — Master 1 Génie Logiciel, Université numérique Cheikh Hamidou Kane.

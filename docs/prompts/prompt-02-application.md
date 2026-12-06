# Prompt n°2 — Construction de l'application (backend + frontend + documentation)

> À exécuter **phase par phase**. À la fin de chaque phase : commit, push, résumé de ce qui a été fait, puis **STOP** et attendre que j'écrive « continue ».

## Qui je suis / ce que j'attends

Je suis étudiant en Master 1 Génie Logiciel (UNCHK, Sénégal). Ce dépôt est mon **Projet Opérationnel** : une application web de gestion des accords de coopération de l'université. Je débute en Java : le code doit rester **simple, lisible et expliqué**, comme un projet d'étudiant bien fait — pas une architecture d'entreprise sur-dimensionnée. Je dois pouvoir **expliquer chaque fichier** à mon enseignant.

Lis d'abord : `CLAUDE.md`, `cooperation.jdl`, `docs/architecture.md` (s'ils existent), puis **`docs/design/DESIGN.md` et toutes les maquettes de `docs/design/maquettes/`**.

## Règles générales

- **Séparer le backend et le frontend** dans deux dossiers à la racine : `backend/` et `frontend/`.
- **Respecter strictement le design** de `docs/design/` : mêmes couleurs, polices, textes, mises en page, composants et animations. Les maquettes sont la référence visuelle ; ne pas inventer un autre style.
- Langue : interface en **français**, noms métier en français (Accord, Partenaire, Activite…), commentaires en français.
- Commits conventionnels en français (`feat:`, `fix:`, `docs:`, `chore:`…), petits et fréquents.
- Ne jamais committer de secret réel. Les identifiants de dev (`coop_user` / `coop_pass_2026`) vont dans la config de dev uniquement.
- Si une commande ne peut pas s'exécuter dans cet environnement (Docker, base PostgreSQL locale…), ne bloque pas : vérifie au minimum que le code **compile** (`./mvnw -DskipTests compile`, `npm run build`) et note la limite dans le résumé.

## Stack technique (imposée par le cours)

| Partie | Technologies |
|---|---|
| Backend | Java 25 (compatible 21+), Spring Boot, **JHipster 9** (option `skipClient`), Maven Wrapper, Spring Data JPA, Liquibase, Spring Security + **JWT**, JUnit 5 |
| Base de données | **PostgreSQL** en dev et en prod — dev : `jdbc:postgresql://localhost:5432/cooperation`, user `coop_user`, mot de passe `coop_pass_2026` |
| Frontend | **Angular** (dernière version stable compatible Node 22), composants standalone, Router, HttpClient, Reactive Forms, **SCSS** avec variables CSS issues de `DESIGN.md` (pas de bibliothèque UI qui changerait le design) |
| Outils | Git/GitHub, IntelliJ IDEA, WebStorm |

## Arborescence cible

```
cooperation-unchk/
├── backend/                  # API REST Spring Boot (générée par JHipster, sans client)
│   ├── src/main/java/sn/unchk/cooperation/
│   │   ├── domain/           # Entités JPA (Accord, Partenaire, ...)
│   │   ├── repository/       # Accès aux données (Spring Data)
│   │   ├── service/          # Logique métier (+ dto/ et mapper/)
│   │   ├── web/rest/         # Contrôleurs REST (/api/...)
│   │   ├── security/ config/ # Sécurité JWT, CORS, configuration
│   ├── src/main/resources/config/  # application.yml, application-dev.yml, liquibase/
│   ├── cooperation.jdl
│   └── README.md
├── frontend/                 # Application Angular
│   ├── src/app/
│   │   ├── core/             # modèles TS, services API, intercepteur JWT, guards
│   │   ├── shared/           # composants réutilisables (sidebar, header, kpi-card, status-badge, world-map, ...)
│   │   ├── features/public/  # site public (accueil, partenaires, documents)
│   │   ├── features/admin/   # espace gestionnaire (dashboard, accords, fiche, formulaire, cartographie)
│   │   └── features/auth/    # connexion
│   ├── src/assets/           # logos, photo, monde-points.svg (copiés depuis docs/design/assets)
│   ├── src/styles/           # _variables.scss (jetons du design), _base.scss
│   └── README.md
├── docs/                     # documentation du projet (voir phase 5)
├── CLAUDE.md
└── README.md                 # présentation générale + démarrage rapide
```

---

## PHASE 1 — Restructuration et backend (JHipster, sans frontend)

1. Déplace `cooperation.jdl` dans `backend/` et mets-le à jour :
   - `applicationType monolith`, `skipClient true`, `authenticationType jwt`, `buildTool maven`, `packageName sn.unchk.cooperation`, `baseName cooperation`, `prodDatabaseType postgresql`, `devDatabaseType postgresql`, `nativeLanguage fr`, `languages [fr, en]`, `serverPort 8080` ;
   - vérifie les entités, enums et relations (Partenaire 1–N Accord ; Accord → accordParent pour les avenants ; Accord 1–N DocumentAccord et Activite ; Accord 1–1 ComiteSuivi 1–N MembreComite ; ModeleDocument) ;
   - ajoute `latitude`/`longitude` (Double) et `region` (enum : SENEGAL, AFRIQUE, EUROPE, AMERIQUES, ASIE) sur Partenaire ;
   - `dto * with mapstruct`, `service * with serviceClass`, `paginate Accord, Partenaire with pagination`, `filter Accord, Partenaire`.
2. Génère le backend dans `backend/` avec JHipster 9 à partir du JDL (`jhipster jdl cooperation.jdl --skip-install` puis installation Maven).
3. Configure `application-dev.yml` pour PostgreSQL local (identifiants ci-dessus) et le **CORS** pour `http://localhost:4200`.
4. Ajoute deux rôles : `ROLE_ADMIN` et `ROLE_GESTIONNAIRE` (Liquibase) ; sécurise `/api/**` pour ces rôles.
5. Crée une **API publique en lecture seule** (`permitAll`) : `GET /api/public/partenaires`, `GET /api/public/accords` (uniquement `visiblePublic = true`), `GET /api/public/statistiques` (nb accords actifs, partenaires, pays, répartition par région), `GET /api/public/modeles`.
6. Logique métier simple dans les services : calcul du statut « échéance proche » (date de fin < 90 jours), validation (date de fin > date de signature, un avenant a obligatoirement un accord parent, référence unique), statistiques du tableau de bord (`GET /api/dashboard`).
7. Données de démonstration (contexte Liquibase `dev`) reprenant les partenaires **fictifs** des maquettes (Université Lumière Atlantique – Lyon, Institut Sahel Numérique – Bamako, Teranga Tech – Dakar, Campus Numérique Francophone – Montréal, Université des Grands Lacs – Kigali, Université de Séoul-Est – Séoul, etc.) avec leurs coordonnées GPS réelles de ville.
8. Tests JUnit 5 pour les règles métier (statut échéance proche, validations).
9. `backend/README.md` : prérequis, lancement (`./mvnw`), URL de Swagger, comptes de test.

**STOP — résumé + attendre « continue ».**

## PHASE 2 — Socle du frontend Angular + design system

1. Crée l'application dans `frontend/` (`ng new frontend --style=scss --routing --ssr=false`).
2. Copie les assets de `docs/design/assets/` dans `frontend/src/assets/`.
3. `src/styles/_variables.scss` : tous les jetons de `DESIGN.md` en variables CSS ; polices Google `Barlow Condensed` + `Nunito` ; styles de base (cartes, boutons, chips, pastilles de statut, champs).
4. `core/` : modèles TypeScript alignés sur les DTO du backend, services API (`AccordService`, `PartenaireService`, …), `AuthService` (connexion JWT via `/api/authenticate`), intercepteur qui ajoute le token, `authGuard`.
5. `shared/` : `SidebarComponent`, `AdminHeaderComponent`, `KpiCardComponent`, `StatusBadgeComponent`, `WorldMapComponent` (carte animée décrite dans `DESIGN.md` §6, réutilisée par le public et l'admin).
6. Routing : `/` (public), `/connexion`, `/admin/...` (protégé par `authGuard`), `proxy.conf.json` vers `http://localhost:8080`.
7. Écran de **connexion** dans le style du design (logo carré, couleurs UNCHK).

**STOP — résumé + attendre « continue ».**

## PHASE 3 — Site public

Reproduis **fidèlement** `maquettes/01-site-public-accueil.html` en composants Angular, branché sur l'API publique : bannière avec photo, recherche, chiffres clés, partenaires filtrables par région, cartographie animée, accords récents, documents à télécharger, formulaire « Devenir partenaire » (envoi vers un endpoint `POST /api/public/demandes-partenariat` simple), pied de page.

**STOP — résumé + attendre « continue ».**

## PHASE 4 — Espace gestionnaire

Reproduis fidèlement les maquettes 02 à 06, branchées sur l'API sécurisée :
- **Tableau de bord** (02) : KPI, répartitions, échéances < 90 jours, activités récentes.
- **Recherche multicritère** (03) : filtres JHipster (`?intitule.contains=`, `type.equals=`, `region.equals=`, `statut.equals=`, `dateSignature.greaterThan=`), pagination, tri, export CSV.
- **Fiche accord** (04) : informations, activités (filtre programmées/réalisées), téléchargement du PDF, comité de suivi, avenants.
- **Nouvel accord / modification** (05) : formulaire réactif en 6 sections avec validations, upload du scan (PDF/JPG/PNG ≤ 10 Mo), membres du comité dynamiques (`FormArray`).
- **Cartographie** (06) : `WorldMapComponent` + filtres + panneau de détail.

**STOP — résumé + attendre « continue ».**

## PHASE 5 — Documentation du projet (style rapport d'étudiant)

Rédige la documentation **en français, à la première personne du pluriel** (« nous avons choisi… »), claire et pédagogique, comme un étudiant de Master qui présente son travail. Pas de jargon marketing. Dossier `docs/` :

1. `01-presentation.md` — contexte (Service de la Coopération de l'UNCHK), problématique, objectifs.
2. `02-analyse-des-besoins.md` — acteurs (visiteur, gestionnaire, membre de comité, administrateur), besoins fonctionnels et non fonctionnels, **diagramme de cas d'utilisation** (Mermaid).
3. `03-conception.md` — **diagramme de classes** (Mermaid) issu du JDL, explication de chaque entité et relation, choix techniques justifiés (pourquoi Spring Boot, Angular, JHipster, PostgreSQL, JWT), architecture en couches (schéma Mermaid), séparation backend/frontend.
4. `04-api-rest.md` — tableau des principaux endpoints (méthode, URL, rôle requis, description).
5. `05-installation-et-lancement.md` — prérequis (JDK, Node, PostgreSQL), création de la base, lancement du backend puis du frontend, comptes de test.
6. `06-guide-utilisateur.md` — parcours pas à pas (consulter le site public, se connecter, créer un accord, rechercher, consulter la carte), avec emplacements pour captures d'écran (`![...](captures/...)`).
7. `07-tests.md` — stratégie de tests et tests réalisés.
8. `08-bilan.md` — difficultés rencontrées, limites, perspectives (déploiement, notifications d'échéance par e-mail…). Laisse des passages `[À COMPLÉTER PAR L'ÉTUDIANT]` pour mon ressenti personnel.
9. `journal-de-bord.md` — modèle de journal hebdomadaire (date, travail réalisé, difficultés, prochaines étapes) avec des lignes **vides** à remplir par moi (n'invente pas de dates ni de réunions).
10. Mets à jour le `README.md` racine (présentation, captures, démarrage rapide, structure du dépôt, lien vers `docs/`).

**STOP — résumé final + liste de ce que je dois vérifier/tester moi-même en local.**

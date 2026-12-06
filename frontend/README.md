# Frontend — Application Angular (site public + espace gestionnaire)

Interface web de la plateforme de coopération de l'UNCHK, réalisée avec **Angular** (composants *standalone*,
signaux, Router, HttpClient, Reactive Forms) et **SCSS**, sans bibliothèque d'interface :
le design reproduit fidèlement `docs/design/` (couleurs, polices, maquettes).

## Prérequis

- **Node.js** 22 ou plus (développé avec Node 24) et npm ;
- le **backend** démarré sur `http://localhost:8080` (voir `../backend/README.md`).

## Lancement

```bash
npm install
npm start          # http://localhost:4200
```

En développement, les appels `/api/...` sont redirigés vers le backend par le proxy (`proxy.conf.json`) :
pas de problème de CORS et pas d'adresse du serveur écrite dans le code.
Le proxy présente aussi les requêtes au backend avec l'origine `http://localhost:4200` (option `headers`) :
la connexion fonctionne donc quelle que soit l'adresse affichée dans le navigateur
(GitHub Codespaces `…app.github.dev`, port redirigé par VS Code, etc.).

Autres commandes :

```bash
npm run build      # version de production dans dist/frontend
npm test           # tests unitaires (Vitest) : carte, pastilles, site public, règles du formulaire, export CSV,
                   # fichiers des modèles, profils des comptes
```

## Comptes de test

| Identifiant | Mot de passe | Accès |
|---|---|---|
| `mariama.sall` | `Admin2026!` | espace gestionnaire + écran Administration |
| `fatou.diop` | `Gestion2026!` | espace gestionnaire |
| `ousmane.ndiaye` | `Gestion2026!` | espace gestionnaire |

## Adresses de l'application

| Adresse | Écran | Accès |
|---|---|---|
| `/` | Site public (accueil) | tout le monde |
| `/connexion` | Connexion | tout le monde |
| `/admin/tableau-de-bord` | Tableau de bord | gestionnaire / admin |
| `/admin/accords` | Recherche multicritère | gestionnaire / admin |
| `/admin/accords/:id` | Fiche d'un accord | gestionnaire / admin |
| `/admin/nouvel-accord`, `/admin/accords/:id/modifier` | Formulaire d'accord | gestionnaire / admin |
| `/admin/cartographie` | Cartographie des partenariats | gestionnaire / admin |
| `/admin/partenaires` | Partenaires + demandes de partenariat | gestionnaire / admin |
| `/admin/modeles-documents` | Modèles de documents | gestionnaire / admin |
| `/admin/administration` | Comptes utilisateurs | admin uniquement (`adminGuard`) |

## Organisation du code (`src/`)

```
src/
├── app/
│   ├── core/                  # le « cœur » non visuel
│   │   ├── models/            # interfaces TypeScript alignées sur les DTO du backend + libellés français
│   │   ├── services/          # appels de l'API (ApiCrud = base commune lister/trouver/créer/modifier/supprimer)
│   │   ├── utils/             # utilitaires fichiers (base64, taille lisible, ouverture d'un PDF)
│   │   └── auth/              # AuthService (JWT), intercepteur (ajoute le jeton), authGuard (protège /admin)
│   ├── shared/                # composants réutilisables
│   │   ├── sidebar/           # menu latéral de l'espace gestionnaire
│   │   ├── admin-header/      # en-tête : recherche rapide + utilisateur connecté
│   │   ├── kpi-card/          # carte d'indicateur du tableau de bord
│   │   ├── status-badge/      # pastille de statut d'un accord
│   │   └── world-map/         # carte du monde animée (site public et cartographie admin)
│   ├── features/
│   │   ├── public/            # site public : accueil = en-tête, bannière, partenaires, carte, accords, documents + formulaire, pied de page
│   │   ├── auth/              # écran de connexion
│   │   └── admin/             # espace gestionnaire : admin-layout (gabarit) + écrans ci-dessous
│   │       ├── tableau-de-bord/   # maquette 02 : indicateurs, répartitions, échéances, activités
│   │       ├── liste-accords/     # maquette 03 : recherche multicritère, pagination, tri, export CSV
│   │       ├── fiche-accord/      # maquette 04 : informations, activités, PDF, comité, avenants
│   │       ├── formulaire-accord/ # maquette 05 : formulaire réactif en 6 sections (+ règles de validation)
│   │       ├── cartographie/      # maquette 06 : carte filtrable, panneau de détail, export PNG
│   │       ├── partenaires/       # liste, ajout/modification (coordonnées GPS), demandes de partenariat
│   │       ├── modeles-documents/ # modèles téléchargeables : ajout, publication sur le site public
│   │       ├── administration/    # comptes utilisateurs : activation, profil (admin uniquement)
│   │       └── gestion-commune.scss # tableau et formulaire communs aux trois écrans ci-dessus
│   ├── app.routes.ts          # routes
│   └── app.config.ts          # HttpClient + intercepteur, Router, langue française
├── assets/                    # logos, photo, monde-points.svg (copiés de docs/design/assets)
└── styles/
    ├── _variables.scss        # jetons du design (DESIGN.md) en variables CSS : --bleu, --marine...
    └── _base.scss             # styles communs : cartes, boutons, chips, champs, barre tricolore, animations
```

## Authentification

1. L'écran de connexion envoie l'identifiant et le mot de passe à `POST /api/authenticate` ;
2. le jeton JWT reçu est conservé dans le navigateur (`localStorage` si « Se souvenir de moi », sinon `sessionStorage`) ;
3. `jwtInterceptor` ajoute `Authorization: Bearer <jeton>` à chaque appel de l'API protégée ;
4. `authGuard` vérifie, avant d'ouvrir une page `/admin`, que l'utilisateur est connecté avec le rôle
   `ROLE_GESTIONNAIRE` ou `ROLE_ADMIN` ; sinon il est redirigé vers `/connexion`.

## Espace gestionnaire : points à connaître

- **Recherche multicritère** : les filtres sont écrits dans l'adresse (`/admin/accords?q=lyon&statut=ACTIF`) ;
  la page peut donc être mise en favori, et la recherche rapide de l'en-tête ou la cartographie y mènent directement.
  Ils sont envoyés au backend sous forme de critères JHipster (`recherche.contains`, `type.equals`, `region.equals`…).
- **Export CSV** : fait dans le navigateur, séparateur `;` et encodage UTF-8 avec BOM pour Excel en français.
- **Formulaire d'accord** : `FormGroup` par section, `FormArray` pour le comité de suivi, validateurs dans
  `regles-formulaire.ts` (mêmes règles que le backend, qui les revérifie). Tout part en **une seule requête**
  (`POST /api/accords/formulaire`), la version scannée étant encodée en base64.
- **Documents** : un PDF est ouvert via `HttpClient` (et non un simple lien) pour que le jeton JWT soit envoyé.
- **Export PNG de la carte** : la carte est redessinée dans un `<canvas>` (fond, courbes, points) puis téléchargée.
- **Partenaires, modèles, administration** : écrans sans maquette dédiée ; ils réutilisent les composants des
  maquettes 03 et 04 (cartes, tableau, champs `.fld`, pastilles). Un partenaire sans coordonnées GPS est signalé
  « Coordonnées manquantes » car il n'apparaît pas sur la cartographie.
- **Chargement à la demande** : les écrans `/admin` sont déclarés avec `loadComponent` dans `app.routes.ts` ;
  un visiteur du site public ne télécharge pas leur code.

## Carte du monde (`shared/world-map`)

Elle applique les règles de `DESIGN.md` §6 : projection équirectangulaire
(`x = (longitude + 180) / 360 × 100`, `y = (80 − latitude) / 136 × 100`), courbes de Bézier animées depuis Dakar,
halo qui pulse autour des villes, couleurs par région, animations coupées si `prefers-reduced-motion`.

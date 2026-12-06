# 5. Installation et lancement

## 5.1 Prérequis

| Outil | Version | Vérification |
|---|---|---|
| JDK (Java) | 21 ou plus (nous avons développé avec Java 25) | `java -version` |
| Node.js et npm | Node 22 ou plus (nous avons utilisé Node 24) | `node -v` |
| PostgreSQL | 15 ou plus, **ou** Docker | `psql --version` / `docker -v` |
| Git | toute version récente | `git --version` |

Maven n'a pas besoin d'être installé : le projet contient le **Maven Wrapper** (`./mvnw`, ou `mvnw.cmd` sous Windows).
Les IDE conseillés sont IntelliJ IDEA (backend) et WebStorm ou VS Code (frontend).

## 5.2 Récupérer le projet

```bash
git clone <adresse-du-dépôt> cooperation-unchk
cd cooperation-unchk
```

## 5.3 Créer la base de données

**Avec Docker** (le plus simple) :

```bash
docker run -d --name coop-postgres -p 5432:5432 \
  -e POSTGRES_DB=cooperation -e POSTGRES_USER=coop_user -e POSTGRES_PASSWORD=coop_pass_2026 postgres:17
```

Pour les fois suivantes : `docker start coop-postgres`.

**Avec un PostgreSQL installé** : se connecter en superutilisateur (`psql -U postgres`) puis exécuter :

```sql
CREATE USER coop_user WITH PASSWORD 'coop_pass_2026';
CREATE DATABASE cooperation OWNER coop_user;
```

Ces identifiants sont ceux du **développement uniquement** ; ils sont écrits dans
`backend/src/main/resources/config/application-dev.yml`. En production, il faudra les remplacer
par des variables d'environnement.

Il n'est pas nécessaire de créer les tables : **Liquibase** les crée au premier démarrage du backend.

## 5.4 Lancer le backend

```bash
cd backend
./mvnw                 # Windows : mvnw.cmd
```

Le premier lancement télécharge les dépendances (plusieurs minutes). Le backend est prêt lorsque la console affiche :

```
Application 'cooperation' is running! Access URLs:
    Local:      http://localhost:8080/
```

Au premier démarrage, Liquibase crée les tables et charge les **données de démonstration** :
13 partenaires fictifs (Lyon, Bamako, Dakar, Montréal, Kigali, Séoul…), 18 accords, des comités, des activités
et des modèles de documents.

Vérification rapide : <http://localhost:8080/api/public/statistiques> doit renvoyer les chiffres clés au format JSON.

## 5.5 Lancer le frontend

Dans un **second terminal** (le backend doit continuer à tourner) :

```bash
cd frontend
npm install            # la première fois seulement
npm start
```

Ouvrir ensuite <http://localhost:4200>. Les appels `/api/...` sont transmis au backend par le proxy d'Angular.

## 5.6 Comptes de test

| Identifiant | Mot de passe | Personne (fictive) | Rôles | Accès |
|---|---|---|---|---|
| `mariama.sall` | `Admin2026!` | Mariama Sall, cheffe du Service de la Coopération | `ROLE_ADMIN`, `ROLE_GESTIONNAIRE` | espace gestionnaire + administration + Swagger |
| `fatou.diop` | `Gestion2026!` | Fatou Diop, chargée de coopération | `ROLE_GESTIONNAIRE` | espace gestionnaire |
| `ousmane.ndiaye` | `Gestion2026!` | Ousmane Ndiaye, chargé de coopération | `ROLE_GESTIONNAIRE` | espace gestionnaire |

Ces comptes sont créés par les données de démonstration (contexte `dev`) :
`backend/src/main/resources/config/liquibase/demo/utilisateur.csv`. Ils remplacent les comptes génériques
`admin` / `gestionnaire` de JHipster. Ce sont des **mots de passe de démonstration**, à changer avant toute mise en production.

La page de connexion est <http://localhost:4200/connexion>.

## 5.7 Autres commandes utiles

| Dossier | Commande | Rôle |
|---|---|---|
| `backend/` | `./mvnw -DskipTests compile` | Vérifier que le code compile |
| `backend/` | `./mvnw test` | Tests unitaires |
| `backend/` | `./mvnw verify` | Tests unitaires + tests d'intégration (nécessite Docker : Testcontainers) |
| `frontend/` | `npm test` | Tests unitaires du frontend (Vitest) |
| `frontend/` | `npm run build` | Version de production dans `frontend/dist/frontend` |

## 5.8 Problèmes fréquents

| Symptôme | Cause probable | Solution |
|---|---|---|
| `Connection refused` sur le port 5432 au lancement du backend | PostgreSQL n'est pas démarré | `docker start coop-postgres` ou démarrer le service PostgreSQL |
| `password authentication failed for user "coop_user"` | Utilisateur ou mot de passe différent | Recréer l'utilisateur avec les identifiants du § 5.3 |
| `Port 8080 was already in use` | Un autre programme utilise le port | Arrêter l'autre programme (ou une ancienne instance du backend) |
| Le site public s'affiche sans données | Le backend n'est pas lancé | Lancer le backend avant le frontend |
| « La connexion a été refusée par le serveur (erreur 403) » | L'adresse du navigateur n'est pas autorisée par le CORS du backend | Passer par le frontend (`npm start`, port 4200) : son proxy présente l'origine autorisée `http://localhost:4200`. Après une modification de `proxy.conf.json`, relancer `npm start` |
| Retour à l'écran de connexion après un moment | Le jeton JWT a expiré | Se reconnecter (cocher « Se souvenir de moi » pour une durée plus longue) |
| Données de démonstration absentes | Base créée sans le profil `dev` | Supprimer et recréer la base, puis relancer `./mvnw` |

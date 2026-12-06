# CLAUDE.md — Plateforme de gestion des accords de coopération (UNCHK)

## Contexte

Projet Opérationnel de Master 1 Génie Logiciel à l'**Université numérique Cheikh Hamidou Kane (UNCHK, Sénégal)**.
L'application permet au **Service de la Coopération** de gérer les accords de coopération de l'université
(accords-cadres, conventions spécifiques, mémorandums, avenants), leurs partenaires, documents, comités de suivi
et activités, et d'en publier une partie sur un **site public**.

L'étudiant débute en Java : le code doit rester **simple, lisible et expliqué**. Pas d'architecture sur-dimensionnée ;
chaque fichier doit pouvoir être expliqué à un enseignant.

Documents de référence :
- `docs/prompts/prompt-02-application.md` — plan de construction en 5 phases ;
- `docs/design/DESIGN.md` + `docs/design/maquettes/*.html` — design **validé**, à reproduire fidèlement ;
- `backend/cooperation.jdl` — modèle de données (source de vérité des entités).

## Stack

| Partie | Technologies |
|---|---|
| Backend (`backend/`) | Java 25 (compatible 21+), Spring Boot, JHipster 9 (`skipClient`), Maven Wrapper, Spring Data JPA, Liquibase, Spring Security + JWT, MapStruct, JUnit 5 |
| Base de données | PostgreSQL (dev et prod) — dev : `jdbc:postgresql://localhost:5432/cooperation`, `coop_user` / `coop_pass_2026` |
| Frontend (`frontend/`) | Angular (standalone), Router, HttpClient, Reactive Forms, SCSS (variables CSS issues de `DESIGN.md`, **aucune bibliothèque UI**) |

Package Java : `sn.unchk.cooperation`.

## Modèle métier (résumé)

- `Partenaire` 1–N `Accord`
- `Accord` → `accordParent` (un **avenant** référence obligatoirement son accord parent)
- `Accord` 1–N `DocumentAccord`, `Accord` 1–N `Activite`
- `Accord` 1–1 `ComiteSuivi` 1–N `MembreComite`
- `ModeleDocument` (modèles téléchargeables sur le site public)

Règles métier principales (dans `service/`) :
- statut « échéance proche » si la date de fin est à moins de 90 jours ;
- date de fin > date de signature ; référence d'accord unique ; un avenant a un accord parent.

## Conventions

- **Langue** : noms métier en français (`Accord`, `Partenaire`, `Activite`…), **commentaires en français**, interface en français.
- **Commits conventionnels en français** : `feat:`, `fix:`, `docs:`, `chore:`, `test:`, `refactor:` — petits et fréquents.
- Ne jamais committer de secret réel. Les identifiants de dev ne vont que dans la configuration de dev.
- Le code généré par JHipster est conservé tel quel autant que possible ; le code métier ajouté est commenté en français.
- Frontend : respecter strictement couleurs, polices, textes et mises en page des maquettes.
- Travail **phase par phase** : à la fin de chaque phase → commit, push, résumé, puis attendre « continue ».

## Commandes utiles

```bash
# Base PostgreSQL de dev (si Docker est disponible)
docker run -d --name coop-postgres -p 5432:5432 \
  -e POSTGRES_DB=cooperation -e POSTGRES_USER=coop_user -e POSTGRES_PASSWORD=coop_pass_2026 postgres:17

# Backend
cd backend
./mvnw                         # lance l'API sur http://localhost:8080 (profil dev)
./mvnw -DskipTests compile     # vérifie la compilation
./mvnw test                    # tests unitaires et d'intégration

# Frontend
cd frontend
npm install
npm start                      # http://localhost:4200 (proxy /api → :8080)
npm run build
```

Swagger (profil dev, connecté en admin) : `http://localhost:8080/admin/docs`.

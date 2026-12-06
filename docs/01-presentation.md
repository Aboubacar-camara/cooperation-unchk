# 1. Présentation du projet

## 1.1 Contexte

L'**Université numérique Cheikh Hamidou Kane (UNCHK)** est l'université publique numérique du Sénégal.
Comme toute université, elle signe des **accords de coopération** avec d'autres établissements, des entreprises,
des organisations et des collectivités, au Sénégal et à l'étranger : accords-cadres, conventions spécifiques,
mémorandums d'entente et avenants.

Ces accords sont gérés par le **Service de la Coopération**. Pour chaque accord, le service doit connaître le partenaire,
les dates (signature, entrée en vigueur, fin), le mode de reconduction, la version signée du document,
le comité chargé de suivre l'accord et les activités menées (mobilités, formations, projets de recherche, stages…).

Ce projet est notre **Projet Opérationnel de Master 1 Génie Logiciel**. Il consiste à concevoir et réaliser
une application web qui réponde à ce besoin.

## 1.2 Problématique

Sans outil dédié, le suivi des accords repose sur des documents dispersés (fichiers bureautiques, dossiers partagés,
courriels, archives papier). Cette situation pose plusieurs problèmes :

- **retrouver un accord** (par partenaire, pays, type ou date) prend du temps ;
- les **échéances** ne sont pas surveillées : un accord peut expirer sans que personne ne pense à le renouveler ;
- la **version signée** d'un accord n'est pas toujours rattachée à sa fiche ;
- il est difficile d'avoir une **vue d'ensemble** : combien d'accords actifs ? avec quels pays ? dans quels domaines ?
- les **partenaires potentiels et le grand public** n'ont pas de vitrine pour découvrir les partenariats de l'université
  ni de moyen simple de proposer une collaboration.

La question à laquelle nous avons voulu répondre est donc :
**comment centraliser et fiabiliser la gestion des accords de coopération de l'UNCHK, tout en valorisant
ces partenariats auprès du public ?**

## 1.3 Objectifs

Nous nous sommes fixé les objectifs suivants.

**Pour le Service de la Coopération (espace gestionnaire, accès protégé)** :

1. enregistrer et modifier les accords, leurs partenaires, leurs documents, leur comité de suivi et leurs activités ;
2. rechercher les accords avec plusieurs critères combinés et exporter les résultats ;
3. disposer d'un **tableau de bord** : indicateurs clés, répartitions, accords dont l'échéance approche (moins de 90 jours) ;
4. visualiser les partenariats sur une **cartographie** du monde ;
5. appliquer automatiquement les **règles métier** (statut calculé, cohérence des dates, avenant rattaché à un accord parent,
   référence unique).

**Pour le public (site public, accès libre)** :

1. présenter les chiffres clés et les partenaires de l'université ;
2. afficher les accords que le service choisit de rendre publics ;
3. proposer au téléchargement des **modèles de documents** (modèle d'accord, modèle d'avenant…) ;
4. permettre à un organisme de déposer une **demande de partenariat**.

**Objectifs pédagogiques** : mettre en pratique les technologies du cours (Spring Boot, JHipster, Angular, PostgreSQL),
une démarche d'analyse et de conception (cas d'utilisation, diagramme de classes), le travail avec Git
et l'écriture de tests.

## 1.4 Périmètre réalisé

| Partie | Contenu |
|---|---|
| Backend | API REST Spring Boot générée avec JHipster 9 puis complétée : règles métier, API publique, tableau de bord, formulaire complet d'un accord |
| Frontend | Application Angular : site public, écran de connexion et cinq écrans de l'espace gestionnaire |
| Design | Charte graphique et maquettes validées (`docs/design/`), reproduites dans l'application |
| Documentation | Le présent dossier `docs/` |

## 1.5 Organisation du document

| Fichier | Contenu |
|---|---|
| [02-analyse-des-besoins.md](02-analyse-des-besoins.md) | Acteurs, besoins fonctionnels et non fonctionnels, cas d'utilisation |
| [03-conception.md](03-conception.md) | Modèle de données, architecture, choix techniques |
| [04-api-rest.md](04-api-rest.md) | Principaux points d'accès de l'API |
| [05-installation-et-lancement.md](05-installation-et-lancement.md) | Installer et lancer l'application |
| [06-guide-utilisateur.md](06-guide-utilisateur.md) | Parcours pas à pas |
| [07-tests.md](07-tests.md) | Stratégie et résultats des tests |
| [08-bilan.md](08-bilan.md) | Difficultés, limites, perspectives |
| [journal-de-bord.md](journal-de-bord.md) | Journal hebdomadaire du projet |

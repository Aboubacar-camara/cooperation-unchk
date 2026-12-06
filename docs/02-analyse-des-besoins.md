# 2. Analyse des besoins

## 2.1 Acteurs

| Acteur | Description | Accès |
|---|---|---|
| **Visiteur** | Toute personne qui consulte le site public : étudiant, enseignant, partenaire potentiel, grand public | Site public, sans compte |
| **Gestionnaire** | Agent du Service de la Coopération qui saisit et suit les accords | Espace gestionnaire (rôle `ROLE_GESTIONNAIRE`) |
| **Membre de comité** | Personne (de l'UNCHK ou du partenaire) qui siège au comité de suivi d'un accord | Pas de compte : il est **enregistré** dans l'application par le gestionnaire |
| **Administrateur** | Responsable technique ou chef de service : il gère les comptes utilisateurs | Espace gestionnaire + administration (rôle `ROLE_ADMIN`) |

Remarque : dans la version actuelle, le membre de comité est une **donnée** gérée par le gestionnaire
(nom, fonction, rôle, établissement, e-mail) et non un utilisateur qui se connecte.
Lui donner un accès en lecture à « ses » accords fait partie des perspectives (voir [08-bilan.md](08-bilan.md)).

L'administrateur possède aussi le rôle gestionnaire : il peut donc faire tout ce que fait un gestionnaire.

## 2.2 Besoins fonctionnels

### Site public (visiteur)

| N° | Besoin |
|---|---|
| BF-01 | Consulter les chiffres clés : accords actifs, partenaires, pays |
| BF-02 | Consulter la liste des partenaires et la filtrer par région (Sénégal, Afrique, Europe, Amériques, Asie) |
| BF-03 | Visualiser les partenariats sur une carte du monde animée |
| BF-04 | Consulter les accords récents rendus publics et les rechercher par mot-clé ou par type |
| BF-05 | Télécharger les modèles de documents publiés |
| BF-06 | Envoyer une demande de partenariat (formulaire « Devenir partenaire ») |

### Espace gestionnaire (gestionnaire, administrateur)

| N° | Besoin |
|---|---|
| BF-07 | Se connecter avec un identifiant et un mot de passe, se déconnecter |
| BF-08 | Consulter le tableau de bord : indicateurs, accords par type, répartition géographique, échéances à moins de 90 jours, activités récentes |
| BF-09 | Rechercher des accords avec des critères combinés (mot-clé, type, zone, domaine, date de signature, statut), avec pagination et tri |
| BF-10 | Exporter le résultat d'une recherche au format CSV |
| BF-11 | Créer un accord : identification, partenaire (existant ou nouveau), dates, version scannée, comité de suivi, publication |
| BF-12 | Modifier un accord existant |
| BF-13 | Consulter la fiche complète d'un accord : informations, activités, version scannée, comité de suivi, avenants |
| BF-14 | Ajouter une activité à un accord, la filtrer (toutes, programmées, réalisées) et renseigner son déroulement (réalisation, date, compte rendu) |
| BF-15 | Ouvrir / télécharger la version scannée d'un accord |
| BF-16 | Visualiser la cartographie des partenariats avec filtres et détail par ville, l'exporter en image PNG |
| BF-17 | Gérer les partenaires : ajouter, modifier (dont les coordonnées GPS pour la carte), supprimer un partenaire sans accord |
| BF-18 | Consulter les demandes de partenariat reçues du site public et les marquer comme traitées |
| BF-19 | Gérer les modèles de documents : ajouter, remplacer le fichier, publier ou retirer du site public, supprimer |
| BF-20 | Gérer les comptes utilisateurs : activer / désactiver, choisir le profil (administrateur uniquement) |

### Règles de gestion

| N° | Règle |
|---|---|
| RG-01 | Le statut d'un accord est **calculé** : date de fin dépassée → *Expiré* ; date de fin à moins de 90 jours → *Échéance proche* ; sinon *Actif*. Un accord *En négociation* garde son statut. |
| RG-02 | La date de fin doit être **postérieure** à la date de signature. |
| RG-03 | Un **avenant** doit obligatoirement référencer un accord parent, et un accord ne peut pas être son propre parent. |
| RG-04 | La **référence** d'un accord est unique ; elle est générée automatiquement (`AC-<année>-<numéro>`). |
| RG-05 | Un accord définitif doit avoir une date de fin (un brouillon peut s'en passer). |
| RG-06 | La version scannée est un fichier **PDF, JPG ou PNG** de **10 Mo** au maximum. |
| RG-07 | Un comité de suivi saisi doit compter au moins un **président**. |
| RG-08 | Seuls les accords marqués « visibles sur le site public » apparaissent sur le site public ; de même, seuls les modèles « publiés » y sont proposés. |
| RG-09 | Un partenaire qui a au moins un accord ne peut pas être supprimé. |
| RG-10 | Un administrateur ne peut ni désactiver son propre compte ni se retirer le profil administrateur. |
| RG-11 | Une activité « réalisée » doit avoir une date de réalisation. |

## 2.3 Besoins non fonctionnels

| N° | Besoin | Réponse apportée |
|---|---|---|
| BNF-01 | **Sécurité** : l'espace gestionnaire n'est accessible qu'aux personnes autorisées | Authentification par jeton **JWT**, rôles `ROLE_GESTIONNAIRE` / `ROLE_ADMIN`, API métier refusée sans jeton (401) ou avec un rôle insuffisant (403) |
| BNF-02 | **Ergonomie** : interface en français, claire, fidèle à l'identité visuelle de l'UNCHK | Charte graphique validée (`docs/design/DESIGN.md`), couleurs du logo, polices Barlow Condensed et Nunito |
| BNF-03 | **Accessibilité** | Contraste du texte ≥ 4,5:1, attributs `aria-*` sur les filtres et le menu, animations coupées si l'utilisateur a choisi `prefers-reduced-motion` |
| BNF-04 | **Fiabilité des données** | Règles vérifiées dans le frontend **et** revérifiées dans le backend ; enregistrement d'un accord complet en une seule transaction |
| BNF-05 | **Maintenabilité** | Séparation backend / frontend, architecture en couches, code commenté en français, historique Git avec des commits conventionnels |
| BNF-06 | **Performance** | Recherche paginée côté serveur ; le statut des accords est recalculé au démarrage et chaque nuit, pas à chaque lecture |
| BNF-07 | **Portabilité** | Application web utilisable depuis un navigateur récent ; base PostgreSQL ; lancement par le Maven Wrapper et npm |

## 2.4 Diagramme de cas d'utilisation

Mermaid ne propose pas de diagramme de cas d'utilisation UML ; nous l'avons représenté avec un diagramme de flux
(acteurs à gauche, cas d'utilisation en forme d'ovale dans le cadre du système).

```mermaid
flowchart LR
    V(["👤 Visiteur"])
    G(["👤 Gestionnaire"])
    A(["👤 Administrateur"])

    subgraph SP["Site public"]
        UC1(["Consulter les chiffres clés"])
        UC2(["Consulter les partenaires par région"])
        UC3(["Visualiser la carte des partenariats"])
        UC4(["Rechercher un accord public"])
        UC5(["Télécharger un modèle de document"])
        UC6(["Envoyer une demande de partenariat"])
    end

    subgraph EG["Espace gestionnaire"]
        UC7(["Se connecter"])
        UC8(["Consulter le tableau de bord"])
        UC9(["Rechercher des accords"])
        UC10(["Exporter en CSV"])
        UC11(["Créer / modifier un accord"])
        UC12(["Gérer le comité de suivi"])
        UC13(["Joindre la version scannée"])
        UC14(["Consulter la fiche d'un accord"])
        UC15(["Consulter la cartographie"])
        UC17(["Gérer les partenaires"])
        UC18(["Traiter les demandes de partenariat"])
        UC19(["Gérer les modèles de documents"])
        UC16(["Gérer les utilisateurs"])
    end

    V --- UC1 & UC2 & UC3 & UC4 & UC5 & UC6
    G --- UC7 & UC8 & UC9 & UC11 & UC14 & UC15 & UC17 & UC18 & UC19
    A --- UC16
    A -. "hérite de" .-> G

    UC9 -. "« extend »" .-> UC10
    UC6 -. "alimente" .-> UC18
    UC11 -. "« include »" .-> UC12
    UC11 -. "« include »" .-> UC13
    UC8 -. "« include »" .-> UC7
    UC9 -. "« include »" .-> UC7
    UC11 -. "« include »" .-> UC7
```

Lecture du diagramme :

- les cas d'utilisation de l'espace gestionnaire **incluent** la connexion (« include ») ;
- l'export CSV **étend** la recherche (« extend ») : il est facultatif et se fait à partir d'un résultat de recherche ;
- la gestion du comité de suivi et l'ajout de la version scannée font partie du formulaire d'accord ;
- l'administrateur **hérite** de tous les cas d'utilisation du gestionnaire.

## 2.5 Description textuelle d'un cas d'utilisation : « Créer un accord »

| Rubrique | Contenu |
|---|---|
| Acteur principal | Gestionnaire |
| Précondition | Le gestionnaire est connecté |
| Postcondition | L'accord est enregistré avec sa référence, son partenaire, sa version scannée et son comité ; son statut est calculé |
| Scénario nominal | 1. Le gestionnaire clique sur « Nouvel accord ». 2. Le système affiche le formulaire et propose la prochaine référence. 3. Le gestionnaire remplit les 6 sections (identification, partenaire, dates, version scannée, comité, publication). 4. Il clique sur « Enregistrer ». 5. Le système vérifie les règles RG-02 à RG-07, enregistre le tout en une transaction et affiche la fiche de l'accord. |
| Scénario alternatif | 3a. Le partenaire n'existe pas : le gestionnaire le crée directement dans la section « Partenaire ». 4a. Le gestionnaire enregistre un **brouillon** : l'accord reste « En négociation » et la date de fin n'est pas obligatoire. |
| Exceptions | 5a. Une règle n'est pas respectée : le formulaire affiche le message d'erreur sous le champ concerné et rien n'est enregistré. |

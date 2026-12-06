# Vidéo de démonstration — texte de présentation

Fichier : `demonstration-application.mp4` (4 min 22, 1440 × 900, sans son).

La vidéo est muette : les étapes sont indiquées par un sous-titre en bas de l'écran. Le texte ci-dessous est à dire
pendant la projection (ou à enregistrer par-dessus la vidéo). Les minutages correspondent au début de chaque étape.

| Temps | À l'écran | Texte à dire |
|---|---|---|
| 0:00 | Page de titre | Bonjour. Je vais vous présenter la plateforme de gestion des accords de coopération que j'ai réalisée pour le Service de la Coopération de l'UNCHK, dans le cadre du projet opérationnel de Master 1. |
| 0:09 | Site public | L'application a deux parties. La première est un site public, accessible sans compte. On y trouve les chiffres clés : accords actifs, partenaires et pays, et une recherche rapide. |
| 0:18 | Partenaires | Les partenaires de l'université sont présentés sous forme de cartes et peuvent être filtrés par région : Sénégal, Afrique, Europe, Amériques, Asie. |
| 0:32 | Cartographie | La carte montre les villes partenaires reliées à Dakar, avec une couleur par région. |
| 0:39 | Accords récents | Ici apparaissent seulement les accords que le service a choisi de rendre publics. |
| 0:45 | Documents | Le visiteur peut télécharger les modèles d'accord et d'avenant, et un organisme peut envoyer une demande de partenariat. |
| 0:52 | Connexion | La deuxième partie est l'espace gestionnaire. Je me connecte avec un compte de chargée de coopération. L'authentification utilise un jeton JWT, et l'API refuse toute requête sans ce jeton. |
| 1:02 | Tableau de bord | Le tableau de bord donne une vue d'ensemble : nombre d'accords par statut, répartition par type, par domaine et par région, et surtout la liste des accords qui arrivent à échéance dans moins de 90 jours. |
| 1:17 | Nouvel accord | J'enregistre maintenant une convention signée. La référence, ici AC-2026-019, est générée automatiquement. Je saisis l'intitulé, le type, le domaine et l'objet. |
| 1:36 | Partenaire | Je choisis un partenaire déjà enregistré. Si le partenaire n'existait pas, je pourrais le créer directement dans ce formulaire. |
| 1:39 | Dates | Les dates sont contrôlées des deux côtés, dans Angular et dans le backend : la date de fin doit être postérieure à la date de signature. |
| 1:50 | Fiche créée | L'accord est enregistré. Son statut, « Actif », n'est pas saisi : il est calculé à partir de la date de fin. |
| 1:54 | Version scannée | J'ajoute la version scannée de la convention. Seuls les fichiers PDF, JPG ou PNG de 10 Mo maximum sont acceptés. |
| 1:59 | Recherche | Je retrouve la convention avec la recherche multicritère : un mot-clé, le type, le domaine et le statut. Les résultats peuvent aussi être exportés en CSV. |
| 2:18 | Comité de suivi | J'associe le comité de suivi. On peut ajouter autant de membres que nécessaire, mais il faut au moins un président, sinon l'enregistrement est refusé. |
| 2:50 | Activité | J'ajoute une activité programmée, un séminaire de lancement… |
| 3:03 | Déroulement | … puis, une fois réalisée, je renseigne son déroulement : la date réelle et le compte rendu. Une activité marquée réalisée doit obligatoirement avoir une date de réalisation. |
| 3:15 | Fiche complète | La fiche regroupe maintenant tout : les informations de l'accord, la version scannée, le comité et les activités. |
| 3:30 | Cartographie | Le gestionnaire dispose aussi de la cartographie, avec le détail des accords par ville et un export en image. |
| 3:45 | Partenaires | L'écran Partenaires permet de gérer les partenaires et de traiter les demandes envoyées depuis le site public. |
| 3:53 | Modèles | Ici on gère les modèles de documents proposés au téléchargement. |
| 3:58 | Administration | Enfin, l'administratrice peut activer ou désactiver les comptes et choisir leur profil. Ce menu n'apparaît pas pour un simple gestionnaire. |
| 4:15 | Page de fin | Côté technique, le backend est en Spring Boot généré avec JHipster, le frontend en Angular, la base en PostgreSQL. Les règles métier sont couvertes par des tests automatisés. Merci de votre attention. |

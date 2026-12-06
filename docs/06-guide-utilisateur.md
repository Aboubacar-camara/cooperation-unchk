# 6. Guide utilisateur

Ce guide décrit les principaux parcours dans l'application. Il suppose que le backend et le frontend sont lancés
(voir [05-installation-et-lancement.md](05-installation-et-lancement.md)) et que l'application est ouverte
sur <http://localhost:4200>.

> Les captures d'écran sont à placer dans le dossier `docs/captures/` avec les noms indiqués.

---

## 6.1 Consulter le site public (visiteur)

Le site public est accessible sans compte à l'adresse <http://localhost:4200/>.

![Accueil du site public](captures/01-site-public-accueil.png)

1. **Bannière** : elle présente le Service de la Coopération et affiche trois chiffres clés
   (accords actifs, partenaires, pays). Le champ « Rechercher » permet de chercher un partenaire, un pays ou un domaine :
   la recherche filtre les accords récents plus bas dans la page.
2. **Nos partenaires** : cliquer sur une région (Tous, Sénégal, Afrique, Europe, Amériques, Asie) pour filtrer les partenaires.

   ![Partenaires filtrés par région](captures/02-site-public-partenaires.png)

3. **Cartographie** : la carte du monde montre les villes partenaires, reliées à Dakar par des courbes animées.
   Les couleurs correspondent aux régions.

   ![Cartographie publique](captures/03-site-public-carte.png)

4. **Accords récents** : la liste des accords rendus publics par le service, avec recherche et filtre par type.
   La recherche ignore les accents (« senegal » trouve « Sénégal »).
5. **Documents à télécharger** : cliquer sur un modèle (modèle d'accord, modèle d'avenant…) pour le télécharger.
6. **Devenir partenaire** : remplir l'établissement, l'e-mail professionnel et le projet de coopération,
   puis cliquer sur « Envoyer ma demande ». Un message confirme l'envoi de la demande.

   ![Formulaire Devenir partenaire](captures/04-site-public-devenir-partenaire.png)

---

## 6.2 Se connecter (gestionnaire)

1. Cliquer sur « Espace gestionnaire → » dans la barre du haut du site public, ou ouvrir <http://localhost:4200/connexion>.
2. Saisir l'identifiant et le mot de passe (compte de démonstration : `fatou.diop` / `Gestion2026!`).
3. Cocher « Se souvenir de moi » pour rester connecté après la fermeture du navigateur.
4. Cliquer sur « Se connecter » : le tableau de bord s'affiche.

![Écran de connexion](captures/05-connexion.png)

En cas d'erreur d'identifiant ou de mot de passe, un message s'affiche sous le formulaire.
Pour quitter l'espace gestionnaire, cliquer sur **« Se déconnecter »** en bas du menu latéral.

---

## 6.3 Consulter le tableau de bord

Le tableau de bord (`/admin/tableau-de-bord`) donne une vue d'ensemble de la coopération :

![Tableau de bord](captures/06-tableau-de-bord.png)

- **4 indicateurs** : accords actifs, partenaires, pays couverts, échéances à moins de 90 jours ;
- **accords par type** (accord-cadre, convention spécifique, mémorandum, avenant) ;
- **répartition géographique** des partenaires par région ;
- **échéances à moins de 90 jours** : les accords à renouveler en priorité (un clic ouvre la fiche de l'accord) ;
- **activités récentes** menées dans le cadre des accords.

La **recherche rapide** de l'en-tête (« Rechercher un accord, un partenaire, un pays… ») est disponible sur tous les écrans :
elle ouvre la recherche des accords avec le mot-clé saisi.

---

## 6.4 Créer un accord

1. Dans le menu latéral, cliquer sur **« Nouvel accord »**.
2. Remplir les **6 sections** du formulaire :

   | Section | Contenu |
   |---|---|
   | 1. Identification | La référence est proposée automatiquement ; intitulé, type, domaine, objet. Pour un **avenant**, choisir l'accord parent. |
   | 2. Partenaire | Choisir un partenaire existant **ou** créer un nouveau partenaire (nom, type, pays, ville). |
   | 3. Dates | Date de signature, date d'entrée en vigueur, date de fin, mode de reconduction. |
   | 4. Version scannée | Joindre l'accord signé : PDF, JPG ou PNG de 10 Mo au maximum. |
   | 5. Comité de suivi | Nom du comité, puis « + Ajouter un membre » pour chaque membre (nom, fonction, rôle, établissement, e-mail). Il faut au moins un **président**. |
   | 6. Publication | Cocher la case pour afficher l'accord sur le site public. |

   ![Formulaire de création d'un accord](captures/07-nouvel-accord.png)

3. Cliquer sur **« Enregistrer l'accord »**. Si une règle n'est pas respectée (par exemple une date de fin antérieure
   à la date de signature), un message s'affiche sous le champ concerné et rien n'est enregistré.
4. Une fois l'accord enregistré, sa fiche s'affiche.

Pour un accord encore en discussion, utiliser **« Enregistrer le brouillon »** : l'accord est enregistré avec le statut
« En négociation » et la date de fin n'est pas obligatoire.

Pour **modifier** un accord, ouvrir sa fiche puis cliquer sur « Modifier l'accord » : le même formulaire s'ouvre, déjà rempli.

---

## 6.5 Rechercher des accords

1. Dans le menu latéral, cliquer sur **« Accords »**.
2. Combiner les filtres :
   - **mot-clé** (intitulé, partenaire, référence, pays, ville) ;
   - **type** d'accord, **zone** géographique, **domaine** ;
   - **signé après** une date ;
   - **statut** (Actif, Échéance proche, En négociation, Expiré) en cliquant sur les pastilles.
3. Les résultats s'affichent dans le tableau, **20 par page**. Cliquer sur un titre de colonne pour trier,
   utiliser les numéros de page en bas du tableau pour naviguer.
4. Cliquer sur **« Exporter (CSV) »** pour télécharger le résultat de la recherche ; le fichier s'ouvre directement dans Excel.
5. Cliquer sur **« Réinitialiser »** pour effacer tous les filtres.

![Recherche multicritère](captures/08-recherche-accords.png)

Astuce : les filtres sont écrits dans l'adresse de la page ; on peut donc mettre une recherche en favori.

---

## 6.6 Consulter la fiche d'un accord

Cliquer sur un accord dans la recherche ou le tableau de bord pour ouvrir sa fiche.

![Fiche d'un accord](captures/09-fiche-accord.png)

On y trouve :

- l'**en-tête** : référence, intitulé, statut et visibilité sur le site public ;
- les **informations générales** : partenaire, type, domaine, dates, reconduction, accord parent éventuel ;
- les **activités**, filtrables (Toutes, Programmées, Réalisées), avec le bouton « + Activité » pour en ajouter une ;
  sur une activité programmée, **« Renseigner le déroulement »** ouvre un formulaire : statut (Réalisée, Annulée…),
  date de réalisation (obligatoire si elle est réalisée), lieu et **compte rendu** (participants, résultats, suites).
  Le compte rendu s'affiche ensuite sous l'activité, ainsi que la date prévue d'origine si elle a été décalée ;
- la **version scannée** : « Consulter » ouvre le PDF, « Remplacer » envoie une nouvelle version ;
- le **comité de suivi** et ses membres ;
- les **avenants** de l'accord et le bouton « Ajouter un avenant », qui ouvre le formulaire avec l'accord parent déjà choisi.

---

## 6.7 Consulter la cartographie

Dans le menu latéral, cliquer sur **« Cartographie »**.

![Cartographie des partenariats](captures/10-cartographie.png)

1. Filtrer la carte par région (pastilles) et par type d'accord, statut ou domaine (listes déroulantes).
2. Cliquer sur une ville de la carte : le **panneau de détail** affiche le nombre d'accords actifs et en échéance proche,
   puis la liste des accords de cette ville ; un lien ouvre la recherche des accords déjà filtrée sur cette ville.
3. Les **totaux par région** sont affichés sous la carte.
4. Cliquer sur **« Exporter la carte (PNG) »** pour télécharger une image de la carte (pour un rapport ou une présentation).
5. « Voir la version publique » ouvre la carte du site public.

---

## 6.8 Gérer les partenaires et les demandes de partenariat

Dans le menu latéral, cliquer sur **« Partenaires »**.

![Écran Partenaires](captures/11-partenaires.png)

1. Le tableau liste tous les partenaires avec leur type, leur ville, leur région et leur nombre d'accords
   (un clic sur « N accord(s) » ouvre la recherche des accords de ce partenaire). Le champ « Rechercher » et
   la liste « Région » filtrent le tableau.
2. La colonne **Cartographie** indique si le partenaire est placé sur la carte. « Coordonnées manquantes » signifie
   qu'il faut saisir la latitude et la longitude de sa ville (c'est le cas d'un partenaire créé depuis le formulaire d'accord).
3. **« + Nouveau partenaire »** ouvre le formulaire : nom, sigle, type, pays (la région se remplit toute seule pour
   les pays connus), ville, coordonnées GPS, site web, e-mail. Cliquer sur « Enregistrer ».
4. **« Modifier »** ouvre le même formulaire déjà rempli.
5. **« Supprimer »** n'apparaît que pour un partenaire **sans accord** ; une confirmation est demandée.

Le bloc **« Demandes de partenariat »**, en bas de la page, affiche les demandes envoyées depuis le site public
(établissement, date, e-mail, projet). Après avoir répondu au demandeur par e-mail (cliquer sur son adresse),
cliquer sur **« Marquer comme traitée »**. La case « Afficher aussi les demandes traitées » permet de retrouver l'historique.

---

## 6.9 Gérer les modèles de documents

Dans le menu latéral, cliquer sur **« Modèles de documents »**.

![Écran Modèles de documents](captures/12-modeles-documents.png)

1. Le tableau liste les modèles (modèle d'accord, d'avenant, liste des conventions…) ; cliquer sur « PDF · 12 Ko »
   pour télécharger le fichier.
2. **« + Nouveau modèle »** : saisir le titre, choisir la catégorie et le fichier (PDF, DOC ou DOCX, 10 Mo au maximum),
   cocher « Proposer ce modèle au téléchargement sur le site public » si besoin, puis « Enregistrer ».
3. **« Publier » / « Retirer du site »** affiche ou masque le modèle dans la section « Documents à télécharger »
   du site public, en un clic.
4. **« Modifier »** permet de changer le titre, la catégorie ou de remplacer le fichier ; **« Supprimer »** retire
   définitivement le modèle.

---

## 6.10 Administrer les comptes (administrateur)

L'entrée **« Administration »** du menu n'est visible que pour un administrateur (compte de démonstration `mariama.sall` / `Admin2026!`).

![Écran Administration](captures/13-administration.png)

1. Le tableau liste les comptes de la plateforme avec leur profil et leur état.
2. La liste **Profil** permet de choisir « Gestionnaire », « Administrateur » ou « Pas d'accès à l'espace gestionnaire ».
3. **« Désactiver »** empêche un compte de se connecter ; **« Activer »** le rétablit.
4. Par sécurité, l'administrateur ne peut pas modifier son propre compte (il risquerait de perdre son accès).

La création d'un nouveau compte se fait pour l'instant par l'API d'administration (Swagger, <http://localhost:8080/admin/docs>).

---

## 6.11 Parcours de démonstration (soutenance)

Ce parcours enchaîne les fonctions principales en moins de 10 minutes. Il a été joué de bout en bout dans un navigateur
avant la livraison. Préparer un **PDF** quelconque (la « convention scannée ») sur le bureau.

| Étape | Action | Où / quoi saisir | Résultat attendu |
|---|---|---|---|
| 1. Ouvrir l'application | Ouvrir <http://localhost:4200>, cliquer sur « Espace gestionnaire → », se connecter | `fatou.diop` / `Gestion2026!` | Tableau de bord |
| 2. Enregistrer une convention signée | Menu « Nouvel accord » | Intitulé : *Convention de mobilité enseignante en sciences des données* · Type : Convention spécifique · Domaine : Mobilité · Objet : *Mobilité de 4 enseignants par an* · Partenaire existant : *Institut Sahel Numérique (Mali)* · Signature : 15/10/2026 · Entrée en vigueur : 01/11/2026 · Fin : 14/10/2029 · Reconduction : Expresse → « Enregistrer l'accord » | Fiche de l'accord `AC-2026-019`, statut **Actif** |
| 3. Ajouter le fichier scanné | Sur la fiche, bloc « Version scannée » | « Déposer la convention signée » → choisir le PDF | Message « La version scannée a été enregistrée », bouton « Consulter » |
| 4. Retrouver la convention | Menu « Accords » | Mot-clé : *données* · Type : Convention spécifique · Domaine : Mobilité · Statut : Actif | **1 accord trouvé** → cliquer sur son intitulé |
| 5. Associer le comité de suivi | Sur la fiche, bloc « Comité de suivi » → « Gérer » | *Awa Ndiaye* (Président, UNCHK), « + Ajouter un membre » : *Moussa Traoré* (Co-président, Partenaire), *Khady Faye* (Secrétaire, UNCHK) → « Enregistrer l'accord » | Les 3 membres apparaissent sur la fiche |
| 6a. Ajouter une activité programmée | Bloc « Activités » → « + Activité » | Titre : *Séminaire de lancement de la mobilité* · Date : 20/11/2026 · Statut : Programmée · Lieu : *Campus UNCHK, Dakar* → « Ajouter l'activité » | Activité « Programmée » |
| 6b. Renseigner son déroulement | Sur l'activité → « Renseigner le déroulement » | Statut : Réalisée · Date de réalisation : 21/11/2026 · Compte rendu : *18 participants, calendrier 2027 validé* → « Enregistrer le déroulement » | Activité « Réalisée », compte rendu affiché, « prévue le 20/11/2026 » |
| 7. Consulter la fiche complète | Recharger la fiche (ou y revenir par « Accords ») | — | Informations, version scannée, comité (3 membres), activité réalisée avec son compte rendu |

Points à montrer au passage : la référence proposée automatiquement (étape 2), le message d'erreur si l'on enregistre
une activité « Réalisée » sans date (étape 6b), l'accord dans les **échéances** du tableau de bord si l'on choisit
une date de fin à moins de 90 jours.

> Pour rejouer la démonstration à l'identique, recréer la base de dev : `docker rm -f coop-postgres`, relancer la commande
> `docker run …` du § 5.3 de [05-installation-et-lancement.md](05-installation-et-lancement.md), puis `./mvnw`.
> Les données de démonstration sont rechargées et la référence `AC-2026-019` est de nouveau proposée.


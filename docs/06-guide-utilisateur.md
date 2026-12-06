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
2. Saisir l'identifiant et le mot de passe (compte de test : `gestionnaire` / `gestionnaire`).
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
- les **activités**, filtrables (Toutes, Programmées, Réalisées), avec un bouton pour en ajouter une ;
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

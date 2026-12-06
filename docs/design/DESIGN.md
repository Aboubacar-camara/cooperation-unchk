# Charte graphique et maquettes — Plateforme Coopération UNCHK

Ce dossier contient le design **validé** de l'application. Le frontend doit le reproduire **fidèlement** (couleurs, polices, espacements, mise en page, textes).

## 1. Contenu du dossier

| Fichier | Rôle |
|---|---|
| `maquettes/01-site-public-accueil.html` | Page publique « Accueil Coopération » (site de l'université) |
| `maquettes/02-admin-tableau-de-bord.html` | Espace gestionnaire — tableau de bord |
| `maquettes/03-admin-recherche-accords.html` | Espace gestionnaire — liste + recherche multicritère |
| `maquettes/04-admin-fiche-accord.html` | Espace gestionnaire — fiche détaillée d'un accord |
| `maquettes/05-admin-nouvel-accord.html` | Espace gestionnaire — formulaire de création / modification |
| `maquettes/06-admin-cartographie.html` | Espace gestionnaire — cartographie des partenariats |
| `assets/logo-unchk-horizontal.png` | Logo sur fond clair (fond transparent) |
| `assets/logo-unchk-horizontal-fond-sombre.png` | Logo sur fond marine (texte blanc) |
| `assets/logo-unchk-carre.png`, `assets/logo-unchk-carre-fond-sombre.png` | Logo carré (favicon, page de connexion) |
| `assets/unchk-batiment.jpg` | Photo du bâtiment (bannières) |
| `assets/monde-points.svg` | Carte du monde en points (cartographie) |

> **Comment lire les maquettes** : ce sont des prototypes HTML. Les balises `<sc-for>`, `<sc-if>` et les `{{ ... }}` sont du templating de maquette ; la classe `Component` en bas de chaque fichier contient des **données d'exemple fictives** (à remplacer par les vraies données de l'API). Les styles `style="..."` donnent les valeurs exactes à reproduire.

## 2. Couleurs (extraites du logo)

| Jeton | Valeur | Usage |
|---|---|---|
| `--bleu` | `#086FB7` | Couleur principale : boutons, liens, élément actif |
| `--bleu-fonce` | `#0A5A96` | Survol des liens/boutons, texte bleu sur fond clair |
| `--vert` | `#00A346` | Décor, Sénégal sur la carte, pastilles (jamais en petit texte sur blanc) |
| `--vert-texte` | `#007A35` | Texte vert / statut « Actif » / « Réalisée » |
| `--orange` | `#E08121` | Décor, Afrique sur la carte, alertes visuelles |
| `--orange-texte` | `#B4600F` | Texte orange / « Échéance proche » |
| `--marine` | `#214254` | Textes principaux, menu latéral, pied de page |
| `--marine-fonce` | `#18323F` | Section cartographie publique |
| `--texte-2` | `#52616B` / `#3D5361` | Textes secondaires |
| `--fond` | `#F4F7FA` | Fond de l'espace gestionnaire et des sections claires |
| `--bordure` | `#E3E9EF` (cartes), `#D5DEE5` (champs) | Bordures |
| Fonds de statut | Vert `#E5F6EC` · Orange `#FDF1E3` · Bleu `#E6F0F9` · Gris `#EEF1F4` | Pastilles de statut |

**Règles** : contraste texte ≥ 4,5:1 ; le logo n'est **jamais** posé sur fond bleu ; motif signature = **barre tricolore** bleu/vert/orange (3 segments égaux, 4–6 px).

## 3. Typographie (Google Fonts)

- **Titres** : `Barlow Condensed` 600/700, **en MAJUSCULES** (`text-transform: uppercase`) — rappelle « CHEIKH HAMIDOU KANE ».
- **Texte courant et interface** : `Nunito` 400/600/700/800.
- Tailles de référence : H1 public 64 px · H1 admin 40–44 px · titres de section 40–46 px · texte 15–18 px · libellés 13–14 px gras.
- « Eyebrow » (sur-titre) : 13 px, 800, majuscules, `letter-spacing: .12em`, couleur `--vert-texte`.

## 4. Composants communs

- **Cartes** : fond blanc, `border: 1px solid #E3E9EF`, `border-radius: 16px` (admin) / 18px (public), ombre `0 8px 24px rgba(33,66,84,.05)`.
- **Boutons** : principal bleu, texte blanc, 800, `min-height: 44px`, radius 10px (admin) ou 999px (public) ; secondaire blanc avec bordure `#D5DEE5`.
- **Pastilles filtres** (chips) : arrondies 999px, sélection = fond plein (marine ou bleu), `aria-pressed`.
- **Pastilles de statut** : Actif (vert), Échéance proche (orange), En négociation (bleu), Expiré (gris).
- **Menu latéral admin** : fond `#214254`, logo fond sombre en haut, barre tricolore, libellé « PLATEFORME DE LA COOPÉRATION », liens 14 px, élément actif fond `#2C5468`. Entrées : Tableau de bord, Accords, Nouvel accord, Cartographie, Partenaires, Modèles de documents, Administration, Site public.
- **En-tête admin** : recherche rapide, badge utilisateur (initiales + nom + rôle).

## 5. Écrans (voir chaque maquette pour le détail exact)

1. **Accueil public** : barre utilitaire marine → en-tête blanc (logo + menu + bouton « Devenir partenaire ») → bannière (titre, recherche, 3 chiffres clés, photo du bâtiment aux coins arrondis + carte flottante) → partenaires filtrables par région → **cartographie animée** → accords récents → documents à télécharger + formulaire « Devenir partenaire » → pied de page marine.
2. **Tableau de bord** : bannière marine avec photo, 4 KPI (pastille de couleur), accords par type, répartition géographique, échéances < 90 jours, activités récentes.
3. **Recherche multicritère** : filtres (mot-clé, type, zone, domaine, date, statut en chips) + tableau paginé + export CSV.
4. **Fiche accord** : en-tête (référence, statut, visibilité publique), informations générales, activités (filtre Toutes/Programmées/Réalisées), version scannée PDF, comité de suivi, avenants.
5. **Nouvel accord** : formulaire en 6 sections (Identification, Partenaire, Dates, Version scannée, Comité de suivi dynamique, Publication) + aide à la saisie.
6. **Cartographie admin** : filtres + carte + panneau de détail de la ville sélectionnée + statistiques par région.

## 6. Cartographie (identique dans les deux espaces)

- Fond : image `assets/monde-points.svg` (projection équirectangulaire, latitudes de **+80° à −56°**, viewBox `0 0 3600 1360`).
- Position d'un partenaire en % : `x = (longitude + 180) / 360 × 100` ; `y = (80 − latitude) / 136 × 100`.
- Lignes animées depuis **Dakar** (lon −17.44, lat 14.69) : courbes de Bézier quadratiques dans un `<svg>` superposé (même viewBox), point de contrôle = milieu du segment remonté de `0,32 × distance` ; `stroke-dasharray: 14 18` + animation `stroke-dashoffset` en boucle (1,6 s).
- Marqueurs : point 14 px (18 px pour Dakar / sélection) bordé de blanc + halo qui pulse (`scale .7 → 2.8`, 2,2 s).
- Couleurs : Sénégal vert, Afrique orange, Europe/Amériques/Asie bleu clair `#4FA3E0` (fond sombre).
- Respecter `prefers-reduced-motion` (couper les animations).

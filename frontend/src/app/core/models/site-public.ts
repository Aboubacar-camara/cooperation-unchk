// Modèles de l'API publique (/api/public/...) et du tableau de bord (/api/dashboard).
// Alignés sur les « records » Java : PartenairePublicDTO, AccordPublicDTO, StatistiquesPubliquesDTO,
// ModelePublicDTO et TableauDeBordDTO.

import {
  DomaineCooperation,
  Region,
  StatutAccord,
  StatutActivite,
  TypeAccord,
  TypeModele,
  TypeOrganisme,
} from './enumerations';

export interface PartenairePublic {
  id: number;
  nom: string;
  sigle: string | null;
  typeOrganisme: TypeOrganisme;
  pays: string;
  ville: string | null;
  region: Region;
  latitude: number | null;
  longitude: number | null;
  siteWeb: string | null;
  nbAccordsActifs: number;
  depuis: number | null;
  domaines: DomaineCooperation[];
}

export interface AccordPublic {
  id: number;
  reference: string;
  intitule: string;
  type: TypeAccord;
  domaine: DomaineCooperation;
  objet: string | null;
  dateSignature: string;
  dateFin: string | null;
  statut: StatutAccord;
  partenaireId: number;
  partenaireNom: string;
  partenairePays: string;
  partenaireVille: string | null;
  partenaireRegion: Region;
}

export interface StatistiquesPubliques {
  nbAccordsActifs: number;
  nbPartenaires: number;
  nbPays: number;
  nbNouveauxAccordsAnnee: number;
  partenairesParRegion: Record<Region, number>;
  /** Accords en cours par région du partenaire. */
  accordsParRegion: Record<Region, number>;
}

/** Formulaire « Devenir partenaire » (POST /api/public/demandes-partenariat). */
export interface DemandePartenariat {
  etablissement: string;
  email: string;
  projet: string;
}

export interface ModelePublic {
  id: number;
  titre: string;
  type: TypeModele;
  fichierContentType: string;
  taille: number;
}

export interface TableauDeBord {
  nbAccords: number;
  nbAccordsActifs: number;
  nbPartenaires: number;
  nbPays: number;
  nbPaysAfrique: number;
  nbEcheanceProche: number;
  accordsParType: Record<TypeAccord, number>;
  accordsParRegion: Record<Region, number>;
  echeances: {
    accordId: number;
    reference: string;
    intitule: string;
    partenaireNom: string;
    partenairePays: string;
    dateFin: string;
  }[];
  activitesRecentes: {
    activiteId: number;
    titre: string;
    statut: StatutActivite;
    date: string;
    accordId: number;
    partenaireNom: string;
  }[];
}

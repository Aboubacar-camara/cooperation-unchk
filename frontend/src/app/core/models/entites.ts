// Modèles TypeScript alignés sur les DTO du backend (service/dto/*DTO.java).
// Les dates « LocalDate » sont transmises en JSON sous forme de texte « AAAA-MM-JJ ».
// Les fichiers (Blob) sont transmis en base64 avec leur type MIME (« ...ContentType »).

import {
  DomaineCooperation,
  Etablissement,
  Reconduction,
  Region,
  RoleComite,
  StatutAccord,
  StatutActivite,
  TypeAccord,
  TypeDocument,
  TypeModele,
  TypeOrganisme,
} from './enumerations';

export interface Partenaire {
  id?: number;
  nom: string;
  sigle?: string | null;
  typeOrganisme: TypeOrganisme;
  pays: string;
  ville?: string | null;
  region: Region;
  latitude?: number | null;
  longitude?: number | null;
  siteWeb?: string | null;
  email?: string | null;
}

/** Référence courte vers un accord (accord parent d'un avenant, accord d'une activité...). */
export interface AccordReference {
  id: number;
  reference?: string;
  /** Renseignés pour l'accord parent (« AC-2021-003 · Accord-cadre »). */
  type?: TypeAccord;
  intitule?: string;
}

export interface Accord {
  id?: number;
  reference: string;
  intitule: string;
  type: TypeAccord;
  domaine: DomaineCooperation;
  objet?: string | null;
  dateSignature: string;
  dateEntreeVigueur?: string | null;
  dateFin?: string | null;
  reconduction: Reconduction;
  statut: StatutAccord;
  visiblePublic: boolean;
  accordParent?: AccordReference | null;
  /** Le backend renvoie un résumé du partenaire : id, nom, pays, ville et région. */
  partenaire: { id: number; nom?: string; pays?: string; ville?: string | null; region?: Region };
}

export interface DocumentAccord {
  id?: number;
  nomFichier: string;
  typeDocument: TypeDocument;
  fichier: string; // contenu en base64
  fichierContentType: string;
  accord: AccordReference;
}

export interface ComiteSuivi {
  id?: number;
  nom: string;
  dateCreation?: string | null;
  accord: AccordReference;
}

export interface MembreComite {
  id?: number;
  nomComplet: string;
  fonction?: string | null;
  role: RoleComite;
  etablissement: Etablissement;
  email?: string | null;
  comite: { id: number; nom?: string };
}

export interface Activite {
  id?: number;
  titre: string;
  description?: string | null;
  datePrevue: string;
  dateRealisation?: string | null;
  statut: StatutActivite;
  lieu?: string | null;
  accord: AccordReference;
}

export interface ModeleDocument {
  id?: number;
  titre: string;
  type: TypeModele;
  fichier: string; // contenu en base64
  fichierContentType: string;
  publie: boolean;
}

/** Utilisateur connecté (réponse de GET /api/account). */
export interface Compte {
  id: number;
  login: string;
  firstName?: string | null;
  lastName?: string | null;
  email?: string | null;
  langKey?: string;
  authorities: string[];
}

/** Demande reçue par le formulaire « Devenir partenaire » (réponse de GET /api/demandes-partenariat). */
export interface DemandePartenariat {
  id: number;
  etablissement: string;
  email: string;
  projet: string;
  dateDemande: string; // date et heure ISO, ex. « 2026-12-06T09:30:00Z »
  traitee: boolean;
}

/** Compte utilisateur vu par l'administrateur (AdminUserDTO de JHipster, /api/admin/users). */
export interface UtilisateurAdmin {
  id: number;
  login: string;
  firstName?: string | null;
  lastName?: string | null;
  email?: string | null;
  activated: boolean;
  langKey?: string | null;
  authorities: string[];
  createdDate?: string | null;
  lastModifiedDate?: string | null;
}

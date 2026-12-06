// Énumérations du backend (domain/enumeration) et leurs libellés en français pour l'interface.

export type Region = 'SENEGAL' | 'AFRIQUE' | 'EUROPE' | 'AMERIQUES' | 'ASIE';
export type TypeOrganisme =
  'UNIVERSITE' | 'INSTITUT' | 'ENTREPRISE' | 'ORGANISATION' | 'COLLECTIVITE';
export type TypeAccord = 'ACCORD_CADRE' | 'CONVENTION_SPECIFIQUE' | 'MEMORANDUM' | 'AVENANT';
export type DomaineCooperation = 'FORMATION' | 'RECHERCHE' | 'MOBILITE' | 'STAGES';
export type Reconduction = 'AUCUNE' | 'TACITE' | 'EXPRESSE';
export type StatutAccord = 'EN_NEGOCIATION' | 'ACTIF' | 'ECHEANCE_PROCHE' | 'EXPIRE';
export type TypeDocument = 'VERSION_SIGNEE' | 'AVENANT' | 'COMPTE_RENDU' | 'AUTRE';
export type RoleComite = 'PRESIDENT' | 'CO_PRESIDENT' | 'SECRETAIRE' | 'MEMBRE';
export type Etablissement = 'UNCHK' | 'PARTENAIRE';
export type StatutActivite = 'PROGRAMMEE' | 'REALISEE' | 'ANNULEE';
export type TypeModele = 'MODELE_ACCORD' | 'MODELE_AVENANT' | 'LISTE_CONVENTIONS' | 'AUTRE';

export const LIBELLES_REGION: Record<Region, string> = {
  SENEGAL: 'Sénégal',
  AFRIQUE: 'Afrique',
  EUROPE: 'Europe',
  AMERIQUES: 'Amériques',
  ASIE: 'Asie',
};

export const LIBELLES_TYPE_ORGANISME: Record<TypeOrganisme, string> = {
  UNIVERSITE: 'Université',
  INSTITUT: 'Institut',
  ENTREPRISE: 'Entreprise',
  ORGANISATION: 'Organisation',
  COLLECTIVITE: 'Collectivité',
};

export const LIBELLES_TYPE_ACCORD: Record<TypeAccord, string> = {
  ACCORD_CADRE: 'Accord-cadre',
  CONVENTION_SPECIFIQUE: 'Convention spécifique',
  MEMORANDUM: "Mémorandum d'entente",
  AVENANT: 'Avenant',
};

/** Libellés courts utilisés sur le site public (maquette 01 : « Mémorandum »). */
export const LIBELLES_TYPE_ACCORD_COURT: Record<TypeAccord, string> = {
  ACCORD_CADRE: 'Accord-cadre',
  CONVENTION_SPECIFIQUE: 'Convention spécifique',
  MEMORANDUM: 'Mémorandum',
  AVENANT: 'Avenant',
};

export const LIBELLES_DOMAINE: Record<DomaineCooperation, string> = {
  FORMATION: 'Formation',
  RECHERCHE: 'Recherche',
  MOBILITE: 'Mobilité',
  STAGES: 'Stages',
};

export const LIBELLES_RECONDUCTION: Record<Reconduction, string> = {
  AUCUNE: 'Aucune',
  TACITE: 'Tacite',
  EXPRESSE: 'Expresse',
};

export const LIBELLES_STATUT_ACCORD: Record<StatutAccord, string> = {
  ACTIF: 'Actif',
  ECHEANCE_PROCHE: 'Échéance proche',
  EN_NEGOCIATION: 'En négociation',
  EXPIRE: 'Expiré',
};

export const LIBELLES_TYPE_DOCUMENT: Record<TypeDocument, string> = {
  VERSION_SIGNEE: 'Version signée',
  AVENANT: 'Avenant',
  COMPTE_RENDU: 'Compte rendu',
  AUTRE: 'Autre',
};

export const LIBELLES_ROLE_COMITE: Record<RoleComite, string> = {
  PRESIDENT: 'Président(e)',
  CO_PRESIDENT: 'Co-président(e)',
  SECRETAIRE: 'Secrétaire',
  MEMBRE: 'Membre',
};

export const LIBELLES_STATUT_ACTIVITE: Record<StatutActivite, string> = {
  PROGRAMMEE: 'Programmée',
  REALISEE: 'Réalisée',
  ANNULEE: 'Annulée',
};

export const LIBELLES_TYPE_MODELE: Record<TypeModele, string> = {
  MODELE_ACCORD: "Modèle d'accord",
  MODELE_AVENANT: "Modèle d'avenant",
  LISTE_CONVENTIONS: 'Liste des conventions',
  AUTRE: 'Autre',
};

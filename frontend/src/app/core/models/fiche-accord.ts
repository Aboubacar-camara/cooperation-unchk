// Modèles de la fiche accord (GET /api/accords/{id}/fiche) et du formulaire complet
// (POST /api/accords/formulaire, PUT /api/accords/{id}/formulaire).
// Alignés sur FicheAccordDTO.java et FormulaireAccordDTO.java.

import { Accord, Activite, ComiteSuivi, MembreComite, Partenaire } from './entites';
import { Etablissement, RoleComite, TypeDocument } from './enumerations';

export interface DocumentResume {
  id: number;
  nomFichier: string;
  typeDocument: TypeDocument;
  fichierContentType: string;
  taille: number;
}

export interface AvenantResume {
  id: number;
  reference: string;
  intitule: string;
  dateSignature: string;
  documentJoint: boolean;
}

export interface FicheAccord {
  accord: Accord;
  partenaire: Partenaire;
  joursRestants: number | null;
  activites: Activite[];
  documents: DocumentResume[];
  comite: ComiteSuivi | null;
  membres: MembreComite[];
  avenants: AvenantResume[];
}

/** Fichier envoyé en base64 dans le JSON. */
export interface FichierEnvoye {
  nomFichier: string;
  fichier: string;
  fichierContentType: string;
}

export interface MembreFormulaire {
  id?: number | null;
  nomComplet: string;
  role: RoleComite;
  etablissement: Etablissement;
  fonction?: string | null;
  email?: string | null;
}

export interface FormulaireAccord {
  accord: Partial<Accord>;
  nouveauPartenaire: Partenaire | null;
  scan: FichierEnvoye | null;
  membres: MembreFormulaire[];
  brouillon: boolean;
}

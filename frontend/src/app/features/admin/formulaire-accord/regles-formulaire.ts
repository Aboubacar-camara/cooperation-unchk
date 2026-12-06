import { AbstractControl, FormArray, ValidationErrors, ValidatorFn } from '@angular/forms';

// Règles de validation du formulaire d'accord (maquette 05).
// Ce sont les mêmes règles que celles du backend (AccordRegles.java, FicheAccordService.java) :
// le frontend les vérifie pour prévenir l'utilisateur tout de suite, le backend les revérifie toujours.

/** Taille maximale de la version scannée : 10 Mo. */
export const TAILLE_MAX_SCAN = 10 * 1024 * 1024;

/** Types de fichiers acceptés pour la version scannée. */
export const TYPES_SCAN = ['application/pdf', 'image/jpeg', 'image/png'];

/** La date de fin doit être postérieure à la date de signature (validateur du groupe « dates »). */
export const dateFinApresSignature: ValidatorFn = (
  groupe: AbstractControl,
): ValidationErrors | null => {
  const signature = groupe.get('dateSignature')?.value as string;
  const fin = groupe.get('dateFin')?.value as string;
  // Les dates « AAAA-MM-JJ » se comparent correctement comme du texte
  return signature && fin && fin <= signature ? { dateFinAvantSignature: true } : null;
};

/** Un avenant doit avoir un accord parent (validateur du groupe « identification »). */
export const avenantAvecParent: ValidatorFn = (
  groupe: AbstractControl,
): ValidationErrors | null => {
  const type = groupe.get('type')?.value;
  const parent = groupe.get('accordParentId')?.value;
  return type === 'AVENANT' && !parent ? { avenantSansParent: true } : null;
};

/** Il faut choisir un partenaire existant OU saisir le nom et le pays d'un nouveau partenaire. */
export const partenaireRenseigne: ValidatorFn = (
  groupe: AbstractControl,
): ValidationErrors | null => {
  const existant = groupe.get('partenaireId')?.value;
  const nom = (groupe.get('nom')?.value as string)?.trim();
  const pays = groupe.get('pays')?.value;
  if (existant) return null;
  if (!nom) return { partenaireAbsent: true };
  if (!pays) return { paysAbsent: true };
  return null;
};

/** Si des membres sont saisis, au moins l'un d'eux doit être président du comité. */
export const auMoinsUnPresident: ValidatorFn = (
  tableau: AbstractControl,
): ValidationErrors | null => {
  const membres = (tableau as FormArray).controls
    .map((c) => c.value as { nomComplet: string; role: string })
    .filter((m) => m.nomComplet?.trim());
  if (membres.length === 0) return null;
  return membres.some((m) => m.role === 'PRESIDENT') ? null : { sansPresident: true };
};

/** Vérifie le fichier choisi pour la version scannée ; renvoie un message d'erreur ou null. */
export function verifierScan(fichier: File): string | null {
  if (!TYPES_SCAN.includes(fichier.type))
    return 'La version scannée doit être un fichier PDF, JPG ou PNG.';
  if (fichier.size > TAILLE_MAX_SCAN) return 'La version scannée ne doit pas dépasser 10 Mo.';
  return null;
}

/**
 * Une activité « réalisée » doit indiquer sa date de réalisation
 * (validateur du formulaire « déroulement » de la fiche ; même règle que ActiviteRegles.java).
 */
export const dateRealisationSiRealisee: ValidatorFn = (
  groupe: AbstractControl,
): ValidationErrors | null => {
  const statut = groupe.get('statut')?.value;
  const date = groupe.get('dateRealisation')?.value;
  return statut === 'REALISEE' && !date ? { dateRealisationManquante: true } : null;
};

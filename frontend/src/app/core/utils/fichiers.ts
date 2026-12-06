// Petits utilitaires pour les fichiers (lecture, taille, téléchargement).

/** 766 → « 1 Ko », 2 400 000 → « 2,3 Mo ». */
export function tailleLisible(octets: number): string {
  if (octets < 1024 * 1024) return `${Math.max(1, Math.round(octets / 1024))} Ko`;
  return `${(octets / (1024 * 1024)).toFixed(1).replace('.', ',')} Mo`;
}

/** « PDF », « DOCX », « JPG »... d'après le type MIME. */
export function extensionFichier(contentType: string): string {
  if (contentType === 'application/pdf') return 'PDF';
  if (contentType.includes('wordprocessingml')) return 'DOCX';
  if (contentType === 'application/msword') return 'DOC';
  if (contentType === 'image/jpeg') return 'JPG';
  if (contentType === 'image/png') return 'PNG';
  return 'FICHIER';
}

/**
 * Lit un fichier choisi par l'utilisateur et renvoie son contenu en base64
 * (format attendu par le backend JHipster pour les champs « Blob »).
 */
export function lireEnBase64(fichier: File): Promise<string> {
  return new Promise((resoudre, rejeter) => {
    const lecteur = new FileReader();
    lecteur.onload = () => {
      // lecteur.result vaut « data:application/pdf;base64,JVBERi0... » : on garde la partie après la virgule
      const resultat = String(lecteur.result);
      resoudre(resultat.substring(resultat.indexOf(',') + 1));
    };
    lecteur.onerror = () => rejeter(lecteur.error);
    lecteur.readAsDataURL(fichier);
  });
}

/** Ouvre un fichier (Blob) dans un nouvel onglet, ou le télécharge si « nomFichier » est donné. */
export function ouvrirBlob(blob: Blob, nomFichier?: string): void {
  const url = URL.createObjectURL(blob);
  const lien = document.createElement('a');
  lien.href = url;
  if (nomFichier) {
    lien.download = nomFichier;
  } else {
    lien.target = '_blank';
    lien.rel = 'noopener';
  }
  lien.click();
  // On libère la mémoire un peu plus tard (le temps que le navigateur ouvre le fichier)
  setTimeout(() => URL.revokeObjectURL(url), 60_000);
}

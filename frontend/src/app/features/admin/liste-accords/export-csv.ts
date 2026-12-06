import { Accord } from '../../../core/models/entites';
import {
  LIBELLES_DOMAINE,
  LIBELLES_STATUT_ACCORD,
  LIBELLES_TYPE_ACCORD,
} from '../../../core/models/enumerations';

/**
 * Génère un fichier CSV des accords et le fait télécharger par le navigateur.
 * Séparateur « ; » et encodage UTF-8 avec BOM : le fichier s'ouvre directement dans Excel en français.
 */
export function exporterCsv(accords: Accord[]): void {
  const entete = [
    'Référence',
    'Intitulé',
    'Partenaire',
    'Pays',
    'Type',
    'Domaine',
    'Date de signature',
    'Date de fin',
    'Statut',
    'Visible sur le site public',
  ];
  const lignes = accords.map((a) => [
    a.reference,
    a.intitule,
    a.partenaire?.nom ?? '',
    a.partenaire?.pays ?? '',
    LIBELLES_TYPE_ACCORD[a.type],
    LIBELLES_DOMAINE[a.domaine],
    a.dateSignature ?? '',
    a.dateFin ?? '',
    LIBELLES_STATUT_ACCORD[a.statut],
    a.visiblePublic ? 'Oui' : 'Non',
  ]);
  const contenu = [entete, ...lignes].map((ligne) => ligne.map(celluleCsv).join(';')).join('\r\n');

  const blob = new Blob(['﻿' + contenu], { type: 'text/csv;charset=utf-8' });
  const lien = document.createElement('a');
  lien.href = URL.createObjectURL(blob);
  lien.download = `accords-cooperation-${new Date().toISOString().substring(0, 10)}.csv`;
  lien.click();
  URL.revokeObjectURL(lien.href);
}

/** Met une valeur entre guillemets si elle contient un « ; », un guillemet ou un retour à la ligne. */
export function celluleCsv(valeur: string): string {
  return /[;"\n\r]/.test(valeur) ? `"${valeur.replace(/"/g, '""')}"` : valeur;
}

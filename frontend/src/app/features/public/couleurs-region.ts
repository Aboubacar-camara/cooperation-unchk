import { Region } from '../../core/models/enumerations';

/**
 * Couleurs par région utilisées sur le site public (maquette 01) :
 * - « teinte » (fond clair) et « encre » (texte) des pastilles d'initiales des partenaires ;
 * - « carte » : couleur de la région sur la carte et dans les statistiques (fond sombre).
 */
export const COULEURS_REGION: Record<
  Region,
  { teinte: string; encre: string; carte: string; statistique: string }
> = {
  SENEGAL: { teinte: '#E5F6EC', encre: '#007A35', carte: '#00A346', statistique: '#00A346' },
  AFRIQUE: { teinte: '#FDF1E3', encre: '#B4600F', carte: '#E08121', statistique: '#E08121' },
  EUROPE: { teinte: '#E6F0F9', encre: '#086FB7', carte: '#4FA3E0', statistique: '#086FB7' },
  AMERIQUES: { teinte: '#E6F0F9', encre: '#0A5A96', carte: '#4FA3E0', statistique: '#086FB7' },
  ASIE: { teinte: '#EEF1F4', encre: '#214254', carte: '#4FA3E0', statistique: '#086FB7' },
};

/** Ordre d'affichage des régions. */
export const REGIONS: Region[] = ['SENEGAL', 'AFRIQUE', 'EUROPE', 'AMERIQUES', 'ASIE'];

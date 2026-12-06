import { Region } from './enumerations';

/**
 * Liste des pays proposés dans le formulaire « Nouveau partenaire », avec leur région.
 * La région est ainsi déduite automatiquement du pays (le gestionnaire n'a pas à la saisir).
 * Liste volontairement courte : on peut la compléter selon les besoins du Service de la Coopération.
 */
export const PAYS: { nom: string; region: Region }[] = [
  { nom: 'Sénégal', region: 'SENEGAL' },
  // Afrique
  { nom: 'Algérie', region: 'AFRIQUE' },
  { nom: 'Bénin', region: 'AFRIQUE' },
  { nom: 'Burkina Faso', region: 'AFRIQUE' },
  { nom: 'Cameroun', region: 'AFRIQUE' },
  { nom: 'Cap-Vert', region: 'AFRIQUE' },
  { nom: "Côte d'Ivoire", region: 'AFRIQUE' },
  { nom: 'Gabon', region: 'AFRIQUE' },
  { nom: 'Gambie', region: 'AFRIQUE' },
  { nom: 'Ghana', region: 'AFRIQUE' },
  { nom: 'Guinée', region: 'AFRIQUE' },
  { nom: 'Guinée-Bissau', region: 'AFRIQUE' },
  { nom: 'Kenya', region: 'AFRIQUE' },
  { nom: 'Mali', region: 'AFRIQUE' },
  { nom: 'Maroc', region: 'AFRIQUE' },
  { nom: 'Mauritanie', region: 'AFRIQUE' },
  { nom: 'Niger', region: 'AFRIQUE' },
  { nom: 'Nigeria', region: 'AFRIQUE' },
  { nom: 'République démocratique du Congo', region: 'AFRIQUE' },
  { nom: 'Rwanda', region: 'AFRIQUE' },
  { nom: 'Togo', region: 'AFRIQUE' },
  { nom: 'Tunisie', region: 'AFRIQUE' },
  // Europe
  { nom: 'Allemagne', region: 'EUROPE' },
  { nom: 'Belgique', region: 'EUROPE' },
  { nom: 'Espagne', region: 'EUROPE' },
  { nom: 'France', region: 'EUROPE' },
  { nom: 'Italie', region: 'EUROPE' },
  { nom: 'Portugal', region: 'EUROPE' },
  { nom: 'Royaume-Uni', region: 'EUROPE' },
  { nom: 'Suisse', region: 'EUROPE' },
  // Amériques
  { nom: 'Brésil', region: 'AMERIQUES' },
  { nom: 'Canada', region: 'AMERIQUES' },
  { nom: 'États-Unis', region: 'AMERIQUES' },
  { nom: 'Haïti', region: 'AMERIQUES' },
  // Asie
  { nom: 'Chine', region: 'ASIE' },
  { nom: 'Corée du Sud', region: 'ASIE' },
  { nom: 'Inde', region: 'ASIE' },
  { nom: 'Japon', region: 'ASIE' },
  { nom: 'Turquie', region: 'ASIE' },
  { nom: 'Viêt Nam', region: 'ASIE' },
];

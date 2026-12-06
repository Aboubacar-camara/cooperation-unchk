import { PartenairePublic } from '../../core/models/site-public';
import { VilleCarte } from './world-map';

/** Clé de la ville d'un partenaire, par exemple « Lyon|France ». */
export function cleVille(p: PartenairePublic): string {
  return `${p.ville ?? p.pays}|${p.pays}`;
}

/**
 * Regroupe les partenaires par ville pour la carte : plusieurs partenaires de Dakar
 * ne donnent qu'un seul point « Dakar ». Les partenaires sans coordonnées GPS sont ignorés.
 */
export function villesDepuisPartenaires(partenaires: PartenairePublic[]): VilleCarte[] {
  const villes = new Map<string, VilleCarte>();
  for (const p of partenaires) {
    if (p.latitude === null || p.longitude === null) {
      continue;
    }
    const nomVille = p.ville ?? p.pays;
    const cle = `${nomVille}|${p.pays}`;
    if (!villes.has(cle)) {
      villes.set(cle, {
        cle,
        ville: nomVille,
        pays: p.pays,
        region: p.region,
        latitude: p.latitude,
        longitude: p.longitude,
      });
    }
  }
  return [...villes.values()];
}

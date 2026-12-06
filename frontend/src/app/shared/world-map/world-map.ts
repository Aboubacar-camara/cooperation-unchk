import { Component, computed, input, model } from '@angular/core';
import { Region } from '../../core/models/enumerations';

/** Une ville affichée sur la carte (on regroupe les partenaires d'une même ville). */
export interface VilleCarte {
  /** Identifiant unique de la ville, par exemple « Lyon|France ». */
  cle: string;
  ville: string;
  pays: string;
  region: Region;
  latitude: number;
  longitude: number;
}

/** Siège de l'UNCHK : toutes les lignes partent de Dakar. */
const DAKAR = { latitude: 14.69, longitude: -17.44 };

/** Dimensions de l'image monde-points.svg (viewBox « 0 0 3600 1360 »). */
export const LARGEUR = 3600;
export const HAUTEUR = 1360;

/** Couleur d'une région sur fond sombre (DESIGN.md §6). */
function couleurRegion(region: Region): string {
  if (region === 'SENEGAL') return 'var(--vert)';
  if (region === 'AFRIQUE') return 'var(--orange)';
  return 'var(--bleu-carte)';
}

/**
 * Projection équirectangulaire de la carte : latitudes de +80° à −56°.
 * Renvoie la position en pourcentage de la largeur / hauteur de l'image.
 */
export function positionEnPourcentage(
  latitude: number,
  longitude: number,
): { x: number; y: number } {
  return {
    x: ((longitude + 180) / 360) * 100,
    y: ((80 - latitude) / 136) * 100,
  };
}

/**
 * Carte du monde animée des partenariats (DESIGN.md §6), utilisée sur le site public et dans l'espace gestionnaire.
 * <ul>
 *   <li>fond : image en points « monde-points.svg » ;</li>
 *   <li>une courbe animée relie Dakar à chaque ville partenaire ;</li>
 *   <li>chaque ville est un bouton (point + halo qui pulse) ; un clic la sélectionne.</li>
 * </ul>
 * Utilisation : <app-world-map [villes]="villes" [regionFiltre]="region" [(selection)]="cleVille" />
 */
@Component({
  selector: 'app-world-map',
  templateUrl: './world-map.html',
  styleUrl: './world-map.scss',
})
export class WorldMapComponent {
  /** Villes à afficher. */
  readonly villes = input<VilleCarte[]>([]);

  /** Région mise en avant (null = toutes). Le Sénégal reste toujours visible. */
  readonly regionFiltre = input<Region | null>(null);

  /** Clé de la ville sélectionnée (liaison à double sens avec [(selection)]). */
  readonly selection = model<string | null>(null);

  protected readonly largeur = LARGEUR;
  protected readonly hauteur = HAUTEUR;

  /** Lignes Dakar → ville, sous forme de courbes de Bézier quadratiques. */
  protected readonly lignes = computed(() =>
    this.villes()
      .filter((v) => !estDakar(v))
      .map((v) => {
        const enAvant =
          v.cle === this.selection() ||
          (this.regionFiltre() !== null && v.region === this.regionFiltre());
        return {
          cle: v.cle,
          chemin: courbeDepuisDakar(v.latitude, v.longitude),
          couleur: v.region === 'AFRIQUE' ? 'var(--orange)' : 'var(--bleu-carte)',
          epaisseur: enAvant ? 9 : 5,
          opacite: this.estDansLaRegion(v.region) ? (enAvant ? 1 : 0.55) : 0.1,
        };
      }),
  );

  /** Marqueurs (un bouton par ville). */
  protected readonly marqueurs = computed(() =>
    this.villes().map((v) => {
      const position = positionEnPourcentage(v.latitude, v.longitude);
      const grand = estDakar(v) || v.cle === this.selection();
      return {
        cle: v.cle,
        x: position.x,
        y: position.y,
        couleur: couleurRegion(v.region),
        taille: grand ? 18 : 14,
        selectionne: v.cle === this.selection(),
        opacite: this.estDansLaRegion(v.region) ? 1 : 0.3,
        libelleAccessible: `${v.ville}, ${v.pays}`,
      };
    }),
  );

  /** Étiquette blanche au-dessus de la ville sélectionnée. */
  protected readonly etiquette = computed(() => {
    const ville = this.villes().find((v) => v.cle === this.selection());
    if (!ville) return null;
    const position = positionEnPourcentage(ville.latitude, ville.longitude);
    return { texte: ville.ville, x: position.x, y: position.y };
  });

  protected choisir(cle: string): void {
    this.selection.set(cle);
  }

  private estDansLaRegion(region: Region): boolean {
    const filtre = this.regionFiltre();
    return filtre === null || region === filtre || region === 'SENEGAL';
  }
}

function arrondi(valeur: number): number {
  return Math.round(valeur);
}

/** Vrai pour une ville située à Dakar (pas de ligne : c'est le point de départ). */
export function estDakar(v: { latitude: number; longitude: number }): boolean {
  return (
    Math.abs(v.latitude - DAKAR.latitude) < 0.2 && Math.abs(v.longitude - DAKAR.longitude) < 0.2
  );
}

/** Position en pixels dans l'image de fond (3600 × 1360). */
export function versPixels(latitude: number, longitude: number): { x: number; y: number } {
  const p = positionEnPourcentage(latitude, longitude);
  return { x: (p.x / 100) * LARGEUR, y: (p.y / 100) * HAUTEUR };
}

/**
 * Chemin SVG de la courbe Dakar → ville (« M x y Q cx cy x2 y2 ») :
 * le point de contrôle est le milieu du segment, remonté de 0,32 × la distance.
 * Utilisé par la carte et par l'export PNG de la cartographie.
 */
export function courbeDepuisDakar(latitude: number, longitude: number): string {
  const depart = versPixels(DAKAR.latitude, DAKAR.longitude);
  const arrivee = versPixels(latitude, longitude);
  const distance = Math.hypot(arrivee.x - depart.x, arrivee.y - depart.y);
  const controleX = (depart.x + arrivee.x) / 2;
  const controleY = (depart.y + arrivee.y) / 2 - 0.32 * distance;
  return `M${arrondi(depart.x)} ${arrondi(depart.y)} Q${arrondi(controleX)} ${arrondi(controleY)} ${arrondi(arrivee.x)} ${arrondi(arrivee.y)}`;
}

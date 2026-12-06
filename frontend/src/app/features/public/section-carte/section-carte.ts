import { Component, computed, effect, input, signal } from '@angular/core';
import {
  DomaineCooperation,
  LIBELLES_DOMAINE,
  LIBELLES_REGION,
  Region,
} from '../../../core/models/enumerations';
import { PartenairePublic, StatistiquesPubliques } from '../../../core/models/site-public';
import { WorldMapComponent } from '../../../shared/world-map/world-map';
import { cleVille, villesDepuisPartenaires } from '../../../shared/world-map/villes';
import { COULEURS_REGION, REGIONS } from '../couleurs-region';

/**
 * Section « Cartographie des partenariats » du site public (maquette 01) :
 * filtres par région, carte animée, panneau de la ville sélectionnée et chiffres par région.
 */
@Component({
  selector: 'app-section-carte',
  imports: [WorldMapComponent],
  templateUrl: './section-carte.html',
  styleUrl: './section-carte.scss',
})
export class SectionCarteComponent {
  readonly partenaires = input<PartenairePublic[]>([]);
  readonly statistiques = input<StatistiquesPubliques | null>(null);

  protected readonly region = signal<Region | null>(null);
  protected readonly selection = signal<string | null>(null);

  /** Filtres de la carte (comme la maquette : le Sénégal est toujours affiché). */
  protected readonly filtres: { valeur: Region | null; libelle: string }[] = [
    { valeur: null, libelle: 'Toutes' },
    ...(['AFRIQUE', 'EUROPE', 'AMERIQUES', 'ASIE'] as Region[]).map((r) => ({
      valeur: r,
      libelle: LIBELLES_REGION[r],
    })),
  ];

  protected readonly villes = computed(() => villesDepuisPartenaires(this.partenaires()));

  constructor() {
    // Au chargement des données : on sélectionne Dakar (siège de l'UNCHK) par défaut
    effect(() => {
      const villes = this.villes();
      if (this.selection() === null && villes.length > 0) {
        this.selection.set((villes.find((v) => v.ville === 'Dakar') ?? villes[0]).cle);
      }
    });
  }

  /** Informations du panneau pour la ville sélectionnée. */
  protected readonly detail = computed(() => {
    const ville = this.villes().find((v) => v.cle === this.selection());
    if (!ville) return null;
    const partenairesVille = this.partenaires().filter((p) => cleVille(p) === ville.cle);
    return {
      ville: ville.ville,
      pays: ville.pays,
      region: LIBELLES_REGION[ville.region],
      couleur: COULEURS_REGION[ville.region].carte,
      partenaires: listeNoms(partenairesVille.map((p) => p.nom)),
      nbAccords: partenairesVille.reduce((total, p) => total + p.nbAccordsActifs, 0),
      domaine: domainePrincipal(partenairesVille),
    };
  });

  /** Vignettes sous la carte : « 17 accords au Sénégal », « 14 accords · Afrique »... */
  protected readonly chiffresRegions = computed(() => {
    const stats = this.statistiques();
    return REGIONS.map((r) => ({
      region: r,
      nombre: stats?.accordsParRegion[r] ?? 0,
      libelle: r === 'SENEGAL' ? 'accords au Sénégal' : `accords · ${LIBELLES_REGION[r]}`,
      couleur: COULEURS_REGION[r].statistique,
    }));
  });

  /** Choix d'une région : on sélectionne aussi la première ville de cette région. */
  protected choisirRegion(region: Region | null): void {
    this.region.set(region);
    const villes = this.villes();
    const ville =
      region === null
        ? villes.find((v) => v.ville === 'Dakar')
        : villes.find((v) => v.region === region);
    if (ville) {
      this.selection.set(ville.cle);
    }
  }
}

/** « A », « A, B » ou « A, B et 7 autres ». */
function listeNoms(noms: string[]): string {
  if (noms.length <= 2) return noms.join(', ');
  return `${noms[0]}, ${noms[1]} et ${noms.length - 2} autre${noms.length - 2 > 1 ? 's' : ''}`;
}

/** Domaine le plus fréquent parmi les domaines principaux des partenaires de la ville. */
function domainePrincipal(partenaires: PartenairePublic[]): string {
  const compteur = new Map<DomaineCooperation, number>();
  for (const p of partenaires) {
    const domaine = p.domaines[0];
    if (domaine) compteur.set(domaine, (compteur.get(domaine) ?? 0) + 1);
  }
  let meilleur: DomaineCooperation | null = null;
  for (const [domaine, nombre] of compteur) {
    if (meilleur === null || nombre > (compteur.get(meilleur) ?? 0)) meilleur = domaine;
  }
  return meilleur ? LIBELLES_DOMAINE[meilleur] : '–';
}

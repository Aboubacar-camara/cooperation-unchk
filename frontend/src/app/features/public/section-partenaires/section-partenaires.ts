import { Component, computed, input, signal } from '@angular/core';
import {
  LIBELLES_DOMAINE,
  LIBELLES_REGION,
  LIBELLES_TYPE_ORGANISME,
  Region,
} from '../../../core/models/enumerations';
import { PartenairePublic } from '../../../core/models/site-public';
import { COULEURS_REGION, REGIONS } from '../couleurs-region';

/**
 * Section « Nos partenaires » (maquette 01) : cartes des partenaires filtrables par région.
 */
@Component({
  selector: 'app-section-partenaires',
  templateUrl: './section-partenaires.html',
  styleUrl: './section-partenaires.scss',
})
export class SectionPartenairesComponent {
  readonly partenaires = input<PartenairePublic[]>([]);

  /** Région choisie (null = « Toutes »). */
  protected readonly region = signal<Region | null>(null);

  protected readonly filtres = [
    { valeur: null, libelle: 'Toutes' },
    ...REGIONS.map((r) => ({ valeur: r, libelle: LIBELLES_REGION[r] })),
  ];

  /** Cartes affichées : partenaires de la région choisie, les plus actifs en premier (comme la maquette). */
  protected readonly cartes = computed(() =>
    this.partenaires()
      .filter((p) => this.region() === null || p.region === this.region())
      .sort((a, b) => b.nbAccordsActifs - a.nbAccordsActifs || a.nom.localeCompare(b.nom, 'fr'))
      .map((p) => ({
        id: p.id,
        nom: p.nom,
        pays: p.pays,
        initiales: initiales(p.nom),
        teinte: COULEURS_REGION[p.region].teinte,
        encre: COULEURS_REGION[p.region].encre,
        domaines:
          p.domaines.map((d) => LIBELLES_DOMAINE[d]).join(' · ') || 'Coopération en préparation',
        type: LIBELLES_TYPE_ORGANISME[p.typeOrganisme],
        nbAccords: p.nbAccordsActifs,
        depuis: p.depuis,
      })),
  );
}

/** Initiales d'un nom : première lettre des 2 premiers mots de plus de 3 lettres (« Université Lumière Atlantique » → « UL »). */
export function initiales(nom: string): string {
  return nom
    .split(' ')
    .filter((mot) => mot.length > 3)
    .slice(0, 2)
    .map((mot) => mot[0].toUpperCase())
    .join('');
}

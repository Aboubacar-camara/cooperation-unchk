import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Accord } from '../../../core/models/entites';
import {
  DomaineCooperation,
  LIBELLES_DOMAINE,
  LIBELLES_REGION,
  LIBELLES_TYPE_ACCORD,
  Region,
  TypeAccord,
} from '../../../core/models/enumerations';
import { PartenairePublic } from '../../../core/models/site-public';
import { AccordService } from '../../../core/services/entites.service';
import { SitePublicService } from '../../../core/services/site-public.service';
import { VilleCarte, WorldMapComponent } from '../../../shared/world-map/world-map';
import { cleVille, villesDepuisPartenaires } from '../../../shared/world-map/villes';
import { COULEURS_REGION, REGIONS } from '../../public/couleurs-region';
import { exporterCartePng } from './export-png';

/** Filtre « Statut » de la maquette : en vigueur = actif ou échéance proche. */
type FiltreStatut = 'EN_VIGUEUR' | 'ECHEANCE_PROCHE' | 'TOUS';

/**
 * Cartographie des partenariats (maquette 06) : carte animée filtrable,
 * panneau de détail de la ville sélectionnée et totaux par région.
 * Données : partenaires (coordonnées GPS) + tous les accords (API gestionnaire).
 */
@Component({
  selector: 'app-cartographie',
  imports: [FormsModule, RouterLink, WorldMapComponent],
  templateUrl: './cartographie.html',
  styleUrl: './cartographie.scss',
  host: { class: 'page-admin' },
})
export class CartographieComponent {
  private readonly partenaires = signal<PartenairePublic[]>([]);
  private readonly accords = signal<Accord[]>([]);
  protected readonly erreur = signal(false);

  // --- Filtres ---
  protected readonly region = signal<Region | null>(null);
  protected readonly type = signal<TypeAccord | ''>('');
  protected readonly statut = signal<FiltreStatut>('EN_VIGUEUR');
  protected readonly domaine = signal<DomaineCooperation | ''>('');
  protected readonly selection = signal<string | null>(null);

  protected readonly puces: { valeur: Region | null; libelle: string }[] = [
    { valeur: null, libelle: 'Toutes' },
    { valeur: 'AFRIQUE', libelle: 'Afrique' },
    { valeur: 'EUROPE', libelle: 'Europe' },
    { valeur: 'AMERIQUES', libelle: 'Amériques' },
    { valeur: 'ASIE', libelle: 'Asie' },
  ];
  protected readonly types: TypeAccord[] = [
    'ACCORD_CADRE',
    'CONVENTION_SPECIFIQUE',
    'MEMORANDUM',
    'AVENANT',
  ];
  protected readonly libellesType = LIBELLES_TYPE_ACCORD;
  protected readonly domaines = Object.keys(LIBELLES_DOMAINE) as DomaineCooperation[];
  protected readonly libellesDomaine = LIBELLES_DOMAINE;

  /** Accords correspondant aux filtres type / statut / domaine. */
  private readonly accordsFiltres = computed(() =>
    this.accords().filter((a) => {
      if (this.type() && a.type !== this.type()) return false;
      if (this.domaine() && a.domaine !== this.domaine()) return false;
      if (this.statut() === 'EN_VIGUEUR')
        return a.statut === 'ACTIF' || a.statut === 'ECHEANCE_PROCHE';
      if (this.statut() === 'ECHEANCE_PROCHE') return a.statut === 'ECHEANCE_PROCHE';
      return true;
    }),
  );

  /** Accords regroupés par ville du partenaire (clé « Lyon|France »). */
  private readonly accordsParVille = computed(() => {
    const parVille = new Map<string, Accord[]>();
    for (const a of this.accordsFiltres()) {
      const cle = `${a.partenaire.ville ?? a.partenaire.pays}|${a.partenaire.pays}`;
      parVille.set(cle, [...(parVille.get(cle) ?? []), a]);
    }
    return parVille;
  });

  /** Villes affichées : celles qui ont au moins un accord correspondant aux filtres. */
  protected readonly villes = computed<VilleCarte[]>(() => {
    const avecAccords = this.partenaires().filter((p) => this.accordsParVille().has(cleVille(p)));
    return villesDepuisPartenaires(avecAccords);
  });

  /** Ville sélectionnée et son détail (panneau de droite). */
  protected readonly detail = computed(() => {
    const ville = this.villes().find((v) => v.cle === this.selection()) ?? this.villes()[0];
    if (!ville) return null;
    const accords = this.accordsParVille().get(ville.cle) ?? [];
    return {
      ville,
      couleur: COULEURS_REGION[ville.region].carte,
      libelleRegion: LIBELLES_REGION[ville.region],
      actifs: accords.filter((a) => a.statut === 'ACTIF' || a.statut === 'ECHEANCE_PROCHE').length,
      echeance: accords.filter((a) => a.statut === 'ECHEANCE_PROCHE').length,
      accords,
    };
  });

  /** Totaux par région (cartes du bas de la page). */
  protected readonly totaux = computed(() =>
    REGIONS.map((r) => ({
      region: r,
      libelle: r === 'SENEGAL' ? 'accords au Sénégal' : `accords · ${LIBELLES_REGION[r]}`,
      nombre: this.accordsFiltres().filter((a) => a.partenaire.region === r).length,
      couleur: COULEURS_REGION[r].statistique,
    })),
  );

  constructor() {
    inject(SitePublicService)
      .partenaires()
      .subscribe({ next: (p) => this.partenaires.set(p), error: () => this.erreur.set(true) });
    inject(AccordService)
      .lister({ page: 0, size: 2000 })
      .subscribe({ next: (r) => this.accords.set(r.elements), error: () => this.erreur.set(true) });
  }

  /** Clic sur une région : on sélectionne aussi la première ville de cette région, comme dans la maquette. */
  protected choisirRegion(region: Region | null): void {
    this.region.set(region);
    const premiere = this.villes().find((v) =>
      region === null ? v.region === 'SENEGAL' : v.region === region,
    );
    this.selection.set(premiere?.cle ?? null);
  }

  /** Lien « Ouvrir dans la recherche multicritère » avec les filtres de la page. */
  protected parametresRecherche(): Record<string, string | null> {
    const d = this.detail();
    return {
      q: d ? d.ville.pays : null,
      region: this.region(),
      type: this.type() || null,
      domaine: this.domaine() || null,
      statut: this.statut() === 'ECHEANCE_PROCHE' ? 'ECHEANCE_PROCHE' : null,
    };
  }

  protected exporter(): void {
    exporterCartePng(this.villes(), this.detail()?.ville.cle ?? null);
  }
}

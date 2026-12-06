import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, ParamMap, Router, RouterLink } from '@angular/router';
import { Accord } from '../../../core/models/entites';
import {
  DomaineCooperation,
  LIBELLES_DOMAINE,
  LIBELLES_REGION,
  LIBELLES_STATUT_ACCORD,
  LIBELLES_TYPE_ACCORD,
  Region,
  StatutAccord,
  TypeAccord,
} from '../../../core/models/enumerations';
import { ParametresRequete } from '../../../core/services/api-crud';
import { AccordService } from '../../../core/services/entites.service';
import { StatusBadgeComponent } from '../../../shared/status-badge/status-badge';
import { exporterCsv } from './export-csv';

/** Nombre d'accords par page. */
const TAILLE_PAGE = 20;

/** Filtres de la recherche (ils sont aussi écrits dans l'adresse de la page : ?q=...&type=...). */
interface Filtres {
  q: string;
  type: TypeAccord | '';
  region: Region | '';
  domaine: DomaineCooperation | '';
  depuis: string; // « Signé après le » (AAAA-MM-JJ)
  statut: StatutAccord | '';
  page: number;
  tri: string; // ex. « dateSignature,desc »
}

const FILTRES_VIDES: Filtres = {
  q: '',
  type: '',
  region: '',
  domaine: '',
  depuis: '',
  statut: '',
  page: 0,
  tri: 'dateSignature,desc',
};

/**
 * Recherche multicritère des accords (maquette 03).
 * Les filtres sont transmis au backend sous forme de critères JHipster
 * (recherche.contains, type.equals, region.equals, domaine.equals, dateSignature.greaterThan, statut.equals),
 * avec pagination (page, size) et tri (sort).
 */
@Component({
  selector: 'app-liste-accords',
  imports: [FormsModule, RouterLink, StatusBadgeComponent],
  templateUrl: './liste-accords.html',
  styleUrl: './liste-accords.scss',
  host: { class: 'page-admin' },
})
export class ListeAccordsComponent {
  private readonly accordService = inject(AccordService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  protected filtres: Filtres = { ...FILTRES_VIDES };
  protected readonly accords = signal<Accord[]>([]);
  protected readonly total = signal(0);
  protected readonly chargement = signal(true);
  protected readonly erreur = signal(false);
  protected readonly exportEnCours = signal(false);

  protected readonly libellesType = LIBELLES_TYPE_ACCORD;
  protected readonly types = Object.keys(LIBELLES_TYPE_ACCORD) as TypeAccord[];
  protected readonly regions = Object.keys(LIBELLES_REGION) as Region[];
  protected readonly libellesRegion = LIBELLES_REGION;
  protected readonly domaines = Object.keys(LIBELLES_DOMAINE) as DomaineCooperation[];
  protected readonly libellesDomaine = LIBELLES_DOMAINE;
  protected readonly statuts: { valeur: StatutAccord | ''; libelle: string }[] = [
    { valeur: '', libelle: 'Tous' },
    { valeur: 'ACTIF', libelle: LIBELLES_STATUT_ACCORD.ACTIF },
    { valeur: 'ECHEANCE_PROCHE', libelle: LIBELLES_STATUT_ACCORD.ECHEANCE_PROCHE },
    { valeur: 'EN_NEGOCIATION', libelle: LIBELLES_STATUT_ACCORD.EN_NEGOCIATION },
    { valeur: 'EXPIRE', libelle: LIBELLES_STATUT_ACCORD.EXPIRE },
  ];

  /** Colonnes triables : libellé affiché → propriété de tri du backend. */
  protected readonly colonnesTriables = {
    reference: 'reference',
    intitule: 'intitule',
    type: 'type',
    periode: 'dateSignature',
    statut: 'statut',
  };

  private minuteurSaisie?: ReturnType<typeof setTimeout>;

  constructor() {
    // L'adresse de la page est la « source de vérité » des filtres :
    // à chaque changement (saisie, lien de la recherche rapide, bouton Précédent...), on recharge.
    this.route.queryParamMap.pipe(takeUntilDestroyed(inject(DestroyRef))).subscribe((params) => {
      this.filtres = lireFiltres(params);
      this.charger();
    });
  }

  protected get nombrePages(): number {
    return Math.max(1, Math.ceil(this.total() / TAILLE_PAGE));
  }

  /** Appelé à chaque modification d'un filtre (le mot-clé attend 300 ms la fin de la frappe). */
  protected filtrer(attendre = false): void {
    clearTimeout(this.minuteurSaisie);
    const appliquer = () => this.appliquer({ ...this.filtres, page: 0 });
    if (attendre) {
      this.minuteurSaisie = setTimeout(appliquer, 300);
    } else {
      appliquer();
    }
  }

  protected choisirStatut(statut: StatutAccord | ''): void {
    this.appliquer({ ...this.filtres, statut, page: 0 });
  }

  protected reinitialiser(): void {
    this.appliquer({ ...FILTRES_VIDES });
  }

  protected allerPage(page: number): void {
    this.appliquer({ ...this.filtres, page });
  }

  /** Clic sur un en-tête de colonne : tri croissant, puis décroissant. */
  protected trier(propriete: string): void {
    const [actuelle, sens] = this.filtres.tri.split(',');
    const nouveauSens = actuelle === propriete && sens === 'asc' ? 'desc' : 'asc';
    this.appliquer({ ...this.filtres, tri: `${propriete},${nouveauSens}`, page: 0 });
  }

  /** Valeur de l'attribut aria-sort d'une colonne (accessibilité). */
  protected sensTri(propriete: string): 'ascending' | 'descending' | 'none' {
    const [actuelle, sens] = this.filtres.tri.split(',');
    if (actuelle !== propriete) return 'none';
    return sens === 'asc' ? 'ascending' : 'descending';
  }

  /** « 2024 – 2027 », ou « — » si l'accord n'a pas encore de dates. */
  protected periode(a: Accord): string {
    if (a.statut === 'EN_NEGOCIATION' && !a.dateFin) return '—';
    const debut = a.dateSignature?.substring(0, 4) ?? '…';
    const fin = a.dateFin?.substring(0, 4) ?? '…';
    return `${debut} – ${fin}`;
  }

  /** Export CSV de TOUS les résultats (pas seulement la page affichée). */
  protected exporter(): void {
    this.exportEnCours.set(true);
    this.accordService.lister({ ...versCriteres(this.filtres), page: 0, size: 2000 }).subscribe({
      next: (resultat) => {
        exporterCsv(resultat.elements);
        this.exportEnCours.set(false);
      },
      error: () => this.exportEnCours.set(false),
    });
  }

  private appliquer(filtres: Filtres): void {
    this.router.navigate([], {
      relativeTo: this.route,
      queryParams: versParametresUrl(filtres),
      replaceUrl: true,
    });
  }

  private charger(): void {
    this.chargement.set(true);
    this.erreur.set(false);
    this.accordService
      .lister({ ...versCriteres(this.filtres), page: this.filtres.page, size: TAILLE_PAGE })
      .subscribe({
        next: (resultat) => {
          this.accords.set(resultat.elements);
          this.total.set(resultat.total);
          this.chargement.set(false);
        },
        error: () => {
          this.erreur.set(true);
          this.chargement.set(false);
        },
      });
  }
}

/** Filtres → critères JHipster envoyés au backend. */
function versCriteres(f: Filtres): ParametresRequete {
  return {
    'recherche.contains': f.q.trim(),
    'type.equals': f.type,
    'region.equals': f.region,
    'domaine.equals': f.domaine,
    'dateSignature.greaterThan': f.depuis,
    'statut.equals': f.statut,
    sort: [f.tri, 'id,desc'],
  };
}

/** Filtres → paramètres de l'adresse (les valeurs vides sont retirées de l'adresse). */
function versParametresUrl(f: Filtres): Record<string, string | number | null> {
  return {
    q: f.q.trim() || null,
    type: f.type || null,
    region: f.region || null,
    domaine: f.domaine || null,
    depuis: f.depuis || null,
    statut: f.statut || null,
    page: f.page > 0 ? f.page : null,
    tri: f.tri !== FILTRES_VIDES.tri ? f.tri : null,
  };
}

function lireFiltres(p: ParamMap): Filtres {
  return {
    q: p.get('q') ?? '',
    type: (p.get('type') as TypeAccord) ?? '',
    region: (p.get('region') as Region) ?? '',
    domaine: (p.get('domaine') as DomaineCooperation) ?? '',
    depuis: p.get('depuis') ?? '',
    statut: (p.get('statut') as StatutAccord) ?? '',
    page: Number(p.get('page') ?? 0),
    tri: p.get('tri') ?? FILTRES_VIDES.tri,
  };
}

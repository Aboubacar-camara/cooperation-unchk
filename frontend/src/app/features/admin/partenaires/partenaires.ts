import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { DemandePartenariat, Partenaire } from '../../../core/models/entites';
import {
  LIBELLES_REGION,
  LIBELLES_TYPE_ORGANISME,
  Region,
  TypeOrganisme,
} from '../../../core/models/enumerations';
import { PAYS } from '../../../core/models/pays';
import { AccordService, PartenaireService } from '../../../core/services/entites.service';
import { DemandePartenariatService } from '../../../core/services/gestion.service';
import { messageErreurApi } from '../../../core/utils/erreurs';

/** Partenaire affiché dans le tableau, avec son nombre d'accords. */
interface LignePartenaire {
  partenaire: Partenaire;
  nbAccords: number;
}

/**
 * Écran « Partenaires » de l'espace gestionnaire :
 * - liste des partenaires (recherche, filtre par région) avec leur nombre d'accords ;
 * - ajout / modification d'un partenaire (dont ses coordonnées GPS pour la cartographie) ;
 * - suppression d'un partenaire sans accord (le backend refuse sinon) ;
 * - demandes reçues par le formulaire « Devenir partenaire » du site public.
 * Pas de maquette dédiée : l'écran reprend les composants des maquettes 03 et 04.
 */
@Component({
  selector: 'app-partenaires',
  imports: [FormsModule, ReactiveFormsModule, RouterLink, DatePipe],
  templateUrl: './partenaires.html',
  styleUrls: ['../gestion-commune.scss', './partenaires.scss'],
  host: { class: 'page-admin' },
})
export class PartenairesComponent {
  private readonly partenaireService = inject(PartenaireService);
  private readonly accordService = inject(AccordService);
  private readonly demandeService = inject(DemandePartenariatService);
  private readonly fb = inject(FormBuilder);

  protected readonly libellesRegion = LIBELLES_REGION;
  protected readonly libellesType = LIBELLES_TYPE_ORGANISME;
  protected readonly regions = Object.keys(LIBELLES_REGION) as Region[];
  protected readonly types = Object.keys(LIBELLES_TYPE_ORGANISME) as TypeOrganisme[];
  protected readonly pays = PAYS;

  // --- Liste ---
  protected readonly lignes = signal<LignePartenaire[]>([]);
  protected readonly chargement = signal(true);
  protected readonly erreurChargement = signal(false);
  protected readonly recherche = signal('');
  protected readonly region = signal<Region | ''>('');
  protected readonly message = signal<string | null>(null);

  /** Lignes filtrées par le mot-clé (nom, sigle, ville, pays) et la région. */
  protected readonly lignesFiltrees = computed(() => {
    const mot = normaliser(this.recherche());
    return this.lignes().filter(({ partenaire: p }) => {
      if (this.region() && p.region !== this.region()) return false;
      if (!mot) return true;
      return normaliser([p.nom, p.sigle, p.ville, p.pays].join(' ')).includes(mot);
    });
  });

  // --- Formulaire (ajout ou modification) ---
  protected readonly formulaireOuvert = signal(false);
  protected readonly idEnModification = signal<number | null>(null);
  protected readonly envoi = signal(false);
  protected readonly erreurFormulaire = signal<string | null>(null);

  protected readonly formulaire = this.fb.nonNullable.group({
    nom: ['', [Validators.required, Validators.maxLength(200)]],
    sigle: ['', Validators.maxLength(30)],
    typeOrganisme: ['UNIVERSITE' as TypeOrganisme, Validators.required],
    pays: ['', [Validators.required, Validators.maxLength(100)]],
    ville: ['', Validators.maxLength(100)],
    region: ['AFRIQUE' as Region, Validators.required],
    // Coordonnées GPS : texte vide = non renseignée
    latitude: [null as number | null, [Validators.min(-90), Validators.max(90)]],
    longitude: [null as number | null, [Validators.min(-180), Validators.max(180)]],
    siteWeb: ['', Validators.maxLength(255)],
    email: ['', [Validators.email, Validators.maxLength(150)]],
  });

  // --- Demandes de partenariat ---
  protected readonly demandes = signal<DemandePartenariat[]>([]);
  protected readonly afficherTraitees = signal(false);
  protected readonly demandesAffichees = computed(() =>
    this.afficherTraitees() ? this.demandes() : this.demandes().filter((d) => !d.traitee),
  );
  protected readonly nbATraiter = computed(() => this.demandes().filter((d) => !d.traitee).length);

  constructor() {
    this.charger();
    this.demandeService.lister().subscribe({ next: (d) => this.demandes.set(d) });
  }

  /**
   * Charge les partenaires et compte leurs accords.
   * Le Service de la Coopération a quelques dizaines de partenaires : on charge tout en une fois
   * et on filtre dans le navigateur (plus simple qu'une pagination côté serveur).
   */
  private charger(): void {
    this.chargement.set(true);
    forkJoin({
      partenaires: this.partenaireService.lister({ size: 1000, sort: 'nom,asc' }),
      accords: this.accordService.lister({ size: 2000 }),
    }).subscribe({
      next: ({ partenaires, accords }) => {
        const nbParPartenaire = new Map<number, number>();
        for (const a of accords.elements) {
          nbParPartenaire.set(a.partenaire.id, (nbParPartenaire.get(a.partenaire.id) ?? 0) + 1);
        }
        this.lignes.set(
          partenaires.elements.map((p) => ({
            partenaire: p,
            nbAccords: nbParPartenaire.get(p.id!) ?? 0,
          })),
        );
        this.erreurChargement.set(false);
        this.chargement.set(false);
      },
      error: () => {
        this.erreurChargement.set(true);
        this.chargement.set(false);
      },
    });
  }

  /** Vrai si le partenaire a ses coordonnées GPS (il apparaît alors sur la cartographie). */
  protected surLaCarte(p: Partenaire): boolean {
    return p.latitude != null && p.longitude != null;
  }

  protected nouveau(): void {
    this.idEnModification.set(null);
    this.formulaire.reset();
    this.ouvrirFormulaire();
  }

  protected modifier(p: Partenaire): void {
    this.idEnModification.set(p.id ?? null);
    this.formulaire.reset({
      nom: p.nom,
      sigle: p.sigle ?? '',
      typeOrganisme: p.typeOrganisme,
      pays: p.pays,
      ville: p.ville ?? '',
      region: p.region,
      latitude: p.latitude ?? null,
      longitude: p.longitude ?? null,
      siteWeb: p.siteWeb ?? '',
      email: p.email ?? '',
    });
    this.ouvrirFormulaire();
  }

  private ouvrirFormulaire(): void {
    this.erreurFormulaire.set(null);
    this.message.set(null);
    this.formulaireOuvert.set(true);
    // Remonte en haut de la page, où se trouve le formulaire
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  protected fermer(): void {
    this.formulaireOuvert.set(false);
  }

  /** Quand le pays saisi fait partie de la liste connue, sa région est remplie automatiquement. */
  protected paysChoisi(): void {
    const trouve = PAYS.find((p) => p.nom === this.formulaire.controls.pays.value);
    if (trouve) this.formulaire.controls.region.setValue(trouve.region);
  }

  protected enregistrer(): void {
    if (this.formulaire.invalid) {
      this.formulaire.markAllAsTouched();
      this.erreurFormulaire.set(
        'Le formulaire contient des erreurs : vérifiez les champs signalés.',
      );
      return;
    }
    const v = this.formulaire.getRawValue();
    const partenaire: Partenaire = {
      id: this.idEnModification() ?? undefined,
      nom: v.nom.trim(),
      sigle: v.sigle.trim() || null,
      typeOrganisme: v.typeOrganisme,
      pays: v.pays.trim(),
      ville: v.ville.trim() || null,
      region: v.region,
      latitude: nombreOuNull(v.latitude),
      longitude: nombreOuNull(v.longitude),
      siteWeb: v.siteWeb.trim() || null,
      email: v.email.trim() || null,
    };
    const requete = partenaire.id
      ? this.partenaireService.modifier(partenaire)
      : this.partenaireService.creer(partenaire);

    this.envoi.set(true);
    requete.subscribe({
      next: (enregistre) => {
        this.envoi.set(false);
        this.formulaireOuvert.set(false);
        this.message.set(
          partenaire.id
            ? `« ${enregistre.nom} » a été modifié.`
            : `« ${enregistre.nom} » a été ajouté.`,
        );
        this.charger();
      },
      error: (erreur: HttpErrorResponse) => {
        this.envoi.set(false);
        this.erreurFormulaire.set(
          messageErreurApi(erreur, "Le partenaire n'a pas pu être enregistré. Réessayez."),
        );
      },
    });
  }

  protected supprimer(ligne: LignePartenaire): void {
    const p = ligne.partenaire;
    if (!confirm(`Supprimer définitivement le partenaire « ${p.nom} » ?`)) return;
    this.partenaireService.supprimer(p.id!).subscribe({
      next: () => {
        this.message.set(`« ${p.nom} » a été supprimé.`);
        this.charger();
      },
      error: (erreur: HttpErrorResponse) =>
        this.message.set(messageErreurApi(erreur, "Le partenaire n'a pas pu être supprimé.")),
    });
  }

  /** Coche ou décoche « traitée » pour une demande de partenariat. */
  protected basculerTraitee(demande: DemandePartenariat): void {
    this.demandeService.marquerTraitee(demande.id, !demande.traitee).subscribe({
      next: (modifiee) =>
        this.demandes.update((liste) => liste.map((d) => (d.id === modifiee.id ? modifiee : d))),
    });
  }
}

/** Minuscules sans accents, pour une recherche tolérante (« senegal » trouve « Sénégal »). */
function normaliser(texte: string): string {
  return texte.normalize('NFD').replace(/[̀-ͯ]/g, '').toLowerCase().trim();
}

/** Un champ numérique vide renvoie null ou une chaîne vide selon le navigateur : on uniformise. */
function nombreOuNull(valeur: number | string | null): number | null {
  if (valeur === null || valeur === '') return null;
  const nombre = Number(valeur);
  return Number.isFinite(nombre) ? nombre : null;
}

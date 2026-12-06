import { DatePipe } from '@angular/common';
import { Component, DestroyRef, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Activite, MembreComite } from '../../../core/models/entites';
import {
  LIBELLES_DOMAINE,
  LIBELLES_RECONDUCTION,
  LIBELLES_ROLE_COMITE,
  LIBELLES_STATUT_ACTIVITE,
  LIBELLES_TYPE_ACCORD,
  StatutActivite,
} from '../../../core/models/enumerations';
import { DocumentResume, FicheAccord } from '../../../core/models/fiche-accord';
import { ActiviteService, DocumentAccordService } from '../../../core/services/entites.service';
import { FicheAccordService } from '../../../core/services/fiche-accord.service';
import { SitePublicService } from '../../../core/services/site-public.service';
import {
  extensionFichier,
  lireEnBase64,
  ouvrirBlob,
  tailleLisible,
} from '../../../core/utils/fichiers';
import { StatusBadgeComponent } from '../../../shared/status-badge/status-badge';
import { verifierScan } from '../formulaire-accord/regles-formulaire';

type FiltreActivites = 'TOUTES' | 'PROGRAMMEE' | 'REALISEE';

/**
 * Fiche détaillée d'un accord (maquette 04) : informations générales, activités,
 * version scannée, comité de suivi et avenants.
 */
@Component({
  selector: 'app-fiche-accord',
  imports: [DatePipe, RouterLink, ReactiveFormsModule, StatusBadgeComponent],
  templateUrl: './fiche-accord.html',
  styleUrl: './fiche-accord.scss',
  host: { class: 'page-admin' },
})
export class FicheAccordComponent {
  private readonly ficheService = inject(FicheAccordService);
  private readonly activiteService = inject(ActiviteService);
  private readonly documentService = inject(DocumentAccordService);

  protected readonly fiche = signal<FicheAccord | null>(null);
  protected readonly erreur = signal<string | null>(null);
  protected readonly message = signal<string | null>(null);

  protected readonly libellesType = LIBELLES_TYPE_ACCORD;
  protected readonly libellesDomaine = LIBELLES_DOMAINE;
  protected readonly libellesReconduction = LIBELLES_RECONDUCTION;
  protected readonly libellesStatutActivite = LIBELLES_STATUT_ACTIVITE;

  // --- Activités ---
  protected readonly filtreActivites = signal<FiltreActivites>('TOUTES');
  protected readonly ongletsActivites: { valeur: FiltreActivites; libelle: string }[] = [
    { valeur: 'TOUTES', libelle: 'Toutes' },
    { valeur: 'PROGRAMMEE', libelle: 'Programmées' },
    { valeur: 'REALISEE', libelle: 'Réalisées' },
  ];
  protected readonly activitesAffichees = computed(() => {
    const filtre = this.filtreActivites();
    return (this.fiche()?.activites ?? []).filter(
      (a) => filtre === 'TOUTES' || a.statut === filtre,
    );
  });
  protected readonly formulaireActiviteOuvert = signal(false);
  protected readonly formulaireActivite = inject(FormBuilder).nonNullable.group({
    titre: ['', [Validators.required, Validators.maxLength(255)]],
    datePrevue: ['', Validators.required],
    statut: ['PROGRAMMEE' as StatutActivite, Validators.required],
    lieu: ['', Validators.maxLength(150)],
    description: [''],
  });

  // --- Version scannée ---
  protected readonly versionSignee = computed(
    () => this.fiche()?.documents.find((d) => d.typeDocument === 'VERSION_SIGNEE') ?? null,
  );
  protected readonly autresDocuments = computed(
    () => this.fiche()?.documents.filter((d) => d.typeDocument !== 'VERSION_SIGNEE') ?? [],
  );
  protected readonly envoiScan = signal(false);

  /** Lien de téléchargement du modèle d'avenant publié (site public). */
  protected readonly urlModeleAvenant = signal<string | null>(null);

  protected readonly tailleLisible = tailleLisible;
  protected readonly extensionFichier = extensionFichier;

  constructor() {
    // L'identifiant vient de l'adresse /admin/accords/:id ; on recharge si on passe d'un accord à un autre (avenants)
    inject(ActivatedRoute)
      .paramMap.pipe(takeUntilDestroyed(inject(DestroyRef)))
      .subscribe((params) => this.charger(Number(params.get('id'))));

    const sitePublic = inject(SitePublicService);
    sitePublic.modeles().subscribe((modeles) => {
      const modele = modeles.find((m) => m.type === 'MODELE_AVENANT');
      this.urlModeleAvenant.set(modele ? sitePublic.urlTelechargementModele(modele.id) : null);
    });
  }

  /** « Échéance proche · 39 jours » ; rien pour les autres statuts. */
  protected complementStatut(f: FicheAccord): string | null {
    if (f.accord.statut !== 'ECHEANCE_PROCHE' || f.joursRestants === null) return null;
    return f.joursRestants <= 1 ? `${f.joursRestants} jour` : `${f.joursRestants} jours`;
  }

  /** « Lyon, France » */
  protected lieuPartenaire(f: FicheAccord): string {
    return [f.partenaire.ville, f.partenaire.pays].filter(Boolean).join(', ');
  }

  /** « Visioconférence · bilan des mobilités 2026 » */
  protected detailActivite(a: Activite): string {
    return [a.lieu, a.description].filter((texte) => !!texte).join(' · ');
  }

  protected initiales(nom: string): string {
    return nom
      .replace(/[[\]]/g, '')
      .split(' ')
      .filter((m) => m.length > 0)
      .slice(0, 2)
      .map((m) => m[0].toUpperCase())
      .join('');
  }

  /** « Président(e) du comité · UNCHK », « Membre · Université Lumière Atlantique » */
  protected roleMembre(m: MembreComite, f: FicheAccord): string {
    const role = m.role === 'PRESIDENT' ? 'Président(e) du comité' : LIBELLES_ROLE_COMITE[m.role];
    const etablissement = m.etablissement === 'UNCHK' ? 'UNCHK' : f.partenaire.nom;
    return `${role} · ${etablissement}`;
  }

  // --- Activités ---

  protected ajouterActivite(): void {
    const f = this.fiche();
    if (!f || this.formulaireActivite.invalid) {
      this.formulaireActivite.markAllAsTouched();
      return;
    }
    const valeurs = this.formulaireActivite.getRawValue();
    this.activiteService
      .creer({
        titre: valeurs.titre.trim(),
        datePrevue: valeurs.datePrevue,
        dateRealisation: valeurs.statut === 'REALISEE' ? valeurs.datePrevue : null,
        statut: valeurs.statut,
        lieu: valeurs.lieu.trim() || null,
        description: valeurs.description.trim() || null,
        accord: { id: f.accord.id! },
      })
      .subscribe({
        next: () => {
          this.formulaireActivite.reset();
          this.formulaireActiviteOuvert.set(false);
          this.afficherMessage("L'activité a été ajoutée.");
          this.charger(f.accord.id!);
        },
        error: () => this.erreur.set("L'activité n'a pas pu être enregistrée."),
      });
  }

  // --- Documents ---

  protected consulter(document: DocumentResume): void {
    this.ficheService.document(document.id).subscribe({
      next: (blob) => ouvrirBlob(blob),
      error: () => this.erreur.set("Le document n'a pas pu être ouvert."),
    });
  }

  /** « Remplacer » (ou « Déposer ») : envoie le nouveau fichier choisi. */
  protected async remplacerScan(evenement: Event): Promise<void> {
    const champ = evenement.target as HTMLInputElement;
    const fichier = champ.files?.[0];
    champ.value = '';
    const f = this.fiche();
    if (!fichier || !f) return;

    const probleme = verifierScan(fichier);
    if (probleme) {
      this.erreur.set(probleme);
      return;
    }

    this.envoiScan.set(true);
    const document = {
      nomFichier: fichier.name,
      typeDocument: 'VERSION_SIGNEE' as const,
      fichier: await lireEnBase64(fichier),
      fichierContentType: fichier.type,
      accord: { id: f.accord.id! },
    };
    const existant = this.versionSignee();
    const requete = existant
      ? this.documentService.modifier({ ...document, id: existant.id })
      : this.documentService.creer(document);
    requete.subscribe({
      next: () => {
        this.envoiScan.set(false);
        this.afficherMessage('La version scannée a été enregistrée.');
        this.charger(f.accord.id!);
      },
      error: () => {
        this.envoiScan.set(false);
        this.erreur.set("La version scannée n'a pas pu être enregistrée.");
      },
    });
  }

  private charger(id: number): void {
    this.erreur.set(null);
    this.ficheService.fiche(id).subscribe({
      next: (fiche) => this.fiche.set(fiche),
      error: () => this.erreur.set("Cet accord n'existe pas ou ne peut pas être chargé."),
    });
  }

  private afficherMessage(texte: string): void {
    this.message.set(texte);
    setTimeout(() => this.message.set(null), 4000);
  }
}

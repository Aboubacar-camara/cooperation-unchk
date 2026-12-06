import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormArray, FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Accord, Partenaire } from '../../../core/models/entites';
import {
  DomaineCooperation,
  Etablissement,
  LIBELLES_DOMAINE,
  LIBELLES_RECONDUCTION,
  LIBELLES_TYPE_ACCORD,
  LIBELLES_TYPE_ORGANISME,
  Reconduction,
  RoleComite,
  TypeAccord,
  TypeOrganisme,
} from '../../../core/models/enumerations';
import { FicheAccord, FormulaireAccord, FichierEnvoye } from '../../../core/models/fiche-accord';
import { PAYS } from '../../../core/models/pays';
import { AccordService, PartenaireService } from '../../../core/services/entites.service';
import { FicheAccordService } from '../../../core/services/fiche-accord.service';
import { SitePublicService } from '../../../core/services/site-public.service';
import { lireEnBase64, tailleLisible } from '../../../core/utils/fichiers';
import {
  auMoinsUnPresident,
  avenantAvecParent,
  dateFinApresSignature,
  partenaireRenseigne,
  verifierScan,
} from './regles-formulaire';

/** Lien vers un modèle officiel (colonne d'aide). */
interface LienModele {
  titre: string;
  url: string;
}

/**
 * Formulaire de création et de modification d'un accord (maquette 05).
 * Formulaire réactif en 6 sections ; le comité de suivi est un FormArray (nombre de membres variable).
 * Tout est envoyé en une seule requête : le backend enregistre partenaire, accord, scan et comité
 * dans une même transaction (FicheAccordService.enregistrer).
 */
@Component({
  selector: 'app-formulaire-accord',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './formulaire-accord.html',
  styleUrl: './formulaire-accord.scss',
  host: { class: 'page-admin' },
})
export class FormulaireAccordComponent {
  private readonly fb = inject(FormBuilder).nonNullable;
  private readonly ficheService = inject(FicheAccordService);
  private readonly router = inject(Router);
  private readonly sitePublic = inject(SitePublicService);

  /** Identifiant de l'accord modifié (null pour un nouvel accord). */
  protected readonly idAccord: number | null;

  protected readonly libellesType = LIBELLES_TYPE_ACCORD;
  protected readonly types: TypeAccord[] = [
    'CONVENTION_SPECIFIQUE',
    'ACCORD_CADRE',
    'MEMORANDUM',
    'AVENANT',
  ];
  protected readonly domaines = Object.keys(LIBELLES_DOMAINE) as DomaineCooperation[];
  protected readonly libellesDomaine = LIBELLES_DOMAINE;
  protected readonly typesOrganisme = Object.keys(LIBELLES_TYPE_ORGANISME) as TypeOrganisme[];
  protected readonly libellesTypeOrganisme = LIBELLES_TYPE_ORGANISME;
  protected readonly reconductions = Object.keys(LIBELLES_RECONDUCTION) as Reconduction[];
  protected readonly libellesReconduction = LIBELLES_RECONDUCTION;
  protected readonly pays = PAYS;
  protected readonly roles: { valeur: RoleComite; libelle: string }[] = [
    { valeur: 'PRESIDENT', libelle: 'Président' },
    { valeur: 'CO_PRESIDENT', libelle: 'Co-président' },
    { valeur: 'SECRETAIRE', libelle: 'Secrétaire' },
    { valeur: 'MEMBRE', libelle: 'Membre' },
  ];

  // --- Le formulaire réactif, découpé comme les sections de la maquette ---
  protected readonly formulaire = this.fb.group({
    identification: this.fb.group(
      {
        intitule: ['', [Validators.required, Validators.maxLength(255)]],
        type: ['CONVENTION_SPECIFIQUE' as TypeAccord, Validators.required],
        accordParentId: [null as number | null],
        domaine: ['MOBILITE' as DomaineCooperation, Validators.required],
        reference: [{ value: '', disabled: true }],
        objet: [''],
      },
      { validators: avenantAvecParent },
    ),
    partenaire: this.fb.group(
      {
        recherche: [''], // texte saisi dans « Partenaire existant »
        partenaireId: [null as number | null],
        nom: ['', Validators.maxLength(200)],
        typeOrganisme: ['UNIVERSITE' as TypeOrganisme],
        pays: [''],
        ville: ['', Validators.maxLength(100)],
      },
      { validators: partenaireRenseigne },
    ),
    dates: this.fb.group(
      {
        dateSignature: ['', Validators.required],
        dateEntreeVigueur: [''],
        dateFin: [''],
        reconduction: ['AUCUNE' as Reconduction],
      },
      { validators: dateFinApresSignature },
    ),
    membres: this.fb.array(
      [this.creerMembre('PRESIDENT', 'UNCHK'), this.creerMembre('CO_PRESIDENT', 'PARTENAIRE')],
      {
        validators: auMoinsUnPresident,
      },
    ),
    visiblePublic: [true],
  });

  /** Partenaires existants (pour la recherche) et accords pouvant être « parent » (tous sauf les avenants). */
  protected readonly partenaires = signal<Partenaire[]>([]);
  protected readonly accordsParents = signal<Accord[]>([]);

  /** Version scannée choisie (envoyée en base64) et son libellé. */
  protected readonly scan = signal<FichierEnvoye | null>(null);
  protected readonly descriptionScan = signal<string | null>(null);
  protected readonly erreurScan = signal<string | null>(null);

  protected readonly envoi = signal(false);
  protected readonly erreurServeur = signal<string | null>(null);
  protected readonly modeles = signal<LienModele[]>([]);

  /** Texte d'aide de la case « Publication », comme dans la maquette. */
  private readonly visiblePublic = toSignal(this.formulaire.controls.visiblePublic.valueChanges, {
    initialValue: true,
  });
  protected readonly notePublication = computed(() =>
    this.visiblePublic()
      ? 'Intitulé, partenaire, pays et période seront visibles par le public. Le PDF reste interne.'
      : "L'accord restera visible uniquement par les gestionnaires.",
  );

  constructor() {
    const route = inject(ActivatedRoute).snapshot;
    this.idAccord = route.paramMap.has('id') ? Number(route.paramMap.get('id')) : null;

    inject(PartenaireService)
      .lister({ page: 0, size: 1000, sort: 'nom,asc' })
      .subscribe((r) => this.partenaires.set(r.elements));
    inject(AccordService)
      .lister({ 'type.notEquals': 'AVENANT', page: 0, size: 1000, sort: 'reference,asc' })
      .subscribe((r) => this.accordsParents.set(r.elements.filter((a) => a.id !== this.idAccord)));
    this.chargerModeles();

    if (this.idAccord) {
      this.ficheService.fiche(this.idAccord).subscribe({
        next: (fiche) => this.preremplir(fiche),
        error: () => this.erreurServeur.set("Cet accord n'existe pas ou ne peut pas être chargé."),
      });
    } else {
      this.ficheService
        .prochaineReference()
        .subscribe((ref) =>
          this.formulaire.controls.identification.controls.reference.setValue(ref),
        );
      // « Ajouter un avenant » depuis une fiche : /admin/nouvel-accord?parent=12
      const parent = route.queryParamMap.get('parent');
      if (parent) {
        this.formulaire.controls.identification.patchValue({
          type: 'AVENANT',
          accordParentId: Number(parent),
        });
      }
    }
  }

  protected get identification() {
    return this.formulaire.controls.identification;
  }
  protected get partenaire() {
    return this.formulaire.controls.partenaire;
  }
  protected get dates() {
    return this.formulaire.controls.dates;
  }
  protected get membres(): FormArray {
    return this.formulaire.controls.membres;
  }

  /** Libellé d'un accord parent : « AC-2021-003 · Accord-cadre ». */
  protected libelleParent(a: Accord): string {
    return `${a.reference} · ${LIBELLES_TYPE_ACCORD[a.type]}`;
  }

  /** Libellé d'un partenaire dans la liste de suggestions : « Université X (France) ». */
  protected libellePartenaire(p: Partenaire): string {
    return `${p.nom} (${p.pays})`;
  }

  /**
   * Saisie dans « Partenaire existant » : si le texte correspond exactement à une suggestion
   * de la liste, on retient ce partenaire ; sinon aucun partenaire existant n'est choisi.
   */
  protected rechercherPartenaire(): void {
    const texte = this.partenaire.controls.recherche.value;
    const trouve = this.partenaires().find((p) => this.libellePartenaire(p) === texte);
    this.partenaire.controls.partenaireId.setValue(trouve?.id ?? null);
  }

  // --- Comité de suivi (FormArray) ---

  protected ajouterMembre(): void {
    this.membres.push(this.creerMembre('MEMBRE', 'UNCHK'));
  }

  protected retirerMembre(index: number): void {
    this.membres.removeAt(index);
  }

  private creerMembre(
    role: RoleComite,
    etablissement: Etablissement,
    nomComplet = '',
    id: number | null = null,
  ) {
    return this.fb.group({
      id: [id],
      nomComplet: [nomComplet, Validators.maxLength(150)],
      role: [role],
      etablissement: [etablissement],
    });
  }

  // --- Version scannée ---

  protected async choisirScan(evenement: Event): Promise<void> {
    const champ = evenement.target as HTMLInputElement;
    const fichier = champ.files?.[0];
    if (!fichier) return;
    const probleme = verifierScan(fichier);
    if (probleme) {
      this.erreurScan.set(probleme);
      champ.value = '';
      return;
    }
    this.erreurScan.set(null);
    this.scan.set({
      nomFichier: fichier.name,
      fichier: await lireEnBase64(fichier),
      fichierContentType: fichier.type,
    });
    this.descriptionScan.set(`${fichier.name} · ${tailleLisible(fichier.size)}`);
  }

  protected retirerScan(): void {
    this.scan.set(null);
    this.descriptionScan.set(null);
  }

  // --- Enregistrement ---

  /**
   * « Enregistrer l'accord » (brouillon = false) : toutes les règles s'appliquent, date de fin obligatoire.
   * « Enregistrer le brouillon » (brouillon = true) : l'accord reste « En négociation », la date de fin peut attendre.
   */
  protected enregistrer(brouillon: boolean): void {
    this.erreurServeur.set(null);
    const dateFin = this.dates.controls.dateFin;
    dateFin.setValidators(brouillon ? null : Validators.required);
    dateFin.updateValueAndValidity();

    if (this.formulaire.invalid) {
      this.formulaire.markAllAsTouched();
      this.erreurServeur.set('Le formulaire contient des erreurs : vérifiez les champs signalés.');
      return;
    }

    this.envoi.set(true);
    const requete = this.idAccord
      ? this.ficheService.modifier(this.idAccord, this.versFormulaire(brouillon))
      : this.ficheService.creer(this.versFormulaire(brouillon));
    requete.subscribe({
      next: (id) => this.router.navigate(['/admin/accords', id]),
      error: (erreur: HttpErrorResponse) => {
        this.envoi.set(false);
        this.erreurServeur.set(messageErreur(erreur));
      },
    });
  }

  /** Valeurs du formulaire → objet attendu par l'API (FormulaireAccordDTO). */
  private versFormulaire(brouillon: boolean): FormulaireAccord {
    const id = this.identification.getRawValue();
    const p = this.partenaire.getRawValue();
    const d = this.dates.getRawValue();
    const nouveauPartenaire: Partenaire | null = p.partenaireId
      ? null
      : {
          nom: p.nom.trim(),
          typeOrganisme: p.typeOrganisme,
          pays: p.pays,
          ville: p.ville.trim() || null,
          region: PAYS.find((x) => x.nom === p.pays)!.region,
        };

    return {
      accord: {
        id: this.idAccord ?? undefined,
        reference: id.reference,
        intitule: id.intitule.trim(),
        type: id.type,
        domaine: id.domaine,
        objet: id.objet.trim() || null,
        dateSignature: d.dateSignature,
        dateEntreeVigueur: d.dateEntreeVigueur || null,
        dateFin: d.dateFin || null,
        reconduction: d.reconduction,
        visiblePublic: this.formulaire.controls.visiblePublic.value,
        accordParent: id.accordParentId ? { id: id.accordParentId } : null,
        partenaire: p.partenaireId ? { id: p.partenaireId } : undefined,
      },
      nouveauPartenaire,
      scan: this.scan(),
      membres: this.membres
        .getRawValue()
        .filter((m: { nomComplet: string }) => m.nomComplet.trim()),
      brouillon,
    };
  }

  /** Mode modification : remplit le formulaire avec l'accord existant. */
  private preremplir(fiche: FicheAccord): void {
    const a = fiche.accord;
    this.identification.patchValue({
      intitule: a.intitule,
      type: a.type,
      accordParentId: a.accordParent?.id ?? null,
      domaine: a.domaine,
      reference: a.reference,
      objet: a.objet ?? '',
    });
    this.partenaire.patchValue({
      partenaireId: fiche.partenaire.id ?? null,
      recherche: this.libellePartenaire(fiche.partenaire),
    });
    this.dates.patchValue({
      dateSignature: a.dateSignature,
      dateEntreeVigueur: a.dateEntreeVigueur ?? '',
      dateFin: a.dateFin ?? '',
      reconduction: a.reconduction,
    });
    this.formulaire.controls.visiblePublic.setValue(a.visiblePublic);
    this.membres.clear();
    fiche.membres.forEach((m) =>
      this.membres.push(this.creerMembre(m.role, m.etablissement, m.nomComplet, m.id ?? null)),
    );
    if (fiche.membres.length === 0) this.ajouterMembre();
    const signee = fiche.documents.find((doc) => doc.typeDocument === 'VERSION_SIGNEE');
    if (signee)
      this.descriptionScan.set(
        `Version actuelle : ${signee.nomFichier} · ${tailleLisible(signee.taille)}`,
      );
  }

  private chargerModeles(): void {
    this.sitePublic
      .modeles()
      .subscribe((modeles) =>
        this.modeles.set(
          modeles
            .filter((m) => m.type === 'MODELE_ACCORD' || m.type === 'MODELE_AVENANT')
            .map((m) => ({
              titre: `${m.titre} (.${m.fichierContentType.includes('word') ? 'docx' : 'pdf'})`,
              url: this.sitePublic.urlTelechargementModele(m.id),
            })),
        ),
      );
  }
}

/** Message d'erreur lisible à partir de la réponse du backend (règles métier : erreur 400 avec un message en français). */
function messageErreur(erreur: HttpErrorResponse): string {
  if (erreur.status === 400 && erreur.error?.detail) return erreur.error.detail;
  if (erreur.status === 0) return 'Le serveur ne répond pas. Vérifiez que le backend est démarré.';
  return "L'accord n'a pas pu être enregistré. Réessayez ou contactez l'administrateur.";
}

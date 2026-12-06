import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Observable } from 'rxjs';
import { ModeleDocument } from '../../../core/models/entites';
import { LIBELLES_TYPE_MODELE, TypeModele } from '../../../core/models/enumerations';
import { ModeleDocumentService } from '../../../core/services/entites.service';
import { messageErreurApi } from '../../../core/utils/erreurs';
import {
  extensionFichier,
  lireEnBase64,
  ouvrirBlob,
  tailleLisible,
} from '../../../core/utils/fichiers';

/** Formats acceptés pour un modèle : PDF ou Word. */
export const FORMATS_MODELE = [
  'application/pdf',
  'application/msword',
  'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
];
/** Taille maximale d'un modèle : 10 Mo (comme la version scannée d'un accord). */
export const TAILLE_MAX_MODELE = 10 * 1024 * 1024;

/** Vérifie un fichier choisi ; renvoie le problème en français, ou null s'il est accepté. */
export function verifierFichierModele(fichier: { type: string; size: number }): string | null {
  if (!FORMATS_MODELE.includes(fichier.type))
    return 'Format non accepté : PDF, DOC ou DOCX uniquement.';
  if (fichier.size > TAILLE_MAX_MODELE) return 'Le fichier dépasse 10 Mo.';
  return null;
}

/** Fichier choisi dans le formulaire, déjà lu en base64. */
interface FichierChoisi {
  nom: string;
  contenu: string;
  contentType: string;
  taille: number;
}

/**
 * Écran « Modèles de documents » : modèles d'accord, d'avenant... proposés au téléchargement.
 * Un modèle « publié » apparaît dans la section « Documents à télécharger » du site public.
 */
@Component({
  selector: 'app-modeles-documents',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './modeles-documents.html',
  styleUrl: '../gestion-commune.scss',
  host: { class: 'page-admin' },
})
export class ModelesDocumentsComponent {
  private readonly modeleService = inject(ModeleDocumentService);
  private readonly fb = inject(FormBuilder);

  protected readonly libellesType = LIBELLES_TYPE_MODELE;
  protected readonly types = Object.keys(LIBELLES_TYPE_MODELE) as TypeModele[];
  protected readonly extensionFichier = extensionFichier;

  protected readonly modeles = signal<ModeleDocument[]>([]);
  protected readonly chargement = signal(true);
  protected readonly erreurChargement = signal(false);
  protected readonly message = signal<string | null>(null);

  // --- Formulaire ---
  protected readonly formulaireOuvert = signal(false);
  /** Modèle en cours de modification (null = nouveau modèle). */
  protected readonly enModification = signal<ModeleDocument | null>(null);
  protected readonly fichier = signal<FichierChoisi | null>(null);
  protected readonly erreurFichier = signal<string | null>(null);
  protected readonly erreurFormulaire = signal<string | null>(null);
  protected readonly envoi = signal(false);

  protected readonly formulaire = this.fb.nonNullable.group({
    titre: ['', [Validators.required, Validators.maxLength(200)]],
    type: ['MODELE_ACCORD' as TypeModele, Validators.required],
    publie: [true],
  });

  constructor() {
    this.charger();
  }

  private charger(): void {
    this.chargement.set(true);
    this.modeleService.lister({ sort: 'titre,asc' }).subscribe({
      next: (page) => {
        this.modeles.set(page.elements);
        this.erreurChargement.set(false);
        this.chargement.set(false);
      },
      error: () => {
        this.erreurChargement.set(true);
        this.chargement.set(false);
      },
    });
  }

  /** Taille du fichier d'un modèle (le contenu base64 fait environ 4/3 de la taille réelle). */
  protected taille(m: ModeleDocument): string {
    return tailleLisible(Math.round((m.fichier.length * 3) / 4));
  }

  protected nouveau(): void {
    this.enModification.set(null);
    this.formulaire.reset({ titre: '', type: 'MODELE_ACCORD', publie: true });
    this.ouvrir();
  }

  protected modifier(m: ModeleDocument): void {
    this.enModification.set(m);
    this.formulaire.reset({ titre: m.titre, type: m.type, publie: m.publie });
    this.ouvrir();
  }

  private ouvrir(): void {
    this.fichier.set(null);
    this.erreurFichier.set(null);
    this.erreurFormulaire.set(null);
    this.message.set(null);
    this.formulaireOuvert.set(true);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  protected fermer(): void {
    this.formulaireOuvert.set(false);
  }

  /** Lecture du fichier choisi (vérification du format et de la taille avant l'envoi). */
  protected async choisirFichier(evenement: Event): Promise<void> {
    const champ = evenement.target as HTMLInputElement;
    const choisi = champ.files?.[0];
    if (!choisi) return;
    const probleme = verifierFichierModele(choisi);
    this.erreurFichier.set(probleme);
    if (probleme) {
      this.fichier.set(null);
      champ.value = '';
      return;
    }
    this.fichier.set({
      nom: choisi.name,
      contenu: await lireEnBase64(choisi),
      contentType: choisi.type,
      taille: choisi.size,
    });
  }

  protected enregistrer(): void {
    const existant = this.enModification();
    // Un nouveau modèle doit avoir un fichier ; en modification, on garde l'ancien si aucun n'est choisi
    if (!existant && !this.fichier()) {
      this.erreurFichier.set('Choisissez le fichier du modèle.');
    }
    if (this.formulaire.invalid || (!existant && !this.fichier())) {
      this.formulaire.markAllAsTouched();
      this.erreurFormulaire.set(
        'Le formulaire contient des erreurs : vérifiez les champs signalés.',
      );
      return;
    }
    const v = this.formulaire.getRawValue();
    const f = this.fichier();
    const modele: ModeleDocument = {
      id: existant?.id,
      titre: v.titre.trim(),
      type: v.type,
      publie: v.publie,
      fichier: f ? f.contenu : existant!.fichier,
      fichierContentType: f ? f.contentType : existant!.fichierContentType,
    };
    this.envoyer(
      modele.id ? this.modeleService.modifier(modele) : this.modeleService.creer(modele),
      modele.id ? `« ${modele.titre} » a été modifié.` : `« ${modele.titre} » a été ajouté.`,
      true,
    );
  }

  /** Publie ou retire un modèle du site public en un clic. */
  protected basculerPublication(m: ModeleDocument): void {
    const modifie = { ...m, publie: !m.publie };
    this.envoyer(
      this.modeleService.modifier(modifie),
      modifie.publie
        ? `« ${m.titre} » est maintenant proposé sur le site public.`
        : `« ${m.titre} » n'est plus proposé sur le site public.`,
      false,
    );
  }

  protected supprimer(m: ModeleDocument): void {
    if (!confirm(`Supprimer définitivement le modèle « ${m.titre} » ?`)) return;
    this.envoyer(this.modeleService.supprimer(m.id!), `« ${m.titre} » a été supprimé.`, false);
  }

  /** Télécharge le fichier du modèle (contenu base64 déjà présent dans la liste). */
  protected telecharger(m: ModeleDocument): void {
    const octets = Uint8Array.from(atob(m.fichier), (c) => c.charCodeAt(0));
    const extension = extensionFichier(m.fichierContentType).toLowerCase();
    ouvrirBlob(new Blob([octets], { type: m.fichierContentType }), `${m.titre}.${extension}`);
  }

  /** Envoie une requête puis recharge la liste et affiche un message. */
  private envoyer(
    requete: Observable<unknown>,
    messageSucces: string,
    depuisFormulaire: boolean,
  ): void {
    this.envoi.set(true);
    requete.subscribe({
      next: () => {
        this.envoi.set(false);
        if (depuisFormulaire) this.formulaireOuvert.set(false);
        this.message.set(messageSucces);
        this.charger();
      },
      error: (erreur: HttpErrorResponse) => {
        this.envoi.set(false);
        const texte = messageErreurApi(erreur, "L'opération n'a pas pu être effectuée. Réessayez.");
        if (depuisFormulaire) this.erreurFormulaire.set(texte);
        else this.message.set(texte);
      },
    });
  }
}

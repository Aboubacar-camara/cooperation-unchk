import { Component, computed, inject, input } from '@angular/core';
import { ModelePublic } from '../../../core/models/site-public';
import { SitePublicService } from '../../../core/services/site-public.service';
import { FormulairePartenariatComponent } from '../formulaire-partenariat/formulaire-partenariat';

/**
 * Section « Documents à télécharger » + formulaire « Devenir partenaire » (maquette 01).
 */
@Component({
  selector: 'app-section-documents',
  imports: [FormulairePartenariatComponent],
  templateUrl: './section-documents.html',
  styleUrl: './section-documents.scss',
})
export class SectionDocumentsComponent {
  private readonly sitePublic = inject(SitePublicService);

  readonly modeles = input<ModelePublic[]>([]);

  protected readonly documents = computed(() =>
    this.modeles().map((m) => ({
      id: m.id,
      titre: m.titre,
      url: this.sitePublic.urlTelechargementModele(m.id),
      description: `${m.type === 'LISTE_CONVENTIONS' ? 'Liste à jour' : 'Version officielle'} · ${tailleLisible(m.taille)}`,
      extension: extension(m.fichierContentType),
    })),
  );
}

/** « PDF », « DOCX »... d'après le type MIME du fichier. */
function extension(contentType: string): string {
  if (contentType === 'application/pdf') return 'PDF';
  if (contentType.includes('wordprocessingml')) return 'DOCX';
  if (contentType === 'application/msword') return 'DOC';
  return 'FICHIER';
}

/** 766 → « 1 Ko », 2 400 000 → « 2,3 Mo ». */
function tailleLisible(octets: number): string {
  if (octets < 1024 * 1024) return `${Math.max(1, Math.round(octets / 1024))} Ko`;
  return `${(octets / (1024 * 1024)).toFixed(1).replace('.', ',')} Mo`;
}

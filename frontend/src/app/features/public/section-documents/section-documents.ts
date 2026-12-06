import { Component, computed, inject, input } from '@angular/core';
import { ModelePublic } from '../../../core/models/site-public';
import { SitePublicService } from '../../../core/services/site-public.service';
import { extensionFichier, tailleLisible } from '../../../core/utils/fichiers';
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
      extension: extensionFichier(m.fichierContentType),
    })),
  );
}

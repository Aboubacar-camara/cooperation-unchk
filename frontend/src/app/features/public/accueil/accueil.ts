import { Component, inject, signal } from '@angular/core';
import {
  AccordPublic,
  ModelePublic,
  PartenairePublic,
  StatistiquesPubliques,
} from '../../../core/models/site-public';
import { SitePublicService } from '../../../core/services/site-public.service';
import { BandeauComponent, RecherchePublique } from '../bandeau/bandeau';
import { EnTetePublicComponent } from '../en-tete-public/en-tete-public';
import { PiedDePageComponent } from '../pied-de-page/pied-de-page';
import { SectionAccordsComponent } from '../section-accords/section-accords';
import { SectionCarteComponent } from '../section-carte/section-carte';
import { SectionDocumentsComponent } from '../section-documents/section-documents';
import { SectionPartenairesComponent } from '../section-partenaires/section-partenaires';

/**
 * Page d'accueil du site public (maquette 01).
 * Elle charge les données de l'API publique puis les transmet aux sections
 * (chaque section est un composant, dans l'ordre de la maquette).
 */
@Component({
  selector: 'app-accueil',
  imports: [
    EnTetePublicComponent,
    BandeauComponent,
    SectionPartenairesComponent,
    SectionCarteComponent,
    SectionAccordsComponent,
    SectionDocumentsComponent,
    PiedDePageComponent,
  ],
  templateUrl: './accueil.html',
})
export class AccueilComponent {
  private readonly sitePublic = inject(SitePublicService);

  protected readonly statistiques = signal<StatistiquesPubliques | null>(null);
  protected readonly partenaires = signal<PartenairePublic[]>([]);
  protected readonly accords = signal<AccordPublic[]>([]);
  protected readonly modeles = signal<ModelePublic[]>([]);
  protected readonly erreurChargement = signal(false);

  /** Recherche lancée depuis la bannière (null = pas de recherche). */
  protected readonly recherche = signal<RecherchePublique | null>(null);

  constructor() {
    // Quatre appels indépendants : si l'un échoue, le reste de la page s'affiche quand même
    const enCasDErreur = () => this.erreurChargement.set(true);
    this.sitePublic
      .statistiques()
      .subscribe({ next: (s) => this.statistiques.set(s), error: enCasDErreur });
    this.sitePublic
      .partenaires()
      .subscribe({ next: (p) => this.partenaires.set(p), error: enCasDErreur });
    this.sitePublic.accords().subscribe({ next: (a) => this.accords.set(a), error: enCasDErreur });
    this.sitePublic.modeles().subscribe({ next: (m) => this.modeles.set(m), error: enCasDErreur });
  }

  /** Affiche les résultats dans la section « Accords » et y fait défiler la page. */
  protected rechercher(criteres: RecherchePublique): void {
    const vide = criteres.texte === '' && criteres.type === '';
    this.recherche.set(vide ? null : criteres);
    document.getElementById('accords')?.scrollIntoView({ behavior: 'smooth', block: 'start' });
  }
}

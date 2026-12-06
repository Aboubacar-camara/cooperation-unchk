import { Component, computed, input, output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { LIBELLES_TYPE_ACCORD_COURT, TypeAccord } from '../../../core/models/enumerations';
import { StatistiquesPubliques } from '../../../core/models/site-public';

/** Critères saisis dans le formulaire de recherche de la bannière. */
export interface RecherchePublique {
  texte: string;
  type: TypeAccord | '';
}

/**
 * Bannière d'accueil (maquette 01) : titre, recherche d'accords, chiffres clés,
 * photo du bâtiment et carte flottante « Un réseau qui grandit ».
 */
@Component({
  selector: 'app-bandeau',
  imports: [FormsModule],
  templateUrl: './bandeau.html',
  styleUrl: './bandeau.scss',
})
export class BandeauComponent {
  readonly statistiques = input<StatistiquesPubliques | null>(null);

  /** Émis quand le visiteur lance une recherche. */
  readonly rechercher = output<RecherchePublique>();

  protected texte = '';
  protected type: TypeAccord | '' = '';

  /** Types proposés dans la liste (comme la maquette : pas d'avenant). */
  protected readonly types: { valeur: TypeAccord; libelle: string }[] = (
    ['ACCORD_CADRE', 'CONVENTION_SPECIFIQUE', 'MEMORANDUM'] as TypeAccord[]
  ).map((valeur) => ({ valeur, libelle: LIBELLES_TYPE_ACCORD_COURT[valeur] }));

  protected readonly annee = new Date().getFullYear();

  /** « 5 nouveaux accords en 2026 » / « 1 nouvel accord en 2026 ». */
  protected readonly texteCroissance = computed(() => {
    const n = this.statistiques()?.nbNouveauxAccordsAnnee ?? 0;
    return n === 1 ? `1 nouvel accord en ${this.annee}` : `${n} nouveaux accords en ${this.annee}`;
  });

  protected envoyer(): void {
    this.rechercher.emit({ texte: this.texte.trim(), type: this.type });
  }
}

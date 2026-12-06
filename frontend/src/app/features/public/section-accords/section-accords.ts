import { DatePipe } from '@angular/common';
import { Component, computed, input, output, signal } from '@angular/core';
import { LIBELLES_DOMAINE, LIBELLES_TYPE_ACCORD_COURT } from '../../../core/models/enumerations';
import { AccordPublic } from '../../../core/models/site-public';
import { RecherchePublique } from '../bandeau/bandeau';

/** Nombre d'accords affichés quand il n'y a pas de recherche (maquette : 3). */
const NB_ACCORDS_RECENTS = 3;

/**
 * Section « Accords récents » (maquette 01).
 * Sans recherche : les 3 derniers accords publiés. Avec une recherche (lancée depuis la bannière) :
 * tous les accords publiés qui correspondent aux critères.
 * « Voir la fiche publique » déplie, dans la carte, les informations publiques de l'accord.
 */
@Component({
  selector: 'app-section-accords',
  imports: [DatePipe],
  templateUrl: './section-accords.html',
  styleUrl: './section-accords.scss',
})
export class SectionAccordsComponent {
  readonly accords = input<AccordPublic[]>([]);
  readonly recherche = input<RecherchePublique | null>(null);

  /** Émis quand le visiteur efface la recherche. */
  readonly effacerRecherche = output<void>();

  /** Identifiant de l'accord dont la fiche publique est dépliée. */
  protected readonly ficheOuverte = signal<number | null>(null);

  protected readonly libellesType = LIBELLES_TYPE_ACCORD_COURT;

  protected readonly accordsAffiches = computed(() => {
    const recherche = this.recherche();
    if (!recherche) {
      return this.accords().slice(0, NB_ACCORDS_RECENTS);
    }
    const texte = normaliser(recherche.texte);
    return this.accords().filter(
      (a) =>
        (recherche.type === '' || a.type === recherche.type) &&
        (texte === '' ||
          normaliser(
            [
              a.reference,
              a.intitule,
              a.partenaireNom,
              a.partenairePays,
              a.partenaireVille ?? '',
              LIBELLES_DOMAINE[a.domaine],
            ].join(' '),
          ).includes(texte)),
    );
  });

  protected basculerFiche(id: number): void {
    this.ficheOuverte.set(this.ficheOuverte() === id ? null : id);
  }
}

/** Minuscules et sans accents, pour que « senegal » trouve « Sénégal ». */
function normaliser(texte: string): string {
  return texte.toLowerCase().normalize('NFD').replace(/[̀-ͯ]/g, '').trim();
}

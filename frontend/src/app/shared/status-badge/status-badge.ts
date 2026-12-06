import { Component, computed, input } from '@angular/core';
import { LIBELLES_STATUT_ACCORD, StatutAccord } from '../../core/models/enumerations';

/**
 * Pastille de statut d'un accord (DESIGN.md §4) :
 * Actif (vert), Échéance proche (orange), En négociation (bleu), Expiré (gris).
 * Utilisation : <app-status-badge [statut]="accord.statut" />
 */
@Component({
  selector: 'app-status-badge',
  template: `<span [class]="'pastille ' + statut().toLowerCase()">{{ libelle() }}</span>`,
  styles: `
    .pastille {
      display: inline-block;
      font-size: 12px;
      font-weight: 600;
      padding: 4px 10px;
      border-radius: 999px;
      white-space: nowrap;
    }
    .actif {
      background: var(--fond-vert);
      color: var(--vert-texte);
    }
    .echeance_proche {
      background: var(--fond-orange);
      color: var(--orange-texte);
    }
    .en_negociation {
      background: var(--fond-bleu);
      color: var(--bleu-fonce);
    }
    .expire {
      background: var(--fond-gris);
      color: var(--texte-3);
    }
  `,
})
export class StatusBadgeComponent {
  readonly statut = input.required<StatutAccord>();
  protected readonly libelle = computed(() => LIBELLES_STATUT_ACCORD[this.statut()]);
}

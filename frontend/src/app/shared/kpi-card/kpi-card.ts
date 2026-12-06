import { Component, input } from '@angular/core';

/**
 * Carte d'indicateur du tableau de bord (maquette 02) :
 * petit carré de couleur + libellé, grand chiffre, note explicative.
 * Utilisation : <app-kpi-card libelle="Accords actifs" [valeur]="48" note="sur 61 enregistrés" couleur="var(--bleu)" />
 */
@Component({
  selector: 'app-kpi-card',
  template: `
    <div class="libelle">
      <span class="puce" [style.background]="couleur()" aria-hidden="true"></span>{{ libelle() }}
    </div>
    <div class="valeur">{{ valeur() }}</div>
    <div class="note">{{ note() }}</div>
  `,
  styles: `
    :host {
      background: var(--blanc);
      border: 1px solid var(--bordure);
      border-radius: var(--rayon-carte);
      box-shadow: var(--ombre-carte);
      padding: 20px;
      display: flex;
      flex-direction: column;
      gap: 8px;
    }
    .libelle {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 13px;
      color: var(--texte-2);
      font-weight: 800;
      text-transform: uppercase;
      letter-spacing: 0.06em;
    }
    .puce {
      width: 10px;
      height: 10px;
      border-radius: 3px;
    }
    .valeur {
      font-family: var(--police-titre);
      font-size: 46px;
      line-height: 1;
      font-weight: 700;
      color: var(--marine);
    }
    .note {
      font-size: 13px;
      color: var(--texte-2);
    }
  `,
})
export class KpiCardComponent {
  readonly libelle = input.required<string>();
  readonly valeur = input.required<string | number>();
  readonly note = input('');
  readonly couleur = input('var(--bleu)');
}

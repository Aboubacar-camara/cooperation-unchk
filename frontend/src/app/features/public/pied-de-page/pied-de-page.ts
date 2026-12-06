import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

/**
 * Pied de page du site public (maquette 01).
 * Les informations de contact entre crochets sont à compléter par le Service de la Coopération.
 */
@Component({
  selector: 'app-pied-de-page',
  imports: [RouterLink],
  template: `
    <div class="barre" aria-hidden="true"><span></span><span></span><span></span></div>
    <div class="conteneur">
      <img
        src="assets/logo-unchk-horizontal-fond-sombre.png"
        alt="Université numérique Cheikh Hamidou Kane"
      />
      <div class="bloc">
        <div class="bloc-titre">Service de la Coopération</div>
        <div>[ADRESSE POSTALE]</div>
        <div>[E-MAIL] · [TÉLÉPHONE]</div>
      </div>
      <div class="bloc">
        <div class="bloc-titre">Liens utiles</div>
        <div><a routerLink="/" fragment="documents">Modèles d'accord</a></div>
        <div><a routerLink="/admin/tableau-de-bord">Espace gestionnaire</a></div>
      </div>
    </div>
    <div class="mention">Données fictives de démonstration</div>
  `,
  styles: `
    :host {
      display: block;
      background: var(--marine);
      color: var(--texte-menu);
    }
    .barre {
      display: flex;
      height: 5px;
    }
    .barre span {
      flex: 1;
    }
    .barre span:nth-child(1) {
      background: var(--bleu);
    }
    .barre span:nth-child(2) {
      background: var(--vert);
    }
    .barre span:nth-child(3) {
      background: var(--orange);
    }
    .conteneur {
      max-width: 1240px;
      margin: 0 auto;
      padding: 44px 24px;
      display: flex;
      flex-wrap: wrap;
      justify-content: space-between;
      gap: 32px;
      align-items: flex-start;
    }
    img {
      height: 60px;
      width: auto;
      display: block;
    }
    .bloc {
      font-size: 14px;
      line-height: 1.8;
    }
    .bloc-titre {
      color: var(--blanc);
      font-weight: 800;
    }
    a {
      color: var(--texte-menu);
    }
    .mention {
      border-top: 1px solid rgba(255, 255, 255, 0.12);
      text-align: center;
      padding: 14px;
      font-size: 13px;
    }
  `,
})
export class PiedDePageComponent {}

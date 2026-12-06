import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { SitePublicService } from '../../../core/services/site-public.service';
import { VilleCarte, WorldMapComponent } from '../../../shared/world-map/world-map';
import { villesDepuisPartenaires } from '../../../shared/world-map/villes';

/**
 * Page d'accueil du site public — VERSION PROVISOIRE (phase 2).
 * Elle vérifie seulement le branchement sur l'API publique et la carte animée ;
 * la page complète de la maquette 01 est réalisée en phase 3.
 */
@Component({
  selector: 'app-accueil',
  imports: [RouterLink, WorldMapComponent],
  template: `
    <header>
      <img src="assets/logo-unchk-horizontal.png" alt="Université numérique Cheikh Hamidou Kane" />
      <a routerLink="/connexion">Espace gestionnaire →</a>
    </header>
    <section class="carte-section">
      <div class="eyebrow">Cartographie des partenariats</div>
      <h1 class="titre">Depuis Dakar, un réseau ouvert sur le monde</h1>
      <div class="cadre"><app-world-map [villes]="villes()" [(selection)]="selection" /></div>
    </section>
  `,
  styles: `
    header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 18px 32px;
    }
    header img {
      height: 56px;
    }
    header a {
      font-weight: 800;
      text-decoration: none;
    }
    .carte-section {
      background: var(--marine-fonce);
      padding: 48px 32px;
      display: flex;
      flex-direction: column;
      gap: 16px;
    }
    .titre {
      color: var(--blanc);
      font-size: 40px;
    }
    .cadre {
      border-radius: 26px;
      background: #1d3b4b;
      border: 1px solid rgba(255, 255, 255, 0.08);
      overflow: hidden;
    }
    .eyebrow {
      color: var(--vert-clair);
    }
  `,
})
export class AccueilComponent {
  protected readonly villes = signal<VilleCarte[]>([]);
  protected readonly selection = signal<string | null>('Dakar|Sénégal');

  constructor() {
    inject(SitePublicService)
      .partenaires()
      .subscribe((partenaires) => this.villes.set(villesDepuisPartenaires(partenaires)));
  }
}

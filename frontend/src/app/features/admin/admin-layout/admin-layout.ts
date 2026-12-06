import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { SidebarComponent } from '../../../shared/sidebar/sidebar';

/**
 * Gabarit commun à tous les écrans de l'espace gestionnaire :
 * menu latéral à gauche, contenu de la page (<router-outlet>) à droite.
 * Comme dans les maquettes, seul le tableau de bord affiche l'en-tête (recherche rapide + utilisateur).
 */
@Component({
  selector: 'app-admin-layout',
  imports: [RouterOutlet, SidebarComponent],
  template: `
    <app-sidebar />
    <main>
      <router-outlet />
    </main>
  `,
  styles: `
    :host {
      display: flex;
      flex-wrap: wrap;
      min-height: 100vh;
      background: var(--fond);
    }
    main {
      flex: 999 1 560px;
      min-width: 0;
      display: flex;
      flex-direction: column;
    }
  `,
})
export class AdminLayoutComponent {}

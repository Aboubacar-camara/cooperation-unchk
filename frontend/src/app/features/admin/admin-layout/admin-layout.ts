import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { AdminHeaderComponent } from '../../../shared/admin-header/admin-header';
import { SidebarComponent } from '../../../shared/sidebar/sidebar';

/**
 * Gabarit commun à tous les écrans de l'espace gestionnaire :
 * menu latéral à gauche, en-tête puis contenu de la page (<router-outlet>) à droite.
 */
@Component({
  selector: 'app-admin-layout',
  imports: [RouterOutlet, SidebarComponent, AdminHeaderComponent],
  template: `
    <app-sidebar />
    <main>
      <app-admin-header />
      <div class="contenu">
        <router-outlet />
      </div>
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
    .contenu {
      padding: 32px;
      display: flex;
      flex-direction: column;
      gap: 24px;
      max-width: 1180px;
      width: 100%;
    }
  `,
})
export class AdminLayoutComponent {}

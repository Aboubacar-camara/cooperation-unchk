import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService, ROLE_ADMIN } from '../../core/auth/auth.service';

/**
 * Menu latéral de l'espace gestionnaire (DESIGN.md §4, maquettes 02 à 06) :
 * fond marine, logo pour fond sombre, barre tricolore, liens avec icônes.
 * L'entrée « Administration » n'est affichée qu'aux administrateurs (rôle ADMIN).
 */
@Component({
  selector: 'app-sidebar',
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './sidebar.html',
  styleUrl: './sidebar.scss',
})
export class SidebarComponent {
  protected readonly auth = inject(AuthService);

  /** Vrai si l'utilisateur connecté est administrateur. */
  protected estAdmin(): boolean {
    return this.auth.aLeRole(ROLE_ADMIN);
  }
}

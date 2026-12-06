import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';

/**
 * Menu latéral de l'espace gestionnaire (DESIGN.md §4, maquettes 02 à 06) :
 * fond marine, logo pour fond sombre, barre tricolore, liens avec icônes.
 * Les entrées « Partenaires », « Modèles de documents » et « Administration » ne sont pas
 * encore des liens (comme dans les maquettes) : écrans prévus dans une version ultérieure.
 */
@Component({
  selector: 'app-sidebar',
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './sidebar.html',
  styleUrl: './sidebar.scss',
})
export class SidebarComponent {
  protected readonly auth = inject(AuthService);
}

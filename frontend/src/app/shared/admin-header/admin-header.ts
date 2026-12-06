import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';

/**
 * En-tête de l'espace gestionnaire (maquette 02) :
 * recherche rapide, mention « Données fictives de démonstration », badge de l'utilisateur.
 * La recherche rapide ouvre la recherche multicritère avec le mot-clé saisi.
 */
@Component({
  selector: 'app-admin-header',
  imports: [FormsModule],
  templateUrl: './admin-header.html',
  styleUrl: './admin-header.scss',
})
export class AdminHeaderComponent {
  protected readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  protected motCle = '';

  protected rechercher(): void {
    this.router.navigate(['/admin/accords'], { queryParams: { q: this.motCle.trim() || null } });
  }
}

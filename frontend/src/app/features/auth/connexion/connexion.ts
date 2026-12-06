import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService, ROLE_ADMIN, ROLE_GESTIONNAIRE } from '../../../core/auth/auth.service';

/**
 * Écran de connexion à l'espace gestionnaire.
 * Formulaire réactif (Reactive Forms) : identifiant et mot de passe obligatoires.
 * Après la connexion, l'utilisateur revient sur la page demandée (paramètre « retour »)
 * ou arrive sur le tableau de bord.
 */
@Component({
  selector: 'app-connexion',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './connexion.html',
  styleUrl: './connexion.scss',
})
export class ConnexionComponent {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  protected readonly formulaire = inject(FormBuilder).nonNullable.group({
    identifiant: ['', Validators.required],
    motDePasse: ['', Validators.required],
    seSouvenir: [false],
  });

  protected readonly enCours = signal(false);
  protected readonly erreur = signal<string | null>(null);

  protected seConnecter(): void {
    if (this.formulaire.invalid) {
      this.formulaire.markAllAsTouched();
      return;
    }
    const { identifiant, motDePasse, seSouvenir } = this.formulaire.getRawValue();
    this.enCours.set(true);
    this.erreur.set(null);

    this.auth.connecter(identifiant, motDePasse, seSouvenir).subscribe({
      next: () => {
        this.enCours.set(false);
        if (!this.auth.aLeRole(ROLE_GESTIONNAIRE, ROLE_ADMIN)) {
          this.auth.effacerSession();
          this.erreur.set("Votre compte n'a pas accès à l'espace gestionnaire.");
          return;
        }
        const retour = this.route.snapshot.queryParamMap.get('retour') ?? '/admin/tableau-de-bord';
        this.router.navigateByUrl(retour);
      },
      error: (erreur: HttpErrorResponse) => {
        this.enCours.set(false);
        this.erreur.set(messageConnexion(erreur.status));
      },
    });
  }
}

/**
 * Message affiché selon le code de l'erreur :
 * 401 = mauvais identifiants ; 0 = aucune réponse (backend arrêté) ;
 * autre code (403, 500...) = le serveur répond mais refuse la demande.
 */
export function messageConnexion(statut: number): string {
  if (statut === 401) return 'Identifiant ou mot de passe incorrect.';
  if (statut === 0) return 'Le serveur ne répond pas. Vérifiez que le backend est démarré.';
  return `La connexion a été refusée par le serveur (erreur ${statut}). Réessayez ou contactez l'administrateur.`;
}

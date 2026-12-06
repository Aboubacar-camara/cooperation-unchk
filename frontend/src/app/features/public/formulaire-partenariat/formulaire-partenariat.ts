import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { SitePublicService } from '../../../core/services/site-public.service';

/**
 * Formulaire « Devenir partenaire » (maquette 01), envoyé à POST /api/public/demandes-partenariat.
 * Formulaire réactif : les trois champs sont obligatoires et l'e-mail doit être valide
 * (les mêmes règles sont vérifiées côté serveur).
 */
@Component({
  selector: 'app-formulaire-partenariat',
  imports: [ReactiveFormsModule],
  templateUrl: './formulaire-partenariat.html',
  styleUrl: './formulaire-partenariat.scss',
})
export class FormulairePartenariatComponent {
  private readonly sitePublic = inject(SitePublicService);

  protected readonly formulaire = inject(FormBuilder).nonNullable.group({
    etablissement: ['', [Validators.required, Validators.maxLength(200)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
    projet: ['', [Validators.required, Validators.maxLength(2000)]],
  });

  protected readonly etat = signal<'saisie' | 'envoi' | 'envoye' | 'erreur'>('saisie');

  protected envoyer(): void {
    if (this.formulaire.invalid) {
      this.formulaire.markAllAsTouched();
      return;
    }
    this.etat.set('envoi');
    this.sitePublic.envoyerDemande(this.formulaire.getRawValue()).subscribe({
      next: () => {
        this.etat.set('envoye');
        this.formulaire.reset();
      },
      error: () => this.etat.set('erreur'),
    });
  }

  /** Vrai si le champ a été touché et contient une erreur (pour afficher le message). */
  protected enErreur(champ: 'etablissement' | 'email' | 'projet'): boolean {
    const controle = this.formulaire.controls[champ];
    return controle.touched && controle.invalid;
  }
}

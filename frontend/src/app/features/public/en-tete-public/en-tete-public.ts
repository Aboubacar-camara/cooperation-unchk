import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

/**
 * Haut de page du site public (maquette 01) : barre utilitaire marine
 * puis en-tête blanc avec le logo, le menu (ancres de la page) et le bouton « Devenir partenaire ».
 */
@Component({
  selector: 'app-en-tete-public',
  imports: [RouterLink],
  templateUrl: './en-tete-public.html',
  styleUrl: './en-tete-public.scss',
})
export class EnTetePublicComponent {}

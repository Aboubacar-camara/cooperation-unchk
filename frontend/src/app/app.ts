import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';

/** Composant racine : affiche la page correspondant à l'adresse (voir app.routes.ts). */
@Component({
  selector: 'app-root',
  imports: [RouterOutlet],
  template: '<router-outlet />',
})
export class App {}

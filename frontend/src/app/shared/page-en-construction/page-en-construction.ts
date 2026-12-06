import { Component, inject } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';

/**
 * Page provisoire affichée pour les écrans qui seront réalisés dans les phases suivantes.
 * Le titre vient des « data » de la route (voir app.routes.ts).
 */
@Component({
  selector: 'app-page-en-construction',
  imports: [RouterLink],
  template: `
    <div class="fil-ariane">
      <a routerLink="/admin/tableau-de-bord">Tableau de bord</a> / {{ titre }}
    </div>
    <h1 class="titre-page">{{ titre }}</h1>
    <section class="carte">
      <p>Cet écran sera réalisé dans la phase {{ phase }} du projet.</p>
    </section>
  `,
  styles: `
    :host {
      display: flex;
      flex-direction: column;
      gap: 20px;
    }
    .titre-page {
      margin-top: -14px;
    }
  `,
})
export class PageEnConstructionComponent {
  private readonly route = inject(ActivatedRoute);
  protected readonly titre: string = this.route.snapshot.data['titre'] ?? '';
  protected readonly phase: number = this.route.snapshot.data['phase'] ?? 4;
}

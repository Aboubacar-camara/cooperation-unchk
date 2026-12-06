import { Routes } from '@angular/router';
import { authGuard } from './core/auth/auth.guard';
import { AdminLayoutComponent } from './features/admin/admin-layout/admin-layout';
import { CartographieComponent } from './features/admin/cartographie/cartographie';
import { FicheAccordComponent } from './features/admin/fiche-accord/fiche-accord';
import { FormulaireAccordComponent } from './features/admin/formulaire-accord/formulaire-accord';
import { ListeAccordsComponent } from './features/admin/liste-accords/liste-accords';
import { TableauDeBordComponent } from './features/admin/tableau-de-bord/tableau-de-bord';
import { ConnexionComponent } from './features/auth/connexion/connexion';
import { AccueilComponent } from './features/public/accueil/accueil';

/**
 * Routes de l'application :
 * - « / »           : site public (accessible à tous) ;
 * - « /connexion »  : connexion à l'espace gestionnaire ;
 * - « /admin/... »  : espace gestionnaire, protégé par authGuard (rôle GESTIONNAIRE ou ADMIN).
 */
export const routes: Routes = [
  { path: '', component: AccueilComponent, title: 'Coopération UNCHK – Accueil' },
  { path: 'connexion', component: ConnexionComponent, title: 'Connexion – Coopération UNCHK' },
  {
    path: 'admin',
    component: AdminLayoutComponent,
    canActivate: [authGuard],
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'tableau-de-bord' },
      {
        path: 'tableau-de-bord',
        component: TableauDeBordComponent,
        title: 'Tableau de bord – Coopération',
      },
      { path: 'accords', component: ListeAccordsComponent, title: 'Accords – Coopération' },
      { path: 'accords/:id', component: FicheAccordComponent, title: 'Fiche accord – Coopération' },
      {
        path: 'accords/:id/modifier',
        component: FormulaireAccordComponent,
        title: 'Modifier un accord – Coopération',
      },
      {
        path: 'nouvel-accord',
        component: FormulaireAccordComponent,
        title: 'Nouvel accord – Coopération',
      },
      {
        path: 'cartographie',
        component: CartographieComponent,
        title: 'Cartographie – Coopération',
      },
    ],
  },
  { path: '**', redirectTo: '' },
];

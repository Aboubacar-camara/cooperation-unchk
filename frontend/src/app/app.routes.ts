import { Routes } from '@angular/router';
import { authGuard } from './core/auth/auth.guard';
import { AdminLayoutComponent } from './features/admin/admin-layout/admin-layout';
import { ConnexionComponent } from './features/auth/connexion/connexion';
import { AccueilComponent } from './features/public/accueil/accueil';
import { PageEnConstructionComponent } from './shared/page-en-construction/page-en-construction';

/**
 * Routes de l'application :
 * - « / »           : site public (accessible à tous) ;
 * - « /connexion »  : connexion à l'espace gestionnaire ;
 * - « /admin/... »  : espace gestionnaire, protégé par authGuard (rôle GESTIONNAIRE ou ADMIN).
 * Les écrans « PageEnConstructionComponent » seront remplacés en phase 4.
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
        component: PageEnConstructionComponent,
        title: 'Tableau de bord – Coopération',
        data: { titre: 'Tableau de bord de la coopération' },
      },
      {
        path: 'accords',
        component: PageEnConstructionComponent,
        title: 'Accords – Coopération',
        data: { titre: 'Accords' },
      },
      {
        path: 'accords/:id',
        component: PageEnConstructionComponent,
        title: 'Fiche accord – Coopération',
        data: { titre: "Fiche d'un accord" },
      },
      {
        path: 'accords/:id/modifier',
        component: PageEnConstructionComponent,
        title: 'Modifier un accord – Coopération',
        data: { titre: 'Modifier un accord' },
      },
      {
        path: 'nouvel-accord',
        component: PageEnConstructionComponent,
        title: 'Nouvel accord – Coopération',
        data: { titre: 'Nouvel accord' },
      },
      {
        path: 'cartographie',
        component: PageEnConstructionComponent,
        title: 'Cartographie – Coopération',
        data: { titre: 'Cartographie des partenariats' },
      },
    ],
  },
  { path: '**', redirectTo: '' },
];

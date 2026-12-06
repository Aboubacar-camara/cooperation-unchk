import { Routes } from '@angular/router';
import { adminGuard } from './core/auth/admin.guard';
import { authGuard } from './core/auth/auth.guard';
import { AdminLayoutComponent } from './features/admin/admin-layout/admin-layout';
import { ConnexionComponent } from './features/auth/connexion/connexion';
import { AccueilComponent } from './features/public/accueil/accueil';

/**
 * Routes de l'application :
 * - « / »           : site public (accessible à tous) ;
 * - « /connexion »  : connexion à l'espace gestionnaire ;
 * - « /admin/... »  : espace gestionnaire, protégé par authGuard (rôle GESTIONNAIRE ou ADMIN) ;
 *                     « /admin/administration » est en plus réservé au rôle ADMIN (adminGuard).
 *
 * Les écrans de l'espace gestionnaire sont chargés « à la demande » (loadComponent) :
 * un visiteur du site public ne télécharge pas leur code, la première page s'affiche plus vite.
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
        loadComponent: () =>
          import('./features/admin/tableau-de-bord/tableau-de-bord').then(
            (m) => m.TableauDeBordComponent,
          ),
        title: 'Tableau de bord – Coopération',
      },
      {
        path: 'accords',
        loadComponent: () =>
          import('./features/admin/liste-accords/liste-accords').then(
            (m) => m.ListeAccordsComponent,
          ),
        title: 'Accords – Coopération',
      },
      {
        path: 'accords/:id',
        loadComponent: () =>
          import('./features/admin/fiche-accord/fiche-accord').then((m) => m.FicheAccordComponent),
        title: 'Fiche accord – Coopération',
      },
      {
        path: 'accords/:id/modifier',
        loadComponent: () =>
          import('./features/admin/formulaire-accord/formulaire-accord').then(
            (m) => m.FormulaireAccordComponent,
          ),
        title: 'Modifier un accord – Coopération',
      },
      {
        path: 'nouvel-accord',
        loadComponent: () =>
          import('./features/admin/formulaire-accord/formulaire-accord').then(
            (m) => m.FormulaireAccordComponent,
          ),
        title: 'Nouvel accord – Coopération',
      },
      {
        path: 'cartographie',
        loadComponent: () =>
          import('./features/admin/cartographie/cartographie').then((m) => m.CartographieComponent),
        title: 'Cartographie – Coopération',
      },
      {
        path: 'partenaires',
        loadComponent: () =>
          import('./features/admin/partenaires/partenaires').then((m) => m.PartenairesComponent),
        title: 'Partenaires – Coopération',
      },
      {
        path: 'modeles-documents',
        loadComponent: () =>
          import('./features/admin/modeles-documents/modeles-documents').then(
            (m) => m.ModelesDocumentsComponent,
          ),
        title: 'Modèles de documents – Coopération',
      },
      {
        path: 'administration',
        canActivate: [adminGuard],
        loadComponent: () =>
          import('./features/admin/administration/administration').then(
            (m) => m.AdministrationComponent,
          ),
        title: 'Administration – Coopération',
      },
    ],
  },
  { path: '**', redirectTo: '' },
];

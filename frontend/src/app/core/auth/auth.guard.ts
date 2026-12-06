import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { map } from 'rxjs';
import { AuthService, ROLE_ADMIN, ROLE_GESTIONNAIRE } from './auth.service';

/**
 * Garde des routes /admin : seuls les utilisateurs connectés ayant le rôle
 * GESTIONNAIRE ou ADMIN y accèdent. Sinon, redirection vers /connexion
 * (avec l'adresse demandée, pour y revenir après la connexion).
 */
export const authGuard: CanActivateFn = (_route, etat) => {
  const auth = inject(AuthService);
  const router = inject(Router);

  return auth.estConnecte().pipe(
    map((connecte) => {
      if (connecte && auth.aLeRole(ROLE_GESTIONNAIRE, ROLE_ADMIN)) {
        return true;
      }
      return router.createUrlTree(['/connexion'], { queryParams: { retour: etat.url } });
    }),
  );
};

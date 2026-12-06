import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { map } from 'rxjs';
import { AuthService, ROLE_ADMIN } from './auth.service';

/**
 * Garde de l'écran « Administration » : réservé au rôle ADMIN.
 * Un gestionnaire qui tape l'adresse est renvoyé vers le tableau de bord.
 * (Le backend refuse de toute façon /api/admin/** à un non-administrateur.)
 */
export const adminGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);

  return auth
    .estConnecte()
    .pipe(
      map((connecte) =>
        connecte && auth.aLeRole(ROLE_ADMIN)
          ? true
          : router.createUrlTree(['/admin/tableau-de-bord']),
      ),
    );
};

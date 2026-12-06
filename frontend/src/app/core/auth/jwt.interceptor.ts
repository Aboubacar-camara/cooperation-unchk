import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { AuthService } from './auth.service';

/**
 * Intercepteur HTTP : ajoute l'en-tête « Authorization: Bearer <jeton> » aux appels de l'API.
 * Si le backend répond 401 (jeton expiré), l'utilisateur est renvoyé vers la page de connexion.
 */
export const jwtInterceptor: HttpInterceptorFn = (requete, suivant) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const jeton = auth.jeton();

  // L'API publique et la connexion n'ont pas besoin du jeton
  const estApiProtegee =
    requete.url.startsWith('/api/') &&
    !requete.url.startsWith('/api/public/') &&
    requete.url !== '/api/authenticate';

  if (jeton && estApiProtegee) {
    requete = requete.clone({ setHeaders: { Authorization: `Bearer ${jeton}` } });
  }

  return suivant(requete).pipe(
    catchError((erreur: HttpErrorResponse) => {
      if (erreur.status === 401 && estApiProtegee && jeton) {
        auth.effacerSession();
        router.navigate(['/connexion'], { queryParams: { retour: router.url } });
      }
      return throwError(() => erreur);
    }),
  );
};

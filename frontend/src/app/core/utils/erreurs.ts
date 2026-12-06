import { HttpErrorResponse } from '@angular/common/http';

/**
 * Message lisible à partir d'une erreur de l'API.
 * Les règles métier du backend renvoient une erreur 400 avec un message en français (champ « detail »).
 */
export function messageErreurApi(erreur: HttpErrorResponse, messageParDefaut: string): string {
  if (erreur.status === 400 && erreur.error?.detail) return erreur.error.detail;
  if (erreur.status === 0) return 'Le serveur ne répond pas. Vérifiez que le backend est démarré.';
  if (erreur.status === 403) return "Vous n'avez pas les droits pour cette action.";
  return messageParDefaut;
}

import { HttpErrorResponse } from '@angular/common/http';

// The message to show for any error of the API
export function messageErreur(erreur: HttpErrorResponse): string {
  // Status 0: no answer at all
  if (erreur.status === 0) {
    return "Le serveur ne répond pas. Vérifiez qu'il est démarré, puis réessayez.";
  }
  // Our ErreurDTO always has a message
  return erreur.error?.message ?? 'Une erreur est survenue';
}

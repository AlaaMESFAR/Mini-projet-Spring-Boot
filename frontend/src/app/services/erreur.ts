import { HttpErrorResponse } from '@angular/common/http';
import { FormGroup } from '@angular/forms';

// ErreurChampDTO
interface ErreurChamp {
  champ: string;
  message: string;
}

// The message to show for any error of the API
export function messageErreur(erreur: HttpErrorResponse): string {
  // Status 0: no answer at all
  if (erreur.status === 0) {
    return "Le serveur ne répond pas. Vérifiez qu'il est démarré, puis réessayez.";
  }
  // Our ErreurDTO always has a message
  return erreur.error?.message ?? 'Une erreur est survenue';
}

// Puts each field error of the API on its field. Returns the message for the top of the form.
// The error of a field disappears by itself when the user changes this field.
export function placerErreurs(formulaire: FormGroup, erreur: HttpErrorResponse): string {
  const erreurs: ErreurChamp[] = erreur.error?.erreurs ?? [];
  for (const { champ, message } of erreurs) {
    formulaire.get(champ)?.setErrors({ api: message });
  }
  return erreurs.length > 0 ? '' : messageErreur(erreur);
}

// The message to show under a field
export function erreurDuChamp(formulaire: FormGroup, champ: string): string {
  const controle = formulaire.get(champ);
  if (controle?.touched && controle.hasError('required')) {
    return 'ne doit pas être vide';
  }
  if (controle?.touched && controle.hasError('email')) {
    return 'doit être une adresse électronique correcte';
  }
  return controle?.getError('api') ?? '';
}

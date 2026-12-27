import { HttpErrorResponse } from '@angular/common/http';
import { FormGroup } from '@angular/forms';
import { Router } from '@angular/router';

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

// For a page that could not be read. Returns false when it is another problem (stopped server...).
// The address in the browser does not change, so a refresh tries again.
export function ouvrirPageErreur(router: Router, erreur: HttpErrorResponse): boolean {
  if (erreur.status === 403) {
    router.navigateByUrl('/interdit', { skipLocationChange: true });
    return true;
  }
  // 400: the id in the address is not a number
  if (erreur.status === 404 || erreur.status === 400) {
    ouvrirPageIntrouvable(router);
    return true;
  }
  return false;
}

// No route has this address, so the last route of app.routes.ts answers
export function ouvrirPageIntrouvable(router: Router): void {
  router.navigateByUrl('/introuvable', { skipLocationChange: true });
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
  if (controle?.touched && controle.hasError('min')) {
    return 'doit être supérieur ou égal à ' + controle.getError('min').min;
  }
  if (controle?.touched && controle.hasError('max')) {
    return 'doit être inférieur ou égal à ' + controle.getError('max').max;
  }
  if (controle?.touched && controle.hasError('pattern')) {
    return 'Nombre incorrect';
  }
  return controle?.getError('api') ?? '';
}

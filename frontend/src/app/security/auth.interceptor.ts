import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';

import { API_URL } from '../config';
import { AuthService, LOGIN_URL } from '../services/auth.service';

// Every HTTP request passes here before it leaves
export const authInterceptor: HttpInterceptorFn = (requete, next) => {
  // Another site must never receive our token, and the login does not need one
  if (!requete.url.startsWith(API_URL + '/') || requete.url === LOGIN_URL) {
    return next(requete);
  }

  const auth = inject(AuthService);
  const token = auth.session()?.token;
  // A request cannot be modified, so we send a copy with the header
  const envoi = token
    ? requete.clone({ setHeaders: { Authorization: 'Bearer ' + token } })
    : requete;

  return next(envoi).pipe(
    catchError((erreur: HttpErrorResponse) => {
      if (erreur.status === 401) {
        auth.expirer();
      }
      // The page still receives the error
      return throwError(() => erreur);
    }),
  );
};

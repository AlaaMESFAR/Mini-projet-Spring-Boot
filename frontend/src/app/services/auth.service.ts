import { HttpClient } from '@angular/common/http';
import { inject, Injectable, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';

import { API_URL } from '../config';
import { Login, Session } from '../models/auth';

export const LOGIN_URL = API_URL + '/auth/login';

const CLE = 'session';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  // null when nobody is logged in. Read from sessionStorage, so a page refresh keeps the login.
  readonly session = signal<Session | null>(this.lireSession());

  login(donnees: Login): Observable<Session> {
    return this.http
      .post<Session>(LOGIN_URL, donnees)
      .pipe(tap((session) => this.ouvrirSession(session)));
  }

  logout(): void {
    this.fermerSession('deconnexion');
  }

  // Called by the interceptor when the API refuses the token
  expirer(): void {
    this.fermerSession('expiration');
  }

  // The first page of each role
  accueil(): string {
    switch (this.session()?.role) {
      case 'ADMIN':
        return '/admin/accueil';
      case 'ENSEIGNANT':
        return '/enseignant/accueil';
      case 'ETUDIANT':
        return '/etudiant/accueil';
      default:
        return '/login';
    }
  }

  private lireSession(): Session | null {
    const texte = sessionStorage.getItem(CLE);
    return texte ? JSON.parse(texte) : null;
  }

  private ouvrirSession(session: Session): void {
    sessionStorage.setItem(CLE, JSON.stringify(session));
    this.session.set(session);
  }

  private fermerSession(raison: string): void {
    sessionStorage.removeItem(CLE);
    this.session.set(null);
    this.router.navigate(['/login'], { queryParams: { raison } });
  }
}

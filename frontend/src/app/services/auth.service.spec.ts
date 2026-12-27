import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';

import { appConfig } from '../app.config';
import { Role, Session } from '../models/auth';
import { AuthService, LOGIN_URL } from './auth.service';

const SESSION: Session = { token: 'faux-token', username: 'admin', role: 'ADMIN' };

describe('AuthService', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      providers: [...appConfig.providers, provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
  });

  it('keeps the session after a good login', () => {
    const auth = TestBed.inject(AuthService);
    auth.login({ username: 'admin', password: 'secret' }).subscribe();
    const requete = http.expectOne(LOGIN_URL);
    expect(requete.request.body).toEqual({ username: 'admin', password: 'secret' });
    requete.flush(SESSION);

    expect(auth.session()).toEqual(SESSION);
    expect(JSON.parse(sessionStorage.getItem('session')!)).toEqual(SESSION);
    expect(localStorage.length).toBe(0);
  });

  it('keeps nothing after a wrong login', () => {
    const auth = TestBed.inject(AuthService);
    auth.login({ username: 'admin', password: 'faux' }).subscribe({ error: () => {} });
    http.expectOne(LOGIN_URL).flush({ message: 'x' }, { status: 401, statusText: 'Unauthorized' });

    expect(auth.session()).toBeNull();
    expect(sessionStorage.length).toBe(0);
  });

  it('finds the session again after a page refresh', () => {
    sessionStorage.setItem('session', JSON.stringify(SESSION));
    expect(TestBed.inject(AuthService).session()).toEqual(SESSION);
  });

  it('treats a damaged session as "not logged in" and removes it', () => {
    const abimees = ['pas du json', '{', '5', '{}', '{"token":"x"}', '{"token":"x","role":"CHEF"}'];
    for (const valeur of abimees) {
      TestBed.resetTestingModule();
      TestBed.configureTestingModule({ providers: appConfig.providers });
      sessionStorage.setItem('session', valeur);
      expect(TestBed.inject(AuthService).session()).toBeNull();
      expect(sessionStorage.length).toBe(0);
    }
  });

  it('forgets everything on logout', async () => {
    sessionStorage.setItem('session', JSON.stringify(SESSION));
    const auth = TestBed.inject(AuthService);
    auth.logout();
    await vi.waitFor(() => expect(TestBed.inject(Router).url).toBe('/login?raison=deconnexion'));

    expect(auth.session()).toBeNull();
    expect(sessionStorage.length).toBe(0);
  });

  it('gives each role its first page', () => {
    const auth = TestBed.inject(AuthService);
    expect(auth.accueil()).toBe('/login');
    for (const role of ['ADMIN', 'ENSEIGNANT', 'ETUDIANT'] as Role[]) {
      auth.session.set({ ...SESSION, role });
      expect(auth.accueil()).toBe('/' + role.toLowerCase() + '/accueil');
    }
  });
});

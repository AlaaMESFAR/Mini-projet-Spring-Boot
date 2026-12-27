import { HttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';

import { appConfig } from '../app.config';
import { API_URL } from '../config';
import { AuthService, LOGIN_URL } from '../services/auth.service';

describe('authInterceptor', () => {
  let client: HttpClient;
  let http: HttpTestingController;
  let auth: AuthService;

  beforeEach(() => {
    sessionStorage.setItem(
      'session',
      JSON.stringify({ token: 'faux-token', username: 'admin', role: 'ADMIN' }),
    );
    TestBed.configureTestingModule({
      providers: [...appConfig.providers, provideHttpClientTesting()],
    });
    client = TestBed.inject(HttpClient);
    http = TestBed.inject(HttpTestingController);
    auth = TestBed.inject(AuthService);
  });

  function envoyer(url: string, status: number) {
    let erreurRecue = 0;
    client.get(url).subscribe({ error: (erreur) => (erreurRecue = erreur.status) });
    const requete = http.expectOne(url);
    requete.flush({}, { status, statusText: 'x' });
    return { header: requete.request.headers.get('Authorization'), erreurRecue };
  }

  it('adds the token for our API', () => {
    expect(envoyer(API_URL + '/admin/statistiques', 200).header).toBe('Bearer faux-token');
  });

  it('never gives the token to another address, nor to the login', () => {
    const autres = [
      'https://autre-site.tn/api/x',
      'assets/x.json',
      API_URL + '.autre-site.tn/x',
      LOGIN_URL,
    ];
    for (const url of autres) {
      expect(envoyer(url, 200).header).toBeNull();
    }
  });

  it('sends no header when nobody is logged in', () => {
    auth.session.set(null);
    expect(envoyer(API_URL + '/admin/statistiques', 200).header).toBeNull();
  });

  it('closes the session on a 401, and the page still receives the error', async () => {
    expect(envoyer(API_URL + '/admin/statistiques', 401).erreurRecue).toBe(401);
    expect(auth.session()).toBeNull();
    await vi.waitFor(() => expect(TestBed.inject(Router).url).toBe('/login?raison=expiration'));
  });

  it('keeps the session on a 401 of the login, or on another error', () => {
    envoyer(LOGIN_URL, 401);
    envoyer('https://autre-site.tn/x', 401);
    envoyer(API_URL + '/admin/statistiques', 403);
    envoyer(API_URL + '/admin/statistiques', 500);
    expect(auth.session()).not.toBeNull();
  });
});

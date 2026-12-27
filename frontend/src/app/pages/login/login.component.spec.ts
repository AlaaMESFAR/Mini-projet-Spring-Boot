import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';

import { appConfig } from '../../app.config';
import { LOGIN_URL } from '../../services/auth.service';
import { LoginComponent } from './login.component';

describe('LoginComponent', () => {
  let harness: RouterTestingHarness;
  let http: HttpTestingController;

  beforeEach(async () => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      providers: [...appConfig.providers, provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
    harness = await RouterTestingHarness.create();
  });

  const texte = () => harness.routeNativeElement!.textContent;
  const bouton = () => harness.routeNativeElement!.querySelector('button')!;

  async function envoyer() {
    const login = await harness.navigateByUrl('/login?raison=expiration', LoginComponent);
    login.formulaire.setValue({ username: 'admin', password: 'secret' });
    login.seConnecter();
    return http.expectOne(LOGIN_URL);
  }

  it('shows why the user is here', async () => {
    await harness.navigateByUrl('/login?raison=expiration');
    expect(texte()).toContain('Session expirée');
    expect(bouton().disabled).toBe(true);
  });

  it('shows the message of the API for a wrong password, not "Session expirée"', async () => {
    const message = "Nom d'utilisateur ou mot de passe incorrect";
    (await envoyer()).flush(
      { status: 401, message, erreurs: [] },
      { status: 401, statusText: 'x' },
    );
    await harness.fixture.whenStable();

    expect(texte()).toContain(message);
    expect(texte()).not.toContain('Session expirée');
    expect(bouton().disabled).toBe(false);
  });

  it('clears the previous error before a new try', async () => {
    (await envoyer()).error(new ProgressEvent('error'));
    await harness.fixture.whenStable();
    expect(harness.routeNativeElement!.querySelector('.alert')).not.toBeNull();

    bouton().click();
    await harness.fixture.whenStable();
    expect(harness.routeNativeElement!.querySelector('.alert')).toBeNull();
    http.expectOne(LOGIN_URL);
  });

  it('says that the server does not answer', async () => {
    (await envoyer()).error(new ProgressEvent('error'));
    await harness.fixture.whenStable();
    expect(texte()).toContain('Le serveur ne répond pas');
  });

  it('opens the space of the role after a good login', async () => {
    (await envoyer()).flush({ token: 'faux-token', username: 'admin', role: 'ADMIN' });
    await vi.waitFor(() => expect(TestBed.inject(Router).url).toBe('/admin/accueil'));
  });
});

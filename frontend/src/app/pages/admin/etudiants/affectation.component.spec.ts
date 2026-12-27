import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';

import { appConfig } from '../../../app.config';
import { API_URL } from '../../../config';

const URL = API_URL + '/admin/etudiants';

describe('AffectationComponent', () => {
  let harness: RouterTestingHarness;
  let http: HttpTestingController;

  beforeEach(async () => {
    sessionStorage.setItem(
      'session',
      JSON.stringify({ token: 'faux-token', username: 'admin', role: 'ADMIN' }),
    );
    TestBed.configureTestingModule({
      providers: [...appConfig.providers, provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
    harness = await RouterTestingHarness.create();
  });

  afterEach(() => vi.restoreAllMocks());

  const page = () => harness.routeNativeElement!;

  it('selects the current teacher and sends the new one', async () => {
    await harness.navigateByUrl('/admin/etudiants/5/affectation');
    http.expectOne(URL + '/5').flush({ id: 5, nom: 'Ali', prenom: 'Ben', enseignantId: 7 });
    http.expectOne(API_URL + '/admin/enseignants/tous').flush([
      { id: 7, nom: 'Triki', prenom: 'P' },
      { id: 8, nom: 'Autre', prenom: 'P' },
    ]);
    await harness.fixture.whenStable();

    const select = page().querySelector('select')!;
    expect(select.selectedOptions[0].textContent.trim()).toBe('P Triki');
    const bouton = page().querySelector<HTMLButtonElement>('button[type=submit]')!;

    select.selectedIndex = 0;
    select.dispatchEvent(new Event('change'));
    bouton.click();
    await harness.fixture.whenStable();
    http.expectNone(URL + '/5/enseignant');
    expect(page().querySelector('.red')!.textContent).toBe('ne doit pas être vide');

    select.selectedIndex = 2;
    select.dispatchEvent(new Event('change'));
    bouton.click();
    const requete = http.expectOne({ method: 'PUT', url: URL + '/5/enseignant' });
    expect(requete.request.body).toEqual({ enseignantId: 8 });
    requete.flush({});
    await vi.waitFor(() => expect(TestBed.inject(Router).url).toBe('/admin/etudiants'));
    expect(page().textContent).toContain('Enseignant affecté');
  });
});

import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';

import { appConfig } from '../../../app.config';
import { API_URL } from '../../../config';

const URL = API_URL + '/admin/etudiants';
const ALI = { id: 1, nom: 'Ali', prenom: 'Ben', email: 'ali@test.tn', username: 'ali' };

describe('EtudiantsComponent', () => {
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

  async function repondre(url: string, content: object[], numero = 0, totalPages = 1) {
    http.expectOne(URL + url).flush({ content, page: numero, totalPages });
    await harness.fixture.whenStable();
  }

  function cliquer(texte: string) {
    const elements = [...page().querySelectorAll<HTMLElement>('a, button')];
    elements.find((e) => e.textContent!.trim() === texte)!.click();
    return harness.fixture.whenStable();
  }

  it('shows "Chargement...", then the students', async () => {
    await harness.navigateByUrl('/admin/etudiants');
    expect(page().textContent).toContain('Chargement...');

    await repondre('?page=0&motCle=', [ALI, { ...ALI, id: 2, enseignantNom: 'P Triki' }]);
    expect(page().textContent).not.toContain('Chargement...');
    expect(page().querySelectorAll('tbody tr').length).toBe(2);
    expect(page().textContent).toContain('Non affecté');
    expect(page().textContent).toContain('P Triki');
    expect(page().querySelector('.nav-pills')).toBeNull();
  });

  it('shows a clear message for an empty list and for a stopped server', async () => {
    await harness.navigateByUrl('/admin/etudiants');
    await repondre('?page=0&motCle=', [], 0, 0);
    expect(page().textContent).toContain('Aucun étudiant');

    await harness.navigateByUrl('/admin/etudiants?page=1');
    http.expectOne(URL + '?page=1&motCle=').error(new ProgressEvent('error'));
    await harness.fixture.whenStable();
    expect(page().textContent).toContain('Le serveur ne répond pas');
    expect(page().textContent).not.toContain('Chargement...');
  });

  it('puts the search and the page in the URL', async () => {
    await harness.navigateByUrl('/admin/etudiants?page=1&motCle=a');
    const champ = page().querySelector('input')!;
    expect(champ.value).toBe('a');
    await repondre('?page=1&motCle=a', [ALI], 1, 3);
    expect(page().querySelector('.active')!.textContent).toBe('2');

    await cliquer('3');
    expect(TestBed.inject(Router).url).toBe('/admin/etudiants?page=2&motCle=a');
    await repondre('?page=2&motCle=a', [ALI], 2, 3);

    champ.value = 'li';
    champ.dispatchEvent(new Event('input'));
    await cliquer('Chercher');
    expect(TestBed.inject(Router).url).toBe('/admin/etudiants?motCle=li');
    await repondre('?page=0&motCle=li', [ALI]);
  });

  it('ignores the answer of an old request', async () => {
    await harness.navigateByUrl('/admin/etudiants?page=1');
    const ancienne = http.expectOne(URL + '?page=1&motCle=');
    await harness.navigateByUrl('/admin/etudiants?page=2');
    expect(ancienne.cancelled).toBe(true);
    http.expectOne(URL + '?page=2&motCle=');
  });

  it('deletes only after a confirmation, then shows the page given by the API', async () => {
    const confirmer = vi.spyOn(window, 'confirm').mockReturnValue(false);
    await harness.navigateByUrl('/admin/etudiants?page=1');
    await repondre('?page=1&motCle=', [ALI], 1, 2);

    await cliquer('Supprimer');
    http.expectNone(URL + '/1');

    confirmer.mockReturnValue(true);
    await cliquer('Supprimer');
    http.expectOne({ method: 'DELETE', url: URL + '/1' }).flush(null);
    await repondre('?page=1&motCle=', [{ ...ALI, nom: 'Page une' }], 0, 1);
    expect(page().textContent).toContain('Étudiant supprimé');
    expect(page().textContent).toContain('Page une');
  });

  it('keeps the list when the API refuses the deletion', async () => {
    vi.spyOn(window, 'confirm').mockReturnValue(true);
    await harness.navigateByUrl('/admin/etudiants');
    await repondre('?page=0&motCle=', [ALI]);
    await cliquer('Supprimer');
    const message = 'Cet étudiant a un stage : suppression impossible';
    http.expectOne(URL + '/1').flush({ message, erreurs: [] }, { status: 400, statusText: 'x' });
    await harness.fixture.whenStable();

    expect(page().querySelector('.alert-danger')!.textContent).toBe(message);
    expect(page().querySelectorAll('tbody tr').length).toBe(1);
  });

  it('shows HTML typed by a user as simple text', async () => {
    await harness.navigateByUrl('/admin/etudiants');
    await repondre('?page=0&motCle=', [{ ...ALI, nom: '<img src=x onerror=alert(1)>' }]);
    expect(page().querySelector('img')).toBeNull();
    expect(page().textContent).toContain('<img src=x');
  });
});

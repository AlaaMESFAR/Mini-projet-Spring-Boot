import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';

import { appConfig } from '../../../app.config';
import { API_URL } from '../../../config';

const URL = API_URL + '/admin/etudiants';
const ALI = { id: 5, nom: 'Ali', prenom: 'Ben', email: 'ali@test.tn', username: 'ali' };

describe('EtudiantFormComponent', () => {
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
  const champ = (id: string) => page().querySelector<HTMLInputElement>('#' + id)!;
  const erreurDe = (id: string) => champ(id).parentElement!.querySelector('.red')!.textContent;

  function taper(valeurs: Record<string, string>) {
    for (const [id, valeur] of Object.entries(valeurs)) {
      champ(id).value = valeur;
      champ(id).dispatchEvent(new Event('input'));
    }
  }

  function enregistrer() {
    page().querySelector<HTMLButtonElement>('button[type=submit]')!.click();
    return harness.fixture.whenStable();
  }

  async function refuser(url: string, corps: object) {
    http.expectOne(URL + url).flush(corps, { status: 400, statusText: 'x' });
    await harness.fixture.whenStable();
  }

  async function ouvrirEdition() {
    await harness.navigateByUrl('/admin/etudiants/5/modifier');
    expect(page().textContent).toContain('Chargement...');
    http.expectOne(URL + '/5').flush(ALI);
    await harness.fixture.whenStable();
  }

  it('checks the fields before sending', async () => {
    await harness.navigateByUrl('/admin/etudiants/ajouter');
    taper({ email: 'pas-un-email' });
    await enregistrer();

    http.expectNone(URL);
    for (const id of ['nom', 'prenom', 'username', 'password']) {
      expect(erreurDe(id)).toBe('ne doit pas être vide');
    }
    expect(erreurDe('email')).toContain('adresse électronique');
  });

  it('adds a student, then shows the message on the list', async () => {
    await harness.navigateByUrl('/admin/etudiants/ajouter');
    const { id, ...saisie } = { ...ALI, password: 'secret' };
    taper(saisie);
    await enregistrer();

    const requete = http.expectOne({ method: 'POST', url: URL });
    expect(requete.request.body).toEqual(saisie);
    requete.flush(ALI);
    await vi.waitFor(() => expect(TestBed.inject(Router).url).toBe('/admin/etudiants'));
    expect(page().textContent).toContain('Étudiant ajouté');
  });

  it('shows the field errors of the API next to the field, and keeps all but the password', async () => {
    await harness.navigateByUrl('/admin/etudiants/ajouter');
    taper({ nom: ' ', prenom: 'Ben', email: 'ali@test.tn', username: 'ali', password: 'secret' });
    await enregistrer();
    await refuser('', {
      message: 'Données invalides',
      erreurs: [{ champ: 'nom', message: 'ne doit pas être vide' }],
    });

    expect(erreurDe('nom')).toBe('ne doit pas être vide');
    expect(page().querySelector('.alert')).toBeNull();
    expect(champ('prenom').value).toBe('Ben');
    expect(champ('password').value).toBe('');

    // The error disappears when the field changes
    taper({ nom: 'Ali' });
    await harness.fixture.whenStable();
    expect(erreurDe('nom')).toBe('');
  });

  it('shows a refused rule at the top', async () => {
    await ouvrirEdition();
    await enregistrer();
    await refuser('/5', { message: 'Cet email est déjà utilisé', erreurs: [] });
    expect(page().querySelector('.alert-danger')!.textContent).toBe('Cet email est déjà utilisé');
    expect(champ('nom').value).toBe('Ali');
  });

  it('edits without a new password, and the username is locked', async () => {
    await ouvrirEdition();
    expect(champ('username').disabled).toBe(true);
    expect(champ('username').value).toBe('ali');

    taper({ nom: 'Nouveau' });
    await enregistrer();
    const requete = http.expectOne({ method: 'PUT', url: URL + '/5' });
    expect(requete.request.body.nom).toBe('Nouveau');
    expect(requete.request.body.password).toBe('');
  });

  it('shows only the message when the student does not exist', async () => {
    await harness.navigateByUrl('/admin/etudiants/99/modifier');
    http
      .expectOne(URL + '/99')
      .flush({ message: 'Étudiant introuvable' }, { status: 404, statusText: 'x' });
    await harness.fixture.whenStable();
    expect(page().textContent).toContain('Étudiant introuvable');
    expect(page().querySelector('form')).toBeNull();
  });
});

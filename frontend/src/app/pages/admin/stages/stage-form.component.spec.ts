import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';

import { appConfig } from '../../../app.config';
import { API_URL } from '../../../config';

const URL = API_URL + '/admin';
const STAGE = {
  id: 5,
  sujet: 'Robotique',
  dateDebut: '2027-02-01',
  dateFin: '2027-06-30',
  etudiantId: 1,
  etudiantNom: 'Ben Ali',
  entrepriseId: 2,
  entrepriseNom: 'Sofrecom',
  enseignantNom: null,
  termine: false,
};
const ETUDIANTS = [{ id: 1, nom: 'Ali', prenom: 'Ben' }];
const ENTREPRISES = [
  { id: 2, nom: 'Sofrecom' },
  { id: 3, nom: 'Vermeg' },
];

describe('StageFormComponent', () => {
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
  // West and east of Greenwich: a badly converted date would move by one day in one of them
  const ZONES = ['America/New_York', 'Pacific/Auckland'];
  const champ = (id: string) => page().querySelector<HTMLInputElement>('#' + id)!;
  const choix = (id: string) => page().querySelector<HTMLSelectElement>('#' + id)!;

  afterEach(() => vi.unstubAllEnvs());

  async function ouvrirAjout(etudiants: object[] = ETUDIANTS, entreprises: object[] = ENTREPRISES) {
    await harness.navigateByUrl('/admin/stages/ajouter');
    http.expectOne(URL + '/etudiants/sans-stage').flush(etudiants);
    http.expectOne(URL + '/entreprises/tous').flush(entreprises);
    await harness.fixture.whenStable();
  }

  async function ouvrirEdition() {
    await harness.navigateByUrl('/admin/stages/5/modifier');
    http.expectOne(URL + '/stages/5').flush(STAGE);
    http.expectOne(URL + '/entreprises/tous').flush(ENTREPRISES);
    await harness.fixture.whenStable();
  }

  function taper(valeurs: Record<string, string>) {
    for (const [id, valeur] of Object.entries(valeurs)) {
      champ(id).value = valeur;
      champ(id).dispatchEvent(new Event('input'));
    }
  }

  function choisir(id: string, index: number) {
    choix(id).selectedIndex = index;
    choix(id).dispatchEvent(new Event('change'));
  }

  function enregistrer() {
    page().querySelector<HTMLButtonElement>('button[type=submit]')!.click();
    return harness.fixture.whenStable();
  }

  it('explains why an internship cannot be added', async () => {
    await ouvrirAjout([], ENTREPRISES);
    expect(page().textContent).toContain(
      "Aucun étudiant sans stage : ajoutez d'abord un étudiant.",
    );
    expect(page().querySelector('form')).toBeNull();
  });

  it('explains that a company is missing', async () => {
    await ouvrirAjout(ETUDIANTS, []);
    expect(page().textContent).toContain("Aucune entreprise : ajoutez d'abord une entreprise.");
    expect(page().querySelector('form')).toBeNull();
  });

  it('asks for every field', async () => {
    await ouvrirAjout();
    await enregistrer();
    const erreurs = [...page().querySelectorAll('.red')].map((e) => e.textContent);
    expect(erreurs).toEqual(Array(5).fill('ne doit pas être vide'));
  });

  for (const zone of ZONES) {
    it('sends exactly the chosen days in ' + zone, async () => {
      vi.stubEnv('TZ', zone);
      expect(Intl.DateTimeFormat().resolvedOptions().timeZone).toBe(zone);
      await ouvrirAjout();
      taper({ sujet: 'Robotique', dateDebut: '2027-02-01', dateFin: '2027-06-30' });
      choisir('etudiantId', 1);
      choisir('entrepriseId', 2);
      await enregistrer();

      const requete = http.expectOne({ method: 'POST', url: URL + '/stages' });
      expect(requete.request.body).toEqual({
        sujet: 'Robotique',
        dateDebut: '2027-02-01',
        dateFin: '2027-06-30',
        etudiantId: 1,
        entrepriseId: 3,
      });
      requete.flush(STAGE);
      await vi.waitFor(() => expect(TestBed.inject(Router).url).toBe('/admin/stages'));
      expect(page().textContent).toContain('Stage ajouté avec ses quatre étapes');
    });
  }

  it('leaves the date rule to the API, shows its message and keeps the choices', async () => {
    await ouvrirAjout();
    taper({ sujet: 'Robotique', dateDebut: '2027-06-30', dateFin: '2027-02-01' });
    choisir('etudiantId', 1);
    choisir('entrepriseId', 2);
    await enregistrer();
    const message = 'La date de fin est avant la date de début';
    http
      .expectOne(URL + '/stages')
      .flush({ message, erreurs: [] }, { status: 400, statusText: 'x' });
    await harness.fixture.whenStable();

    expect(page().querySelector('.alert-danger')!.textContent).toBe(message);
    expect(champ('dateDebut').value).toBe('2027-06-30');
    expect(choix('etudiantId').selectedIndex).toBe(1);
    expect(choix('entrepriseId').selectedIndex).toBe(2);
  });

  it('shows the student without a choice when editing', async () => {
    await ouvrirEdition();
    expect(champ('etudiant').value).toBe('Ben Ali');
    expect(champ('etudiant').disabled).toBe(true);
    expect(choix('etudiantId')).toBeNull();
    expect(champ('dateDebut').value).toBe('2027-02-01');
    expect(choix('entrepriseId').selectedIndex).toBe(1);

    taper({ sujet: 'Drones' });
    await enregistrer();
    const requete = http.expectOne({ method: 'PUT', url: URL + '/stages/5' });
    expect(requete.request.body.sujet).toBe('Drones');
    expect(requete.request.body.dateDebut).toBe('2027-02-01');
  });
});

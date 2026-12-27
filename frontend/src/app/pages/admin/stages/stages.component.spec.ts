import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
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

describe('StagesComponent', () => {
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

  afterEach(() => vi.unstubAllEnvs());

  async function ouvrir(content: object[]) {
    await harness.navigateByUrl('/admin/stages');
    http.expectOne(URL + '/stages?page=0&motCle=').flush({ content, page: 0, totalPages: 1 });
    await harness.fixture.whenStable();
  }

  it('shows the state given by the API, even if the end date is over', async () => {
    const passe = { ...STAGE, dateDebut: '2001-02-01', dateFin: '2001-06-30' };
    await ouvrir([passe, { ...STAGE, id: 6, termine: true }]);
    const etats = [...page().querySelectorAll('.badge')].map((b) => b.textContent);
    expect(etats).toEqual(['En cours', 'Terminé']);
    expect(page().textContent).toContain('Non affecté');
  });

  for (const zone of ZONES) {
    it('shows the same day in ' + zone, async () => {
      vi.stubEnv('TZ', zone);
      expect(Intl.DateTimeFormat().resolvedOptions().timeZone).toBe(zone);
      await ouvrir([STAGE]);
      expect(page().textContent).toContain('01/02/2027');
      expect(page().textContent).toContain('30/06/2027');
    });
  }

  it('says what else will be deleted', async () => {
    const confirmer = vi.spyOn(window, 'confirm').mockReturnValue(false);
    await ouvrir([STAGE]);
    page().querySelector<HTMLButtonElement>('.btn-outline-danger')!.click();
    for (const mot of ['étapes', 'réunions', 'observations', 'livrables']) {
      expect(confirmer.mock.calls[0][0]).toContain(mot);
    }
    http.expectNone(URL + '/stages/5');
  });
});

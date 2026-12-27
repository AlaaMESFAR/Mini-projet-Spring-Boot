import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';

import { appConfig } from '../../../app.config';
import { API_URL } from '../../../config';

const URL = API_URL + '/enseignant';
const STAGE = {
  id: 5,
  sujet: 'Robotique',
  dateDebut: '2027-02-01',
  dateFin: '2027-06-30',
  etudiantNom: 'Ben Ali',
  entrepriseNom: 'Sofrecom',
  enseignantNom: 'P Triki',
  termine: false,
};
const ETAPES = [
  { id: 1, libelle: 'Analyse', pourcentage: 100, commentaire: '', validee: true },
  { id: 2, libelle: 'Conception', pourcentage: 100, commentaire: '', validee: false },
  { id: 3, libelle: 'Codage', pourcentage: 99, commentaire: '', validee: false },
];
const LIVRABLES = [
  { id: 1, titre: 'Rapport', lien: 'https://test.tn/r.pdf', dateDepot: '2027-03-01' },
  { id: 2, titre: 'Pirate', lien: 'javascript:alert(1)', dateDepot: '2027-03-01' },
  { id: 3, titre: 'Sans lien', lien: null, dateDepot: '2027-03-01' },
];
const REUNIONS = [{ id: 8, date: '2027-03-01', sujet: 'Point', compteRendu: null }];

describe('Teacher space', () => {
  let harness: RouterTestingHarness;
  let http: HttpTestingController;

  beforeEach(async () => {
    sessionStorage.setItem(
      'session',
      JSON.stringify({ token: 'faux-token', username: 'triki', role: 'ENSEIGNANT' }),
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
  const boutons = (texte: string) =>
    [...page().querySelectorAll<HTMLElement>('a, button')].filter(
      (b) => b.textContent!.trim() === texte,
    );

  function cliquer(texte: string) {
    boutons(texte)[0].click();
    return harness.fixture.whenStable();
  }

  function taper(valeurs: Record<string, string>) {
    for (const [id, valeur] of Object.entries(valeurs)) {
      champ(id).value = valeur;
      champ(id).dispatchEvent(new Event('input'));
    }
  }

  function refuser(url: string, status: number, message: string, erreurs: object[] = []) {
    http.expectOne(URL + url).flush({ status, message, erreurs }, { status, statusText: 'x' });
    return harness.fixture.whenStable();
  }

  beforeEach(() => {
    vi.spyOn(window, 'scrollTo').mockImplementation(() => {});
  });

  async function repondre(etapes: object[] = ETAPES, stage: object = STAGE) {
    http.expectOne(URL + '/stages/5').flush(stage);
    http.expectOne(URL + '/stages/5/etapes').flush(etapes);
    http.expectOne(URL + '/stages/5/livrables').flush(LIVRABLES);
    http.expectOne(URL + '/stages/5/reunions').flush(REUNIONS);
    http.expectOne(URL + '/stages/5/observations').flush([]);
    await harness.fixture.whenStable();
  }

  async function ouvrir() {
    await harness.navigateByUrl('/enseignant/stages/5');
    expect(page().textContent).toContain('Chargement...');
    await repondre();
  }

  it('lists the students with their internship, or "Pas de stage"', async () => {
    await harness.navigateByUrl('/enseignant/etudiants');
    http.expectOne(URL + '/etudiants').flush([
      { id: 1, nom: 'Ali', prenom: 'Ben', stageId: 5 },
      { id: 2, nom: 'Leila', prenom: 'P', stageId: null },
    ]);
    http.expectOne(URL + '/stages/5').flush({ ...STAGE, termine: true });
    await harness.fixture.whenStable();
    const lignes = [...page().querySelectorAll('tbody tr')].map((l) => l.textContent);
    expect(lignes[0]).toContain('Robotique');
    expect(lignes[0]).toContain('Terminé');
    expect(lignes[1]).toContain('Pas de stage');
    expect(boutons('Voir le stage').length).toBe(1);
  });

  it('shows the button only for a step at 100% that is not validated', async () => {
    await ouvrir();
    expect(boutons('Valider').length).toBe(1);
    expect(boutons('Valider')[0].closest('tr')!.textContent).toContain('Conception');
    expect(page().textContent).toContain('01/03/2027');
    expect(page().textContent).toContain('Aucune observation.');
  });

  it('opens the links safely', async () => {
    await ouvrir();
    const liens = [...page().querySelectorAll<HTMLAnchorElement>('a[target=_blank]')];
    expect(liens.length).toBe(2);
    expect(liens[0].href).toBe('https://test.tn/r.pdf');
    expect(liens[0].rel).toBe('noopener noreferrer');
    // Angular blocks a dangerous link by itself
    expect(liens[1].getAttribute('href')).toBe('unsafe:javascript:alert(1)');
  });

  it('validates, then reads everything again from the API', async () => {
    await ouvrir();
    await cliquer('Valider');
    http.expectOne({ method: 'PUT', url: URL + '/etapes/2/validation' }).flush({});
    await harness.fixture.whenStable();
    expect(boutons('Valider')[0].hasAttribute('disabled')).toBe(true);
    await repondre([{ ...ETAPES[1], validee: true }], { ...STAGE, termine: true });

    expect(page().querySelector('.alert-success')!.textContent).toBe('Étape validée');
    expect(boutons('Valider').length).toBe(0);
    expect(page().textContent).toContain('Terminé');
  });

  it('shows the refusal of the API with the fresh data', async () => {
    await ouvrir();
    await cliquer('Valider');
    const message = "L'étape doit être à 100 % pour être validée";
    await refuser('/etapes/2/validation', 400, message);
    await repondre([{ ...ETAPES[1], pourcentage: 50 }]);

    expect(page().querySelector('.alert-danger')!.textContent).toBe(message);
    expect(page().textContent).toContain('50 %');
    expect(boutons('Valider').length).toBe(0);
  });

  it('deletes a meeting only after a confirmation', async () => {
    const confirmer = vi.spyOn(window, 'confirm').mockReturnValue(false);
    await ouvrir();
    await cliquer('Supprimer');
    http.expectNone(URL + '/reunions/8');
    confirmer.mockReturnValue(true);
    await cliquer('Supprimer');
    http.expectOne({ method: 'DELETE', url: URL + '/reunions/8' }).flush(null);
    await repondre();
    expect(page().textContent).toContain('Réunion supprimée');
  });

  for (const [status, titre] of [
    [403, 'Accès interdit'],
    [404, 'Page introuvable'],
  ] as const) {
    it('shows "' + titre + '" for a ' + status, async () => {
      await harness.navigateByUrl('/enseignant/stages/5');
      await refuser('/stages/5', status, 'x');
      await vi.waitFor(() => expect(page().textContent).toContain(titre));
    });
  }

  it('ignores a refusal that arrives after leaving the page', async () => {
    await harness.navigateByUrl('/enseignant/stages/5');
    const requete = http.expectOne(URL + '/stages/5');
    await harness.navigateByUrl('/enseignant/accueil');
    expect(requete.cancelled).toBe(true);
  });

  it('adds a meeting for this internship', async () => {
    await harness.navigateByUrl('/enseignant/stages/5/reunions/ajouter');
    http.expectOne(URL + '/stages/5').flush(STAGE);
    http.expectOne(URL + '/stages/5/reunions').flush(REUNIONS);
    await harness.fixture.whenStable();
    await cliquer('Enregistrer');
    expect(erreurDe('date')).toBe('ne doit pas être vide');

    taper({ date: '2027-04-01', sujet: 'Bilan' });
    await cliquer('Enregistrer');
    const requete = http.expectOne({ method: 'POST', url: URL + '/stages/5/reunions' });
    expect(requete.request.body).toEqual({ date: '2027-04-01', sujet: 'Bilan', compteRendu: '' });
    requete.flush({});
    await vi.waitFor(() => expect(TestBed.inject(Router).url).toBe('/enseignant/stages/5'));
    await repondre();
    expect(page().textContent).toContain('Réunion ajoutée');
  });

  it('edits a meeting, and an unknown one gives "Page introuvable"', async () => {
    for (const id of [8, 99]) {
      // Leaves the page first: Angular keeps the same component when only the id changes
      await harness.navigateByUrl('/enseignant/accueil');
      await harness.navigateByUrl('/enseignant/stages/5/reunions/' + id + '/modifier');
      http.expectOne(URL + '/stages/5').flush(STAGE);
      http.expectOne(URL + '/stages/5/reunions').flush(REUNIONS);
      await harness.fixture.whenStable();
      if (id === 8) {
        expect(champ('date').value).toBe('2027-03-01');
        await cliquer('Enregistrer');
        http.expectOne({ method: 'PUT', url: URL + '/reunions/8' });
      }
    }
    await vi.waitFor(() => expect(page().textContent).toContain('Page introuvable'));
  });

  it('adds an observation, and keeps the text if the API refuses it', async () => {
    await harness.navigateByUrl('/enseignant/stages/5/observations/ajouter');
    http.expectOne(URL + '/stages/5').flush(STAGE);
    await harness.fixture.whenStable();
    taper({ contenu: 'Bien', recommandation: 'Tester' });
    await cliquer('Enregistrer');
    await refuser('/stages/5/observations', 400, 'Données invalides', [
      { champ: 'recommandation', message: 'trop long' },
    ]);
    expect(erreurDe('recommandation')).toBe('trop long');
    expect(champ('contenu').value).toBe('Bien');
  });
});

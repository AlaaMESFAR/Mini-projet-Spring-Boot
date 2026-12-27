import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';

import { appConfig } from '../../../app.config';
import { API_URL } from '../../../config';

const URL = API_URL + '/etudiant';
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
const OBSERVATIONS = [{ id: 1, date: '2027-03-01', contenu: 'Bien', recommandation: 'Tester' }];

describe('Student space', () => {
  let harness: RouterTestingHarness;
  let http: HttpTestingController;

  beforeEach(async () => {
    sessionStorage.setItem(
      'session',
      JSON.stringify({ token: 'faux-token', username: 'ali', role: 'ETUDIANT' }),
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

  async function repondre() {
    http.expectOne(URL + '/stage').flush(STAGE);
    http.expectOne(URL + '/stage/etapes').flush(ETAPES);
    http.expectOne(URL + '/stage/livrables').flush(LIVRABLES);
    http.expectOne(URL + '/stage/observations').flush(OBSERVATIONS);
    await harness.fixture.whenStable();
  }

  async function ouvrirEtape(id: number) {
    // Leaves the page first: Angular keeps the same component when only the id changes
    await harness.navigateByUrl('/etudiant/accueil');
    await harness.navigateByUrl('/etudiant/stage/etapes/' + id);
    http.expectOne(URL + '/stage/etapes').flush(ETAPES);
    await harness.fixture.whenStable();
  }

  it('shows the internship, without button for a validated step and without meetings', async () => {
    await harness.navigateByUrl('/etudiant/stage');
    expect(page().textContent).toContain('Chargement...');
    await repondre();
    expect(page().textContent).toContain('Robotique');
    expect(page().textContent).toContain('Tester');
    expect(page().textContent).not.toContain('Réunion');
    expect(boutons('Déclarer').length).toBe(2);
    expect(boutons('Déclarer')[0].closest('tr')!.textContent).toContain('Conception');
    const liens = [...page().querySelectorAll<HTMLAnchorElement>('a[target=_blank]')];
    expect(liens.length).toBe(2);
    expect(liens[0].href).toBe('https://test.tn/r.pdf');
    expect(liens[0].rel).toBe('noopener noreferrer');
    // Angular blocks a dangerous link by itself
    expect(liens[1].getAttribute('href')).toBe('unsafe:javascript:alert(1)');
  });

  it('shows a simple message, not an error, when there is no internship', async () => {
    await harness.navigateByUrl('/etudiant/stage');
    await refuser('/stage', 404, "Vous n'avez pas encore de stage");
    expect(page().querySelector('.alert-info')!.textContent).toBe(
      "Vous n'avez pas encore de stage",
    );
    expect(page().querySelector('.alert-danger')).toBeNull();
    expect(page().textContent).not.toContain('Chargement...');
  });

  it('shows a real error for a stopped server', async () => {
    await harness.navigateByUrl('/etudiant/stage');
    http.expectOne(URL + '/stage').error(new ProgressEvent('error'));
    await harness.fixture.whenStable();
    expect(page().querySelector('.alert-danger')!.textContent).toContain(
      'Le serveur ne répond pas',
    );
  });

  it('checks the percentage, then sends it', async () => {
    await ouvrirEtape(3);
    expect(champ('pourcentage').value).toBe('99');
    const messages = {
      '150': 'doit être inférieur ou égal à 100',
      '-1': 'doit être supérieur ou égal à 0',
      '99.5': 'Nombre incorrect',
      '': 'ne doit pas être vide',
    };
    for (const [valeur, message] of Object.entries(messages)) {
      taper({ pourcentage: valeur });
      await cliquer('Enregistrer');
      expect(erreurDe('pourcentage')).toBe(message);
    }

    taper({ pourcentage: '100', commentaire: 'Fini' });
    await cliquer('Enregistrer');
    const requete = http.expectOne({ method: 'PUT', url: URL + '/etapes/3' });
    expect(requete.request.body).toEqual({ pourcentage: 100, commentaire: 'Fini' });
    requete.flush({});
    await vi.waitFor(() => expect(TestBed.inject(Router).url).toBe('/etudiant/stage'));
    await repondre();
    expect(page().textContent).toContain('Avancement enregistré');
  });

  it('shows the refusal for a validated step, and "Page introuvable" for an unknown one', async () => {
    await ouvrirEtape(1);
    await cliquer('Enregistrer');
    await refuser('/etapes/1', 400, 'Cette étape est déjà validée');
    expect(page().querySelector('.alert-danger')!.textContent).toBe('Cette étape est déjà validée');

    await ouvrirEtape(99);
    await vi.waitFor(() => expect(page().textContent).toContain('Page introuvable'));
  });

  it('submits a deliverable, and shows the refused link next to its field', async () => {
    await harness.navigateByUrl('/etudiant/stage/livrables/ajouter');
    taper({ titre: 'Rapport', lien: 'javascript:alert(1)' });
    await cliquer('Enregistrer');
    const message = 'doit commencer par http:// ou https://';
    await refuser('/stage/livrables', 400, 'Données invalides', [{ champ: 'lien', message }]);
    expect(erreurDe('lien')).toBe(message);
    expect(champ('titre').value).toBe('Rapport');

    taper({ lien: 'https://test.tn' });
    await cliquer('Enregistrer');
    const requete = http.expectOne({ method: 'POST', url: URL + '/stage/livrables' });
    expect(requete.request.body).toEqual({
      titre: 'Rapport',
      description: '',
      lien: 'https://test.tn',
    });
  });
});

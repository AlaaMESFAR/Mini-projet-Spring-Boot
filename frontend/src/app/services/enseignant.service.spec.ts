import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Observable } from 'rxjs';

import { appConfig } from '../app.config';
import { API_URL } from '../config';
import { EnseignantService } from './enseignant.service';

const URL = API_URL + '/enseignant';

describe('EnseignantService', () => {
  let service: EnseignantService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [...appConfig.providers, provideHttpClientTesting()],
    });
    service = TestBed.inject(EnseignantService);
    http = TestBed.inject(HttpTestingController);
  });

  function verifier(
    appel: Observable<unknown>,
    method: string,
    url: string,
    corps: unknown = null,
  ) {
    let reponse: unknown;
    appel.subscribe((r) => (reponse = r));
    const requete = http.expectOne({ method, url: URL + url });
    expect(requete.request.body).toEqual(corps);
    requete.flush({ id: 5 });
    expect(reponse).toEqual({ id: 5 });
  }

  it('uses the addresses of docs/API.md', () => {
    const reunion = { date: '2027-03-01', sujet: 'Point', compteRendu: '' };
    const observation = { contenu: 'Bien', recommandation: '' };
    verifier(service.trouverStage(5), 'GET', '/stages/5');
    verifier(service.listerEtapes(5), 'GET', '/stages/5/etapes');
    verifier(service.validerEtape(7), 'PUT', '/etapes/7/validation');
    verifier(service.listerLivrables(5), 'GET', '/stages/5/livrables');
    verifier(service.listerReunions(5), 'GET', '/stages/5/reunions');
    verifier(service.ajouterReunion(5, reunion), 'POST', '/stages/5/reunions', reunion);
    verifier(service.modifierReunion(8, reunion), 'PUT', '/reunions/8', reunion);
    verifier(service.supprimerReunion(8), 'DELETE', '/reunions/8');
    verifier(service.listerObservations(5), 'GET', '/stages/5/observations');
    verifier(
      service.ajouterObservation(5, observation),
      'POST',
      '/stages/5/observations',
      observation,
    );
  });

  it('reads the internship of each student who has one', () => {
    let lignes: unknown;
    service.listerEtudiants().subscribe((r) => (lignes = r));
    const sami = { id: 1, stageId: 5 };
    const leila = { id: 2, stageId: null };
    http.expectOne(URL + '/etudiants').flush([sami, leila]);
    http.expectOne(URL + '/stages/5').flush({ id: 5 });
    expect(lignes).toEqual([
      { etudiant: sami, stage: { id: 5 } },
      { etudiant: leila, stage: null },
    ]);
  });

  it('answers with an empty list when there is no student', () => {
    let lignes: unknown;
    service.listerEtudiants().subscribe((r) => (lignes = r));
    http.expectOne(URL + '/etudiants').flush([]);
    expect(lignes).toEqual([]);
  });
});

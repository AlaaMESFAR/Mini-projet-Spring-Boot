import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Observable } from 'rxjs';

import { appConfig } from '../app.config';
import { API_URL } from '../config';
import { EtudiantService } from './etudiant.service';

const URL = API_URL + '/etudiant';

describe('EtudiantService', () => {
  let service: EtudiantService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [...appConfig.providers, provideHttpClientTesting()],
    });
    service = TestBed.inject(EtudiantService);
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
    const etape = { pourcentage: 50, commentaire: '' };
    const livrable = { titre: 'Rapport', description: '', lien: '' };
    verifier(service.lireStage(), 'GET', '/stage');
    verifier(service.listerEtapes(), 'GET', '/stage/etapes');
    verifier(service.declarerAvancement(7, etape), 'PUT', '/etapes/7', etape);
    verifier(service.listerLivrables(), 'GET', '/stage/livrables');
    verifier(service.deposerLivrable(livrable), 'POST', '/stage/livrables', livrable);
    verifier(service.listerObservations(), 'GET', '/stage/observations');
  });
});

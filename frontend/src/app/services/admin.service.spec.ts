import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Observable } from 'rxjs';

import { appConfig } from '../app.config';
import { API_URL } from '../config';
import { AdminService } from './admin.service';

describe('AdminService', () => {
  const personne = { nom: 'A', prenom: 'B', email: 'a@b.tn', username: 'a', password: 'x' };
  const societe = { nom: 'A', adresse: '', email: '', telephone: '' };
  const stage = {
    sujet: 'S',
    dateDebut: '2027-02-01',
    dateFin: '2027-06-30',
    etudiantId: 1,
    entrepriseId: 2,
  };
  let admin: AdminService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [...appConfig.providers, provideHttpClientTesting()],
    });
    admin = TestBed.inject(AdminService);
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
    const requete = http.expectOne({ method, url: API_URL + '/admin' + url });
    expect(requete.request.body).toEqual(corps);
    requete.flush({ id: 5 });
    expect(reponse).toEqual({ id: 5 });
  }

  it('uses the addresses of docs/API.md', () => {
    verifier(admin.listerEtudiants('1', 'be&n'), 'GET', '/etudiants?page=1&motCle=be%26n');
    verifier(admin.trouverEtudiant(5), 'GET', '/etudiants/5');
    verifier(admin.ajouterEtudiant(personne), 'POST', '/etudiants', personne);
    verifier(admin.modifierEtudiant(5, personne), 'PUT', '/etudiants/5', personne);
    verifier(admin.supprimerEtudiant(5), 'DELETE', '/etudiants/5');
    verifier(admin.affecterEnseignant(5, 7), 'PUT', '/etudiants/5/enseignant', { enseignantId: 7 });

    verifier(admin.listerEnseignants('0', ''), 'GET', '/enseignants?page=0&motCle=');
    verifier(admin.listerTousLesEnseignants(), 'GET', '/enseignants/tous');
    verifier(admin.trouverEnseignant(5), 'GET', '/enseignants/5');
    verifier(admin.ajouterEnseignant(personne), 'POST', '/enseignants', personne);
    verifier(admin.modifierEnseignant(5, personne), 'PUT', '/enseignants/5', personne);
    verifier(admin.supprimerEnseignant(5), 'DELETE', '/enseignants/5');

    verifier(admin.listerStages('0', 'web'), 'GET', '/stages?page=0&motCle=web');
    verifier(admin.trouverStage(5), 'GET', '/stages/5');
    verifier(admin.ajouterStage(stage), 'POST', '/stages', stage);
    verifier(admin.modifierStage(5, stage), 'PUT', '/stages/5', stage);
    verifier(admin.supprimerStage(5), 'DELETE', '/stages/5');
    verifier(admin.listerEtudiantsSansStage(), 'GET', '/etudiants/sans-stage');
    verifier(admin.listerToutesLesEntreprises(), 'GET', '/entreprises/tous');
    verifier(admin.lireStatistiques(), 'GET', '/statistiques');

    verifier(admin.listerEntreprises('0', ''), 'GET', '/entreprises?page=0&motCle=');
    verifier(admin.trouverEntreprise(5), 'GET', '/entreprises/5');
    verifier(admin.ajouterEntreprise(societe), 'POST', '/entreprises', societe);
    verifier(admin.modifierEntreprise(5, societe), 'PUT', '/entreprises/5', societe);
    verifier(admin.supprimerEntreprise(5), 'DELETE', '/entreprises/5');
  });
});

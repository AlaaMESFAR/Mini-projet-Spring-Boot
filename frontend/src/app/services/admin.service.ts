import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { API_URL } from '../config';
import {
  Enseignant,
  Entreprise,
  EntrepriseSaisie,
  Etudiant,
  Page,
  PersonneSaisie,
} from '../models/admin';

const URL = API_URL + '/admin';

// All the requests of the admin space. The interceptor adds the token.
@Injectable({ providedIn: 'root' })
export class AdminService {
  private readonly http = inject(HttpClient);

  // Students

  listerEtudiants(page: string, motCle: string): Observable<Page<Etudiant>> {
    return this.http.get<Page<Etudiant>>(URL + '/etudiants', { params: { page, motCle } });
  }

  trouverEtudiant(id: number): Observable<Etudiant> {
    return this.http.get<Etudiant>(URL + '/etudiants/' + id);
  }

  ajouterEtudiant(donnees: PersonneSaisie): Observable<Etudiant> {
    return this.http.post<Etudiant>(URL + '/etudiants', donnees);
  }

  modifierEtudiant(id: number, donnees: PersonneSaisie): Observable<Etudiant> {
    return this.http.put<Etudiant>(URL + '/etudiants/' + id, donnees);
  }

  supprimerEtudiant(id: number): Observable<void> {
    return this.http.delete<void>(URL + '/etudiants/' + id);
  }

  affecterEnseignant(etudiantId: number, enseignantId: number): Observable<Etudiant> {
    return this.http.put<Etudiant>(URL + '/etudiants/' + etudiantId + '/enseignant', {
      enseignantId,
    });
  }

  // Teachers

  listerEnseignants(page: string, motCle: string): Observable<Page<Enseignant>> {
    return this.http.get<Page<Enseignant>>(URL + '/enseignants', { params: { page, motCle } });
  }

  trouverEnseignant(id: number): Observable<Enseignant> {
    return this.http.get<Enseignant>(URL + '/enseignants/' + id);
  }

  ajouterEnseignant(donnees: PersonneSaisie): Observable<Enseignant> {
    return this.http.post<Enseignant>(URL + '/enseignants', donnees);
  }

  modifierEnseignant(id: number, donnees: PersonneSaisie): Observable<Enseignant> {
    return this.http.put<Enseignant>(URL + '/enseignants/' + id, donnees);
  }

  supprimerEnseignant(id: number): Observable<void> {
    return this.http.delete<void>(URL + '/enseignants/' + id);
  }

  // The full list, for the <select>
  listerTousLesEnseignants(): Observable<Enseignant[]> {
    return this.http.get<Enseignant[]>(URL + '/enseignants/tous');
  }

  // Companies

  listerEntreprises(page: string, motCle: string): Observable<Page<Entreprise>> {
    return this.http.get<Page<Entreprise>>(URL + '/entreprises', { params: { page, motCle } });
  }

  trouverEntreprise(id: number): Observable<Entreprise> {
    return this.http.get<Entreprise>(URL + '/entreprises/' + id);
  }

  ajouterEntreprise(donnees: EntrepriseSaisie): Observable<Entreprise> {
    return this.http.post<Entreprise>(URL + '/entreprises', donnees);
  }

  modifierEntreprise(id: number, donnees: EntrepriseSaisie): Observable<Entreprise> {
    return this.http.put<Entreprise>(URL + '/entreprises/' + id, donnees);
  }

  supprimerEntreprise(id: number): Observable<void> {
    return this.http.delete<void>(URL + '/entreprises/' + id);
  }
}

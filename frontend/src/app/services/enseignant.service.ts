import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { forkJoin, map, Observable, of, switchMap } from 'rxjs';

import { API_URL } from '../config';
import { Etudiant, Stage } from '../models/admin';
import {
  Etape,
  EtudiantAvecStage,
  Livrable,
  Observation,
  ObservationSaisie,
  Reunion,
  ReunionSaisie,
} from '../models/suivi';

const URL = API_URL + '/enseignant';

// All the requests of the teacher space. The API finds the teacher with the token.
@Injectable({ providedIn: 'root' })
export class EnseignantService {
  private readonly http = inject(HttpClient);

  // The list of students gives only the id of each internship, so a second request reads it
  listerEtudiants(): Observable<EtudiantAvecStage[]> {
    return this.http.get<Etudiant[]>(URL + '/etudiants').pipe(
      switchMap((etudiants) =>
        // forkJoin never answers for an empty list
        etudiants.length === 0 ? of([]) : forkJoin(etudiants.map((e) => this.ajouterStage(e))),
      ),
    );
  }

  trouverStage(id: number): Observable<Stage> {
    return this.http.get<Stage>(URL + '/stages/' + id);
  }

  listerEtapes(stageId: number): Observable<Etape[]> {
    return this.http.get<Etape[]>(URL + '/stages/' + stageId + '/etapes');
  }

  validerEtape(id: number): Observable<Etape> {
    return this.http.put<Etape>(URL + '/etapes/' + id + '/validation', null);
  }

  listerLivrables(stageId: number): Observable<Livrable[]> {
    return this.http.get<Livrable[]>(URL + '/stages/' + stageId + '/livrables');
  }

  listerReunions(stageId: number): Observable<Reunion[]> {
    return this.http.get<Reunion[]>(URL + '/stages/' + stageId + '/reunions');
  }

  ajouterReunion(stageId: number, donnees: ReunionSaisie): Observable<Reunion> {
    return this.http.post<Reunion>(URL + '/stages/' + stageId + '/reunions', donnees);
  }

  modifierReunion(id: number, donnees: ReunionSaisie): Observable<Reunion> {
    return this.http.put<Reunion>(URL + '/reunions/' + id, donnees);
  }

  supprimerReunion(id: number): Observable<void> {
    return this.http.delete<void>(URL + '/reunions/' + id);
  }

  listerObservations(stageId: number): Observable<Observation[]> {
    return this.http.get<Observation[]>(URL + '/stages/' + stageId + '/observations');
  }

  ajouterObservation(stageId: number, donnees: ObservationSaisie): Observable<Observation> {
    return this.http.post<Observation>(URL + '/stages/' + stageId + '/observations', donnees);
  }

  private ajouterStage(etudiant: Etudiant): Observable<EtudiantAvecStage> {
    if (etudiant.stageId === null) {
      return of({ etudiant, stage: null });
    }
    return this.trouverStage(etudiant.stageId).pipe(map((stage) => ({ etudiant, stage })));
  }
}

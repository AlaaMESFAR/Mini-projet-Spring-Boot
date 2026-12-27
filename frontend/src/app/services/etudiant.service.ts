import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { API_URL } from '../config';
import { Stage } from '../models/admin';
import { Etape, EtapeSaisie, Livrable, LivrableSaisie, Observation } from '../models/suivi';

const URL = API_URL + '/etudiant';

// All the requests of the student space. No internship id: the API finds it with the token.
@Injectable({ providedIn: 'root' })
export class EtudiantService {
  private readonly http = inject(HttpClient);

  lireStage(): Observable<Stage> {
    return this.http.get<Stage>(URL + '/stage');
  }

  listerEtapes(): Observable<Etape[]> {
    return this.http.get<Etape[]>(URL + '/stage/etapes');
  }

  declarerAvancement(id: number, donnees: EtapeSaisie): Observable<Etape> {
    return this.http.put<Etape>(URL + '/etapes/' + id, donnees);
  }

  listerLivrables(): Observable<Livrable[]> {
    return this.http.get<Livrable[]>(URL + '/stage/livrables');
  }

  deposerLivrable(donnees: LivrableSaisie): Observable<Livrable> {
    return this.http.post<Livrable>(URL + '/stage/livrables', donnees);
  }

  listerObservations(): Observable<Observation[]> {
    return this.http.get<Observation[]>(URL + '/stage/observations');
  }
}

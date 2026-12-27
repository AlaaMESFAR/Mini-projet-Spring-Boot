import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';

import { Stage } from '../../../models/admin';
import { Etape, Livrable, Observation } from '../../../models/suivi';
import { messageErreur } from '../../../services/erreur';
import { EtudiantService } from '../../../services/etudiant.service';

@Component({
  selector: 'app-mon-stage',
  imports: [DatePipe, RouterLink],
  templateUrl: './mon-stage.component.html',
})
export class MonStageComponent {
  private readonly service = inject(EtudiantService);

  // null while waiting for the answer
  readonly stage = signal<Stage | null>(null);
  readonly etapes = signal<Etape[]>([]);
  readonly livrables = signal<Livrable[]>([]);
  readonly observations = signal<Observation[]>([]);

  // "Livrable déposé", sent by the form that brought us here
  readonly message = signal((inject(Router).currentNavigation()?.extras.info as string) ?? '');
  // "Vous n'avez pas encore de stage": a normal situation, not an error
  readonly sansStage = signal('');
  readonly erreur = signal('');

  constructor() {
    // Runs each time the page opens, so after each form the data comes from the API
    forkJoin([
      this.service.lireStage(),
      this.service.listerEtapes(),
      this.service.listerLivrables(),
      this.service.listerObservations(),
    ]).subscribe({
      next: ([stage, etapes, livrables, observations]) => {
        this.stage.set(stage);
        this.etapes.set(etapes);
        this.livrables.set(livrables);
        this.observations.set(observations);
      },
      error: (erreur: HttpErrorResponse) => {
        // On these addresses, 404 has only one meaning: no internship yet
        if (erreur.status === 404) {
          this.sansStage.set(messageErreur(erreur));
        } else {
          this.erreur.set(messageErreur(erreur));
        }
      },
    });
  }
}

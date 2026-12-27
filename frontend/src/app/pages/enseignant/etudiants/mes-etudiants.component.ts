import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { EtudiantAvecStage } from '../../../models/suivi';
import { EnseignantService } from '../../../services/enseignant.service';
import { messageErreur } from '../../../services/erreur';

@Component({
  selector: 'app-mes-etudiants',
  imports: [RouterLink],
  templateUrl: './mes-etudiants.component.html',
})
export class MesEtudiantsComponent {
  // null while waiting for the answer
  readonly lignes = signal<EtudiantAvecStage[] | null>(null);
  readonly erreur = signal('');

  constructor() {
    inject(EnseignantService)
      .listerEtudiants()
      .subscribe({
        next: (lignes) => this.lignes.set(lignes),
        error: (erreur: HttpErrorResponse) => this.erreur.set(messageErreur(erreur)),
      });
  }
}

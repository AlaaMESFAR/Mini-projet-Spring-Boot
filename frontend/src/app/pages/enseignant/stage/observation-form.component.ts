import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';

import {
  erreurDuChamp,
  messageErreur,
  ouvrirPageErreur,
  placerErreurs,
} from '../../../services/erreur';
import { EnseignantService } from '../../../services/enseignant.service';

@Component({
  selector: 'app-observation-form',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './observation-form.component.html',
})
export class ObservationFormComponent {
  private readonly service = inject(EnseignantService);
  private readonly router = inject(Router);

  // From the URL /enseignant/stages/5/observations/ajouter
  readonly stageId = Number(inject(ActivatedRoute).snapshot.paramMap.get('stageId'));

  // false while the page is loading
  readonly pret = signal(false);
  readonly etudiantNom = signal('');
  readonly erreur = signal('');
  readonly enCours = signal(false);

  readonly formulaire = new FormGroup({
    contenu: new FormControl('', { nonNullable: true, validators: Validators.required }),
    recommandation: new FormControl(''),
  });

  constructor() {
    this.service
      .trouverStage(this.stageId)
      // If the user has left the page, the answer is ignored
      .pipe(takeUntilDestroyed())
      .subscribe({
        next: (stage) => {
          this.etudiantNom.set(stage.etudiantNom);
          this.pret.set(true);
        },
        error: (erreur: HttpErrorResponse) => {
          if (!ouvrirPageErreur(this.router, erreur)) {
            this.erreur.set(messageErreur(erreur));
          }
        },
      });
  }

  enregistrer(): void {
    if (this.formulaire.invalid) {
      // Shows the errors of the fields that were never visited
      this.formulaire.markAllAsTouched();
      return;
    }
    this.erreur.set('');
    this.enCours.set(true);

    this.service.ajouterObservation(this.stageId, this.formulaire.getRawValue()).subscribe({
      next: () =>
        this.router.navigate(['/enseignant/stages', this.stageId], { info: 'Observation ajoutée' }),
      error: (erreur: HttpErrorResponse) => {
        this.erreur.set(placerErreurs(this.formulaire, erreur));
        this.enCours.set(false);
      },
    });
  }

  erreurDe(champ: string): string {
    return erreurDuChamp(this.formulaire, champ);
  }
}

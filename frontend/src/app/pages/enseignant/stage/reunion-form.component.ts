import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';

import {
  erreurDuChamp,
  messageErreur,
  ouvrirPageErreur,
  ouvrirPageIntrouvable,
  placerErreurs,
} from '../../../services/erreur';
import { EnseignantService } from '../../../services/enseignant.service';

// The same form adds and edits
@Component({
  selector: 'app-reunion-form',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './reunion-form.component.html',
})
export class ReunionFormComponent {
  private readonly service = inject(EnseignantService);
  private readonly router = inject(Router);
  private readonly params = inject(ActivatedRoute).snapshot.paramMap;

  // From the URL /enseignant/stages/5/reunions/8/modifier. id is null when adding.
  readonly stageId = Number(this.params.get('stageId'));
  readonly id = this.params.has('id') ? Number(this.params.get('id')) : null;

  // false while the page is loading
  readonly pret = signal(false);
  readonly etudiantNom = signal('');
  readonly erreur = signal('');
  readonly enCours = signal(false);

  readonly formulaire = new FormGroup({
    date: new FormControl('', { nonNullable: true, validators: Validators.required }),
    sujet: new FormControl('', { nonNullable: true, validators: Validators.required }),
    compteRendu: new FormControl(''),
  });

  constructor() {
    // The API has no address for one meeting, so we look for it in the list of the internship
    forkJoin([this.service.trouverStage(this.stageId), this.service.listerReunions(this.stageId)])
      // If the user has left the page, the answer is ignored
      .pipe(takeUntilDestroyed())
      .subscribe({
        next: ([stage, reunions]) => {
          const reunion = reunions.find((r) => r.id === this.id);
          if (this.id !== null && !reunion) {
            ouvrirPageIntrouvable(this.router);
            return;
          }
          this.formulaire.patchValue(reunion ?? {});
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

    const donnees = this.formulaire.getRawValue();
    const requete =
      this.id === null
        ? this.service.ajouterReunion(this.stageId, donnees)
        : this.service.modifierReunion(this.id, donnees);
    const info = this.id === null ? 'Réunion ajoutée' : 'Réunion modifiée';

    requete.subscribe({
      next: () => this.router.navigate(['/enseignant/stages', this.stageId], { info }),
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

import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';

import {
  erreurDuChamp,
  messageErreur,
  ouvrirPageIntrouvable,
  placerErreurs,
} from '../../../services/erreur';
import { EtudiantService } from '../../../services/etudiant.service';

@Component({
  selector: 'app-etape-form',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './etape-form.component.html',
})
export class EtapeFormComponent {
  private readonly service = inject(EtudiantService);
  private readonly router = inject(Router);

  // From the URL /etudiant/stage/etapes/5
  private readonly id = Number(inject(ActivatedRoute).snapshot.paramMap.get('id'));

  // false while the page is loading
  readonly pret = signal(false);
  readonly libelle = signal('');
  readonly erreur = signal('');
  readonly enCours = signal(false);

  readonly formulaire = new FormGroup({
    pourcentage: new FormControl<number | null>(null, [
      Validators.required,
      Validators.min(0),
      Validators.max(100),
      // A whole number: the API would cut 99.5 to 99 without a message
      Validators.pattern(/^-?\d+$/),
    ]),
    commentaire: new FormControl(''),
  });

  constructor() {
    // The API has no address for one step, so we look for it in the list
    this.service
      .listerEtapes()
      // If the user has left the page, the answer is ignored
      .pipe(takeUntilDestroyed())
      .subscribe({
        next: (etapes) => {
          const etape = etapes.find((e) => e.id === this.id);
          if (!etape) {
            ouvrirPageIntrouvable(this.router);
            return;
          }
          this.formulaire.patchValue(etape);
          this.libelle.set(etape.libelle);
          this.pret.set(true);
        },
        error: (erreur: HttpErrorResponse) => this.erreur.set(messageErreur(erreur)),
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

    this.service.declarerAvancement(this.id, this.formulaire.getRawValue()).subscribe({
      next: () => this.router.navigate(['/etudiant/stage'], { info: 'Avancement enregistré' }),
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

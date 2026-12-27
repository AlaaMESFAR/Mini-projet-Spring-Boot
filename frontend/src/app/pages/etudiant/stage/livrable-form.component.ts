import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { erreurDuChamp, placerErreurs } from '../../../services/erreur';
import { EtudiantService } from '../../../services/etudiant.service';

@Component({
  selector: 'app-livrable-form',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './livrable-form.component.html',
})
export class LivrableFormComponent {
  private readonly service = inject(EtudiantService);
  private readonly router = inject(Router);

  readonly erreur = signal('');
  readonly enCours = signal(false);

  readonly formulaire = new FormGroup({
    titre: new FormControl('', { nonNullable: true, validators: Validators.required }),
    description: new FormControl(''),
    // The API checks that it starts with http:// or https://
    lien: new FormControl(''),
  });

  enregistrer(): void {
    if (this.formulaire.invalid) {
      // Shows the errors of the fields that were never visited
      this.formulaire.markAllAsTouched();
      return;
    }
    this.erreur.set('');
    this.enCours.set(true);

    this.service.deposerLivrable(this.formulaire.getRawValue()).subscribe({
      next: () => this.router.navigate(['/etudiant/stage'], { info: 'Livrable déposé' }),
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

import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';

import { AdminService } from '../../../services/admin.service';
import { erreurDuChamp, messageErreur, placerErreurs } from '../../../services/erreur';

// The same form adds and edits
@Component({
  selector: 'app-enseignant-form',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './enseignant-form.component.html',
})
export class EnseignantFormComponent {
  private readonly admin = inject(AdminService);
  private readonly router = inject(Router);

  // From the URL /admin/enseignants/5/modifier. null when adding.
  private readonly idURL = inject(ActivatedRoute).snapshot.paramMap.get('id');
  readonly id = this.idURL === null ? null : Number(this.idURL);

  // false while the teacher to edit is loading
  readonly pret = signal(false);
  readonly erreur = signal('');
  readonly enCours = signal(false);

  readonly formulaire = new FormGroup({
    nom: new FormControl('', { nonNullable: true, validators: Validators.required }),
    prenom: new FormControl('', { nonNullable: true, validators: Validators.required }),
    email: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.email],
    }),
    username: new FormControl('', { nonNullable: true, validators: Validators.required }),
    password: new FormControl('', { nonNullable: true }),
  });

  constructor() {
    if (this.id === null) {
      // Only a new account needs a password
      this.formulaire.controls.password.addValidators(Validators.required);
      this.pret.set(true);
    } else {
      // The username never changes
      this.formulaire.controls.username.disable();
      this.remplir(this.id);
    }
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
        ? this.admin.ajouterEnseignant(donnees)
        : this.admin.modifierEnseignant(this.id, donnees);

    requete.subscribe({
      next: () => {
        const info = this.id === null ? 'Enseignant ajouté' : 'Enseignant modifié';
        this.router.navigate(['/admin/enseignants'], { info });
      },
      error: (erreur: HttpErrorResponse) => {
        // Everything stays in the form, except the password
        this.formulaire.controls.password.reset();
        this.erreur.set(placerErreurs(this.formulaire, erreur));
        this.enCours.set(false);
      },
    });
  }

  erreurDe(champ: string): string {
    return erreurDuChamp(this.formulaire, champ);
  }

  private remplir(id: number): void {
    this.admin.trouverEnseignant(id).subscribe({
      next: (enseignant) => {
        this.formulaire.patchValue(enseignant);
        this.pret.set(true);
      },
      error: (erreur: HttpErrorResponse) => this.erreur.set(messageErreur(erreur)),
    });
  }
}

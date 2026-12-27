import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';

import { AdminService } from '../../../services/admin.service';
import { erreurDuChamp, messageErreur, placerErreurs } from '../../../services/erreur';

// The same form adds and edits
@Component({
  selector: 'app-entreprise-form',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './entreprise-form.component.html',
})
export class EntrepriseFormComponent {
  private readonly admin = inject(AdminService);
  private readonly router = inject(Router);

  // From the URL /admin/entreprises/5/modifier. null when adding.
  private readonly idURL = inject(ActivatedRoute).snapshot.paramMap.get('id');
  readonly id = this.idURL === null ? null : Number(this.idURL);

  // false while the company to edit is loading
  readonly pret = signal(false);
  readonly erreur = signal('');
  readonly enCours = signal(false);

  readonly formulaire = new FormGroup({
    nom: new FormControl('', { nonNullable: true, validators: Validators.required }),
    adresse: new FormControl(''),
    email: new FormControl('', Validators.email),
    telephone: new FormControl(''),
  });

  constructor() {
    if (this.id === null) {
      this.pret.set(true);
    } else {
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
        ? this.admin.ajouterEntreprise(donnees)
        : this.admin.modifierEntreprise(this.id, donnees);

    requete.subscribe({
      next: () => {
        const info = this.id === null ? 'Entreprise ajoutée' : 'Entreprise modifiée';
        this.router.navigate(['/admin/entreprises'], { info });
      },
      error: (erreur: HttpErrorResponse) => {
        this.erreur.set(placerErreurs(this.formulaire, erreur));
        this.enCours.set(false);
      },
    });
  }

  erreurDe(champ: string): string {
    return erreurDuChamp(this.formulaire, champ);
  }

  private remplir(id: number): void {
    this.admin.trouverEntreprise(id).subscribe({
      next: (entreprise) => {
        this.formulaire.patchValue(entreprise);
        this.pret.set(true);
      },
      error: (erreur: HttpErrorResponse) => this.erreur.set(messageErreur(erreur)),
    });
  }
}

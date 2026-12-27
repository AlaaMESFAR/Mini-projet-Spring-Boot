import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';

import { Entreprise, Etudiant } from '../../../models/admin';
import { AdminService } from '../../../services/admin.service';
import { erreurDuChamp, messageErreur, placerErreurs } from '../../../services/erreur';

// The same form adds and edits
@Component({
  selector: 'app-stage-form',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './stage-form.component.html',
})
export class StageFormComponent {
  private readonly admin = inject(AdminService);
  private readonly router = inject(Router);

  // From the URL /admin/stages/5/modifier. null when adding.
  private readonly idURL = inject(ActivatedRoute).snapshot.paramMap.get('id');
  readonly id = this.idURL === null ? null : Number(this.idURL);

  // The two <select>. When editing, only the name of the student is shown.
  readonly etudiants = signal<Etudiant[]>([]);
  readonly entreprises = signal<Entreprise[]>([]);
  readonly etudiantNom = signal('');

  // false while the lists are loading
  readonly pret = signal(false);
  readonly erreur = signal('');
  readonly enCours = signal(false);

  // An internship cannot be added without a free student and a company
  readonly manqueEtudiant = computed(() => this.id === null && this.etudiants().length === 0);
  readonly manqueEntreprise = computed(() => this.entreprises().length === 0);

  readonly formulaire = new FormGroup({
    sujet: new FormControl('', { nonNullable: true, validators: Validators.required }),
    dateDebut: new FormControl('', { nonNullable: true, validators: Validators.required }),
    dateFin: new FormControl('', { nonNullable: true, validators: Validators.required }),
    etudiantId: new FormControl<number | null>(null, Validators.required),
    entrepriseId: new FormControl<number | null>(null, Validators.required),
  });

  constructor() {
    if (this.id === null) {
      this.preparerAjout();
    } else {
      this.preparerEdition(this.id);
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
        ? this.admin.ajouterStage(donnees)
        : this.admin.modifierStage(this.id, donnees);

    requete.subscribe({
      next: () => {
        const info = this.id === null ? 'Stage ajouté avec ses quatre étapes' : 'Stage modifié';
        this.router.navigate(['/admin/stages'], { info });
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

  // forkJoin waits for both answers
  private preparerAjout(): void {
    forkJoin([
      this.admin.listerEtudiantsSansStage(),
      this.admin.listerToutesLesEntreprises(),
    ]).subscribe({
      next: ([etudiants, entreprises]) => {
        this.etudiants.set(etudiants);
        this.entreprises.set(entreprises);
        this.pret.set(true);
      },
      error: (erreur: HttpErrorResponse) => this.erreur.set(messageErreur(erreur)),
    });
  }

  private preparerEdition(id: number): void {
    forkJoin([this.admin.trouverStage(id), this.admin.listerToutesLesEntreprises()]).subscribe({
      next: ([stage, entreprises]) => {
        this.formulaire.patchValue(stage);
        this.etudiantNom.set(stage.etudiantNom);
        this.entreprises.set(entreprises);
        this.pret.set(true);
      },
      error: (erreur: HttpErrorResponse) => this.erreur.set(messageErreur(erreur)),
    });
  }
}

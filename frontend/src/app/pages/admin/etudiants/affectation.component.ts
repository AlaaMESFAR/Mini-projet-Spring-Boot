import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';

import { Enseignant, Etudiant } from '../../../models/admin';
import { AdminService } from '../../../services/admin.service';
import { erreurDuChamp, messageErreur, placerErreurs } from '../../../services/erreur';

@Component({
  selector: 'app-affectation',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './affectation.component.html',
})
export class AffectationComponent {
  private readonly admin = inject(AdminService);
  private readonly router = inject(Router);
  private readonly id = Number(inject(ActivatedRoute).snapshot.paramMap.get('id'));

  readonly etudiant = signal<Etudiant | null>(null);
  readonly enseignants = signal<Enseignant[]>([]);
  readonly erreur = signal('');
  readonly enCours = signal(false);

  readonly formulaire = new FormGroup({
    enseignantId: new FormControl<number | null>(null, Validators.required),
  });

  constructor() {
    // forkJoin waits for both answers
    forkJoin([
      this.admin.trouverEtudiant(this.id),
      this.admin.listerTousLesEnseignants(),
    ]).subscribe({
      next: ([etudiant, enseignants]) => {
        this.enseignants.set(enseignants);
        this.formulaire.setValue({ enseignantId: etudiant.enseignantId });
        this.etudiant.set(etudiant);
      },
      error: (erreur: HttpErrorResponse) => this.erreur.set(messageErreur(erreur)),
    });
  }

  enregistrer(): void {
    const enseignantId = this.formulaire.value.enseignantId;
    if (!enseignantId) {
      this.formulaire.markAllAsTouched();
      return;
    }
    this.erreur.set('');
    this.enCours.set(true);
    this.admin.affecterEnseignant(this.id, enseignantId).subscribe({
      next: () => this.router.navigate(['/admin/etudiants'], { info: 'Enseignant affecté' }),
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

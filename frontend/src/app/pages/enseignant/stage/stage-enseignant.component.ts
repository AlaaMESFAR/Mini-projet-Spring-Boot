import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { forkJoin, Observable } from 'rxjs';

import { Stage } from '../../../models/admin';
import { Etape, Livrable, Observation, Reunion } from '../../../models/suivi';
import { EnseignantService } from '../../../services/enseignant.service';
import { messageErreur, ouvrirPageErreur } from '../../../services/erreur';

@Component({
  selector: 'app-stage-enseignant',
  imports: [DatePipe, RouterLink],
  templateUrl: './stage-enseignant.component.html',
})
export class StageEnseignantComponent {
  private readonly service = inject(EnseignantService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  // From the URL /enseignant/stages/5
  private readonly id = Number(inject(ActivatedRoute).snapshot.paramMap.get('id'));

  // null while waiting for the first answer
  readonly stage = signal<Stage | null>(null);
  readonly etapes = signal<Etape[]>([]);
  readonly livrables = signal<Livrable[]>([]);
  readonly reunions = signal<Reunion[]>([]);
  readonly observations = signal<Observation[]>([]);

  // "Réunion ajoutée", sent by the form that brought us here
  readonly message = signal((this.router.currentNavigation()?.extras.info as string) ?? '');
  readonly erreur = signal('');
  readonly enCours = signal(false);

  constructor() {
    this.charger();
  }

  valider(etape: Etape): void {
    this.envoyer(this.service.validerEtape(etape.id), 'Étape validée');
  }

  supprimer(reunion: Reunion): void {
    if (confirm('Supprimer cette réunion ?')) {
      this.envoyer(this.service.supprimerReunion(reunion.id), 'Réunion supprimée');
    }
  }

  // Sends a change, then reads everything again, even after a refusal
  private envoyer(requete: Observable<unknown>, message: string): void {
    this.enCours.set(true);
    requete.subscribe({
      next: () => this.afficher(message, ''),
      error: (erreur: HttpErrorResponse) => this.afficher('', messageErreur(erreur)),
    });
  }

  private afficher(message: string, erreur: string): void {
    this.message.set(message);
    this.erreur.set(erreur);
    // The messages are at the top of the page
    window.scrollTo(0, 0);
    this.charger();
  }

  // forkJoin waits for the five answers. One refusal is enough to stop.
  private charger(): void {
    forkJoin([
      this.service.trouverStage(this.id),
      this.service.listerEtapes(this.id),
      this.service.listerLivrables(this.id),
      this.service.listerReunions(this.id),
      this.service.listerObservations(this.id),
    ])
      // If the user has left the page, the answer is ignored
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: ([stage, etapes, livrables, reunions, observations]) => {
          this.stage.set(stage);
          this.etapes.set(etapes);
          this.livrables.set(livrables);
          this.reunions.set(reunions);
          this.observations.set(observations);
          this.enCours.set(false);
        },
        error: (erreur: HttpErrorResponse) => {
          this.enCours.set(false);
          // 403: "Accès interdit", 404: "Page introuvable"
          if (!ouvrirPageErreur(this.router, erreur)) {
            this.erreur.set(messageErreur(erreur));
          }
        },
      });
  }
}

import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Subscription } from 'rxjs';

import { Stage, Page } from '../../../models/admin';
import { AdminService } from '../../../services/admin.service';
import { messageErreur } from '../../../services/erreur';

const CONFIRMATION =
  'Supprimer ce stage ? Ses étapes, réunions, observations et livrables seront aussi supprimés.';

@Component({
  selector: 'app-stages',
  imports: [DatePipe, ReactiveFormsModule, RouterLink],
  templateUrl: './stages.component.html',
})
export class StagesComponent {
  private readonly admin = inject(AdminService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  // null while waiting for the answer
  readonly resultat = signal<Page<Stage> | null>(null);
  readonly message = signal('');
  readonly erreur = signal('');

  // [0, 1, 2] for three pages
  readonly pages = computed(() => [...Array(this.resultat()?.totalPages ?? 0).keys()]);

  // The page and the search are in the URL, so a refresh keeps them
  private page = '0';
  motCle = '';
  readonly recherche = new FormGroup({ motCle: new FormControl('', { nonNullable: true }) });

  private requete?: Subscription;

  constructor() {
    // Runs at the start, then each time ?page= or ?motCle= changes
    this.route.queryParamMap.pipe(takeUntilDestroyed()).subscribe((params) => {
      this.page = params.get('page') ?? '0';
      this.motCle = params.get('motCle') ?? '';
      this.recherche.setValue({ motCle: this.motCle });
      // "Stage ajouté...", sent by the form that brought us here
      this.message.set((this.router.currentNavigation()?.extras.info as string) ?? '');
      this.charger();
    });
  }

  chercher(): void {
    this.router.navigate([], { queryParams: this.recherche.value });
  }

  supprimer(stage: Stage): void {
    if (!confirm(CONFIRMATION)) {
      return;
    }
    this.admin.supprimerStage(stage.id).subscribe({
      next: () => {
        this.message.set('Stage supprimé');
        // If this page is now empty, the API gives the previous one
        this.charger();
      },
      error: (erreur: HttpErrorResponse) => {
        this.message.set('');
        this.erreur.set(messageErreur(erreur));
      },
    });
  }

  private charger(): void {
    // An old slow answer must not replace the new one
    this.requete?.unsubscribe();
    this.resultat.set(null);
    this.erreur.set('');
    this.requete = this.admin.listerStages(this.page, this.motCle).subscribe({
      next: (resultat) => this.resultat.set(resultat),
      error: (erreur: HttpErrorResponse) => this.erreur.set(messageErreur(erreur)),
    });
  }
}

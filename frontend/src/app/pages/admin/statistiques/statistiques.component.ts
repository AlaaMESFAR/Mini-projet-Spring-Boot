import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';

import { Statistiques } from '../../../models/admin';
import { AdminService } from '../../../services/admin.service';
import { messageErreur } from '../../../services/erreur';

// All the numbers are calculated by the backend
@Component({
  selector: 'app-statistiques',
  templateUrl: './statistiques.component.html',
})
export class StatistiquesComponent {
  readonly statistiques = signal<Statistiques | null>(null);
  readonly erreur = signal('');

  constructor() {
    inject(AdminService)
      .lireStatistiques()
      .subscribe({
        next: (statistiques) => this.statistiques.set(statistiques),
        error: (erreur: HttpErrorResponse) => this.erreur.set(messageErreur(erreur)),
      });
  }
}

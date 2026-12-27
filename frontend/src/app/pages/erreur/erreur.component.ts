import { Component, inject } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';

// One page for "Accès interdit" and "Page introuvable": the texts are in app.routes.ts
@Component({
  selector: 'app-erreur',
  imports: [RouterLink],
  template: `
    <div class="card col-md-6 offset-md-3">
      <div class="card-header">{{ route.title }}</div>
      <div class="card-body">
        <p>{{ route.data['message'] }}</p>
        <a class="btn btn-primary" routerLink="/">Retour à l'accueil</a>
      </div>
    </div>
  `,
})
export class ErreurComponent {
  readonly route = inject(ActivatedRoute).snapshot;
}

import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';

import { AuthService } from '../../services/auth.service';
import { messageErreur } from '../../services/erreur';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule],
  templateUrl: './login.component.html',
})
export class LoginComponent {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  // Why the user is here: "deconnexion", "expiration", or null
  readonly raison = signal(inject(ActivatedRoute).snapshot.queryParamMap.get('raison'));
  readonly erreur = signal('');
  readonly enCours = signal(false);

  readonly formulaire = new FormGroup({
    username: new FormControl('', { nonNullable: true, validators: Validators.required }),
    password: new FormControl('', { nonNullable: true, validators: Validators.required }),
  });

  seConnecter(): void {
    // A new try: the old messages disappear
    this.raison.set(null);
    this.erreur.set('');
    this.enCours.set(true);
    this.auth.login(this.formulaire.getRawValue()).subscribe({
      next: () => this.router.navigateByUrl(this.auth.accueil()),
      error: (erreur: HttpErrorResponse) => {
        this.erreur.set(messageErreur(erreur));
        this.enCours.set(false);
      },
    });
  }
}

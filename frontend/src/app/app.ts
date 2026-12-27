import { Component, inject } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';

import { AuthService } from './services/auth.service';

// The layout: menu, current page, footer
@Component({
  selector: 'app-root',
  imports: [RouterLink, RouterOutlet],
  templateUrl: './app.html',
})
export class App {
  private readonly auth = inject(AuthService);

  readonly session = this.auth.session;

  quitter(): void {
    if (confirm('Voulez-vous vraiment quitter ?')) {
      this.auth.logout();
    }
  }
}

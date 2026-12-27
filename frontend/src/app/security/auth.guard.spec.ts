import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';

import { appConfig } from '../app.config';
import { AuthService } from '../services/auth.service';
import { Role } from '../models/auth';

const ESPACES: Record<Role, string> = {
  ADMIN: '/admin/accueil',
  ENSEIGNANT: '/enseignant/accueil',
  ETUDIANT: '/etudiant/accueil',
};
const ROLES = Object.keys(ESPACES) as Role[];

// With the real routes, so a space without its guard makes these tests fail
describe('authGuard', () => {
  let harness: RouterTestingHarness;

  beforeEach(async () => {
    sessionStorage.clear();
    TestBed.configureTestingModule({ providers: appConfig.providers });
    harness = await RouterTestingHarness.create();
  });

  async function ouvrir(url: string, role: Role | null): Promise<string> {
    TestBed.inject(AuthService).session.set(role && { token: 'faux-token', username: 'x', role });
    await harness.navigateByUrl(url);
    return TestBed.inject(Router).url;
  }

  it('sends an unknown visitor to the login', async () => {
    for (const url of [...Object.values(ESPACES), '/admin', '/']) {
      expect(await ouvrir(url, null)).toBe('/login');
    }
  });

  it('opens a space only for its own role', async () => {
    for (const role of ROLES) {
      for (const espace of ROLES) {
        expect(await ouvrir(ESPACES[espace], role)).toBe(
          role === espace ? ESPACES[espace] : '/interdit',
        );
      }
    }
    expect(harness.routeNativeElement?.textContent).toContain('Espace étudiant');
  });

  it('sends / to the space of the role', async () => {
    for (const role of ROLES) {
      expect(await ouvrir('/', role)).toBe(ESPACES[role]);
    }
  });

  it('shows a simple page for an unknown URL', async () => {
    for (const url of ['/nimporte', '/admin/nimporte']) {
      await ouvrir(url, 'ADMIN');
      expect(harness.routeNativeElement?.textContent).toContain('Page introuvable');
    }
  });
});

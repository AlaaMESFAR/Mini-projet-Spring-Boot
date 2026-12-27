import { TestBed } from '@angular/core/testing';

import { App } from './app';
import { appConfig } from './app.config';
import { Role } from './models/auth';
import { AuthService } from './services/auth.service';

const LIENS: Record<Role, string[]> = {
  ADMIN: ['Administration', 'Étudiants', 'Enseignants', 'Entreprises', 'Stages', 'Statistiques'],
  ENSEIGNANT: ['Espace enseignant', 'Mes étudiants'],
  ETUDIANT: ['Espace étudiant', 'Mon stage'],
};

describe('App', () => {
  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({ providers: appConfig.providers });
  });

  it('shows no menu before the login', async () => {
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    expect(fixture.nativeElement.querySelector('nav')).toBeNull();
  });

  it('shows each role only its own menu', async () => {
    const fixture = TestBed.createComponent(App);
    for (const role of Object.keys(LIENS) as Role[]) {
      TestBed.inject(AuthService).session.set({ token: 'faux-token', username: 'x', role });
      await fixture.whenStable();
      const liens = [...fixture.nativeElement.querySelectorAll('nav a')].map((a) => a.textContent);
      expect(liens).toEqual(LIENS[role]);
    }
  });
});

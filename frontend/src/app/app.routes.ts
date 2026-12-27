import { inject } from '@angular/core';
import { Routes } from '@angular/router';

import { AccueilAdminComponent } from './pages/admin/accueil-admin.component';
import { AccueilEnseignantComponent } from './pages/enseignant/accueil-enseignant.component';
import { ErreurComponent } from './pages/erreur/erreur.component';
import { AccueilEtudiantComponent } from './pages/etudiant/accueil-etudiant.component';
import { LoginComponent } from './pages/login/login.component';
import { authGuard } from './security/auth.guard';
import { AuthService } from './services/auth.service';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: () => inject(AuthService).accueil() },
  { path: 'login', component: LoginComponent, title: 'Authentification' },
  {
    path: 'admin',
    canActivateChild: [authGuard],
    data: { role: 'ADMIN' },
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'accueil' },
      { path: 'accueil', component: AccueilAdminComponent, title: 'Espace administrateur' },
    ],
  },
  {
    path: 'enseignant',
    canActivateChild: [authGuard],
    data: { role: 'ENSEIGNANT' },
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'accueil' },
      { path: 'accueil', component: AccueilEnseignantComponent, title: 'Espace enseignant' },
    ],
  },
  {
    path: 'etudiant',
    canActivateChild: [authGuard],
    data: { role: 'ETUDIANT' },
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'accueil' },
      { path: 'accueil', component: AccueilEtudiantComponent, title: 'Espace étudiant' },
    ],
  },
  {
    path: 'interdit',
    component: ErreurComponent,
    title: 'Accès interdit',
    data: { message: "Vous n'avez pas le droit d'accéder à cette page ou à ces données." },
  },
  // Always last: every URL that matched nothing above
  {
    path: '**',
    component: ErreurComponent,
    title: 'Page introuvable',
    data: { message: "Cette page ou cet élément n'existe pas, ou a été supprimé." },
  },
];

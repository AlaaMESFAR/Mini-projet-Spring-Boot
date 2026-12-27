import { inject } from '@angular/core';
import { Routes } from '@angular/router';

import { AccueilAdminComponent } from './pages/admin/accueil-admin.component';
import { AffectationComponent } from './pages/admin/etudiants/affectation.component';
import { EtudiantFormComponent } from './pages/admin/etudiants/etudiant-form.component';
import { EtudiantsComponent } from './pages/admin/etudiants/etudiants.component';
import { StageFormComponent } from './pages/admin/stages/stage-form.component';
import { StagesComponent } from './pages/admin/stages/stages.component';
import { StatistiquesComponent } from './pages/admin/statistiques/statistiques.component';
import { EnseignantFormComponent } from './pages/admin/enseignants/enseignant-form.component';
import { EnseignantsComponent } from './pages/admin/enseignants/enseignants.component';
import { EntrepriseFormComponent } from './pages/admin/entreprises/entreprise-form.component';
import { EntreprisesComponent } from './pages/admin/entreprises/entreprises.component';
import { AccueilEnseignantComponent } from './pages/enseignant/accueil-enseignant.component';
import { MesEtudiantsComponent } from './pages/enseignant/etudiants/mes-etudiants.component';
import { ObservationFormComponent } from './pages/enseignant/stage/observation-form.component';
import { ReunionFormComponent } from './pages/enseignant/stage/reunion-form.component';
import { StageEnseignantComponent } from './pages/enseignant/stage/stage-enseignant.component';
import { ErreurComponent } from './pages/erreur/erreur.component';
import { AccueilEtudiantComponent } from './pages/etudiant/accueil-etudiant.component';
import { EtapeFormComponent } from './pages/etudiant/stage/etape-form.component';
import { LivrableFormComponent } from './pages/etudiant/stage/livrable-form.component';
import { MonStageComponent } from './pages/etudiant/stage/mon-stage.component';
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
      { path: 'etudiants', component: EtudiantsComponent, title: 'Étudiants' },
      { path: 'etudiants/ajouter', component: EtudiantFormComponent, title: 'Ajouter un étudiant' },
      {
        path: 'etudiants/:id/modifier',
        component: EtudiantFormComponent,
        title: 'Modifier un étudiant',
      },
      {
        path: 'etudiants/:id/affectation',
        component: AffectationComponent,
        title: 'Affecter un enseignant',
      },
      { path: 'enseignants', component: EnseignantsComponent, title: 'Enseignants' },
      {
        path: 'enseignants/ajouter',
        component: EnseignantFormComponent,
        title: 'Ajouter un enseignant',
      },
      {
        path: 'enseignants/:id/modifier',
        component: EnseignantFormComponent,
        title: 'Modifier un enseignant',
      },
      { path: 'entreprises', component: EntreprisesComponent, title: 'Entreprises' },
      {
        path: 'entreprises/ajouter',
        component: EntrepriseFormComponent,
        title: 'Ajouter une entreprise',
      },
      {
        path: 'entreprises/:id/modifier',
        component: EntrepriseFormComponent,
        title: 'Modifier une entreprise',
      },
      { path: 'stages', component: StagesComponent, title: 'Stages' },
      { path: 'stages/ajouter', component: StageFormComponent, title: 'Ajouter un stage' },
      { path: 'stages/:id/modifier', component: StageFormComponent, title: 'Modifier un stage' },
      { path: 'statistiques', component: StatistiquesComponent, title: 'Statistiques' },
    ],
  },
  {
    path: 'enseignant',
    canActivateChild: [authGuard],
    data: { role: 'ENSEIGNANT' },
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'accueil' },
      { path: 'accueil', component: AccueilEnseignantComponent, title: 'Espace enseignant' },
      { path: 'etudiants', component: MesEtudiantsComponent, title: 'Mes étudiants' },
      { path: 'stages/:id', component: StageEnseignantComponent, title: 'Stage' },
      {
        path: 'stages/:stageId/reunions/ajouter',
        component: ReunionFormComponent,
        title: 'Ajouter une réunion',
      },
      {
        path: 'stages/:stageId/reunions/:id/modifier',
        component: ReunionFormComponent,
        title: 'Modifier une réunion',
      },
      {
        path: 'stages/:stageId/observations/ajouter',
        component: ObservationFormComponent,
        title: 'Ajouter une observation',
      },
    ],
  },
  {
    path: 'etudiant',
    canActivateChild: [authGuard],
    data: { role: 'ETUDIANT' },
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'accueil' },
      { path: 'accueil', component: AccueilEtudiantComponent, title: 'Espace étudiant' },
      { path: 'stage', component: MonStageComponent, title: 'Mon stage' },
      { path: 'stage/etapes/:id', component: EtapeFormComponent, title: "Déclarer l'avancement" },
      {
        path: 'stage/livrables/ajouter',
        component: LivrableFormComponent,
        title: 'Déposer un livrable',
      },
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

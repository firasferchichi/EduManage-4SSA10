import { Routes } from '@angular/router';
import { roleGuard } from './core/role.guard';

const ALL = ['ADMIN', 'ENSEIGNANT', 'ETUDIANT', 'BIBLIOTHECAIRE'];

export const routes: Routes = [
  { path: '', loadComponent: () => import('./pages/dashboard.component').then((m) => m.DashboardComponent) },
  { path: 'profil', loadComponent: () => import('./pages/users/profile.component').then((m) => m.ProfileComponent) },

  // user-service
  { path: 'utilisateurs', canActivate: [roleGuard], data: { roles: ['ADMIN'] },
    loadComponent: () => import('./pages/users/users.component').then((m) => m.UsersComponent) },

  // reclamation-service
  { path: 'reclamations', canActivate: [roleGuard], data: { roles: ['ETUDIANT', 'ENSEIGNANT'] },
    loadComponent: () => import('./pages/reclamations/mes-reclamations.component').then((m) => m.MesReclamationsComponent) },
  { path: 'reclamations/gestion', canActivate: [roleGuard], data: { roles: ['ADMIN'] },
    loadComponent: () => import('./pages/reclamations/gestion-reclamations.component').then((m) => m.GestionReclamationsComponent) },

  // cours-service
  { path: 'cours', canActivate: [roleGuard], data: { roles: ALL },
    loadComponent: () => import('./pages/cours/cours.component').then((m) => m.CoursComponent) },
  { path: 'seances', canActivate: [roleGuard], data: { roles: ALL },
    loadComponent: () => import('./pages/cours/seances.component').then((m) => m.SeancesComponent) },
  { path: 'salles', canActivate: [roleGuard], data: { roles: ALL },
    loadComponent: () => import('./pages/cours/salles.component').then((m) => m.SallesComponent) },

  // bibliotheque
  { path: 'bibliotheque', canActivate: [roleGuard], data: { roles: ALL },
    loadComponent: () => import('./pages/bibliotheque/ouvrages.component').then((m) => m.OuvragesComponent) },
  { path: 'emprunts', canActivate: [roleGuard], data: { roles: ['ADMIN', 'BIBLIOTHECAIRE'] },
    loadComponent: () => import('./pages/bibliotheque/emprunts.component').then((m) => m.EmpruntsComponent) },

  // evaluation-service
  { path: 'evaluations', canActivate: [roleGuard], data: { roles: ['ADMIN', 'ENSEIGNANT', 'ETUDIANT'] },
    loadComponent: () => import('./pages/evaluations/evaluations.component').then((m) => m.EvaluationsComponent) },
  { path: 'notes', canActivate: [roleGuard], data: { roles: ['ADMIN', 'ENSEIGNANT', 'ETUDIANT'] },
    loadComponent: () => import('./pages/evaluations/notes.component').then((m) => m.NotesComponent) },
  { path: 'bulletins', canActivate: [roleGuard], data: { roles: ['ADMIN', 'ENSEIGNANT', 'ETUDIANT'] },
    loadComponent: () => import('./pages/evaluations/bulletins.component').then((m) => m.BulletinsComponent) },

  // frais-service
  { path: 'frais', canActivate: [roleGuard], data: { roles: ['ADMIN', 'ETUDIANT'] },
    loadComponent: () => import('./pages/frais/frais.component').then((m) => m.FraisComponent) },

  // notification-service
  { path: 'notifications', loadComponent: () => import('./pages/notifications/notifications.component').then((m) => m.NotificationsComponent) },

  { path: 'acces-refuse', loadComponent: () => import('./pages/forbidden.component').then((m) => m.ForbiddenComponent) },
  { path: '**', redirectTo: '' },
];

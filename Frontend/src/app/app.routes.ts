import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'enseignants' },
  {
    path: 'enseignants',
    title: 'Enseignants · EduManage',
    loadComponent: () => import('./features/enseignants/enseignant-list.component').then(m => m.EnseignantListComponent),
  },
  {
    path: 'enseignants/nouveau',
    title: 'Nouvel enseignant · EduManage',
    loadComponent: () => import('./features/enseignants/enseignant-form.component').then(m => m.EnseignantFormComponent),
  },
  {
    path: 'enseignants/:id',
    title: 'Fiche enseignant · EduManage',
    loadComponent: () => import('./features/enseignants/enseignant-detail.component').then(m => m.EnseignantDetailComponent),
  },
  {
    path: 'enseignants/:id/modifier',
    title: 'Modifier un enseignant · EduManage',
    loadComponent: () => import('./features/enseignants/enseignant-form.component').then(m => m.EnseignantFormComponent),
  },
  {
    path: 'departements',
    title: 'Départements · EduManage',
    loadComponent: () => import('./features/departements/departement-list.component').then(m => m.DepartementListComponent),
  },
  { path: '**', redirectTo: 'enseignants' },
];

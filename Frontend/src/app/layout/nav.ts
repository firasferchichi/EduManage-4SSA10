import { Role } from '../core/models';

export interface NavItem { label: string; path: string; icon: string; roles: Role[]; service: string; }
export interface NavSection { title: string; items: NavItem[]; }

const ALL: Role[] = ['ADMIN', 'ENSEIGNANT', 'ETUDIANT', 'BIBLIOTHECAIRE'];

/** Menu : chaque entrée n'est visible que pour les rôles autorisés par le backend. */
export const NAV: NavSection[] = [
  { title: 'Général', items: [
    { label: 'Tableau de bord', path: '/', icon: '◧', roles: ALL, service: '' },
    { label: 'Notifications', path: '/notifications', icon: '◔', roles: ALL, service: 'notification-service' },
    { label: 'Mon profil', path: '/profil', icon: '◉', roles: ALL, service: 'user-service' },
  ]},
  { title: 'Réclamations', items: [
    { label: 'Mes réclamations', path: '/reclamations', icon: '✎', roles: ['ETUDIANT', 'ENSEIGNANT'], service: 'reclamation-service' },
    { label: 'Traitement', path: '/reclamations/gestion', icon: '✓', roles: ['ADMIN'], service: 'reclamation-service' },
  ]},
  { title: 'Scolarité', items: [
    { label: 'Cours', path: '/cours', icon: '▤', roles: ALL, service: 'cours-service' },
    { label: 'Séances', path: '/seances', icon: '◷', roles: ALL, service: 'cours-service' },
    { label: 'Salles', path: '/salles', icon: '▦', roles: ALL, service: 'cours-service' },
    { label: 'Évaluations', path: '/evaluations', icon: '✐', roles: ['ADMIN', 'ENSEIGNANT', 'ETUDIANT'], service: 'evaluation-service' },
    { label: 'Notes', path: '/notes', icon: '№', roles: ['ADMIN', 'ENSEIGNANT', 'ETUDIANT'], service: 'evaluation-service' },
    { label: 'Bulletins', path: '/bulletins', icon: '▥', roles: ['ADMIN', 'ENSEIGNANT', 'ETUDIANT'], service: 'evaluation-service' },
  ]},
  { title: 'Bibliothèque', items: [
    { label: 'Catalogue', path: '/bibliotheque', icon: '❐', roles: ALL, service: 'bibliotheque' },
    { label: 'Emprunts', path: '/emprunts', icon: '⇄', roles: ['ADMIN', 'BIBLIOTHECAIRE'], service: 'bibliotheque' },
  ]},
  { title: 'Finances', items: [
    { label: 'Frais & factures', path: '/frais', icon: '¤', roles: ['ADMIN', 'ETUDIANT'], service: 'frais-service' },
  ]},
  { title: 'Administration', items: [
    { label: 'Utilisateurs', path: '/utilisateurs', icon: '☰', roles: ['ADMIN'], service: 'user-service' },
  ]},
];

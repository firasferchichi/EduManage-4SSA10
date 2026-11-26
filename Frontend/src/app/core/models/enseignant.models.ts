// Modèles alignés sur les DTOs du microservice enseignant

export type Grade = 'VACATAIRE' | 'ASSISTANT' | 'MAITRE_ASSISTANT' | 'MAITRE_CONFERENCES' | 'PROFESSEUR';

export const GRADES: { value: Grade; label: string }[] = [
  { value: 'VACATAIRE', label: 'Vacataire' },
  { value: 'ASSISTANT', label: 'Assistant' },
  { value: 'MAITRE_ASSISTANT', label: 'Maître assistant' },
  { value: 'MAITRE_CONFERENCES', label: 'Maître de conférences' },
  { value: 'PROFESSEUR', label: 'Professeur' },
];

export function gradeLabel(g: Grade | null | undefined): string {
  return GRADES.find(x => x.value === g)?.label ?? '—';
}

export interface Enseignant {
  id: number;
  matricule: string;
  nom: string;
  prenom: string;
  nomComplet: string;
  email: string;
  telephone: string | null;
  grade: Grade;
  specialite: string | null;
  keycloakId: string | null;
  actif: boolean;
  dateCreation: string;
  departementId: number;
  departementCode: string;
  departementNom: string;
}

export interface EnseignantRequest {
  matricule: string;
  nom: string;
  prenom: string;
  email: string;
  telephone: string | null;
  grade: Grade;
  specialite: string | null;
  keycloakId: string | null;
  actif: boolean;
  departementId: number;
}

export interface Departement {
  id: number;
  code: string;
  nom: string;
  description: string | null;
  nombreEnseignants: number;
}

export interface DepartementRequest {
  code: string;
  nom: string;
  description: string | null;
}

export type Jour = 'MONDAY' | 'TUESDAY' | 'WEDNESDAY' | 'THURSDAY' | 'FRIDAY' | 'SATURDAY' | 'SUNDAY';

export const JOURS: { value: Jour; label: string; short: string }[] = [
  { value: 'MONDAY', label: 'Lundi', short: 'Lun' },
  { value: 'TUESDAY', label: 'Mardi', short: 'Mar' },
  { value: 'WEDNESDAY', label: 'Mercredi', short: 'Mer' },
  { value: 'THURSDAY', label: 'Jeudi', short: 'Jeu' },
  { value: 'FRIDAY', label: 'Vendredi', short: 'Ven' },
  { value: 'SATURDAY', label: 'Samedi', short: 'Sam' },
];

export interface Disponibilite {
  id?: number;
  jour: Jour;
  heureDebut: string; // "HH:mm"
  heureFin: string;   // "HH:mm"
}

export interface Absence {
  id: number;
  enseignantId: number;
  dateDebut: string; // "yyyy-MM-dd"
  dateFin: string;
  nombreJours: number;
  motif: string;
  justifiee: boolean;
  dateDeclaration: string;
}

export interface AbsenceRequest {
  dateDebut: string;
  dateFin: string;
  motif: string;
  justifiee: boolean;
}

/** Format d'erreur renvoyé par le GlobalExceptionHandler du backend. */
export interface ApiError {
  status: number;
  message: string;
  fieldErrors?: Record<string, string>;
}

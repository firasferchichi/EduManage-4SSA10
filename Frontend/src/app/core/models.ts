export type Role = 'ADMIN' | 'ENSEIGNANT' | 'ETUDIANT' | 'BIBLIOTHECAIRE';
export const ROLES: Role[] = ['ADMIN', 'ENSEIGNANT', 'ETUDIANT', 'BIBLIOTHECAIRE'];

// ---------- user-service ----------
export interface User {
  id: number; keycloakId: string; username: string; email: string;
  firstName: string; lastName: string; role: Role; enabled: boolean; createdAt: string;
}
export interface RegisterRequest {
  username: string; email: string; password: string; firstName: string; lastName: string; role: Role;
}
export interface UpdateUserRequest { email: string; firstName: string; lastName: string; }

// ---------- reclamation-service ----------
export type CategorieReclamation = 'PEDAGOGIQUE' | 'NOTE' | 'ADMINISTRATIVE' | 'FINANCIERE' | 'BIBLIOTHEQUE' | 'TECHNIQUE' | 'AUTRE';
export const CATEGORIES: CategorieReclamation[] = ['PEDAGOGIQUE', 'NOTE', 'ADMINISTRATIVE', 'FINANCIERE', 'BIBLIOTHEQUE', 'TECHNIQUE', 'AUTRE'];
export type Priorite = 'BASSE' | 'MOYENNE' | 'HAUTE' | 'URGENTE';
export const PRIORITES: Priorite[] = ['BASSE', 'MOYENNE', 'HAUTE', 'URGENTE'];
export type StatutReclamation = 'EN_ATTENTE' | 'EN_COURS' | 'RESOLUE' | 'REJETEE';
export const STATUTS_RECLAMATION: StatutReclamation[] = ['EN_ATTENTE', 'EN_COURS', 'RESOLUE', 'REJETEE'];
export type TypeAuteur = 'ETUDIANT' | 'ENSEIGNANT';
export interface Reclamation {
  id: string; reference: string; objet: string; description: string;
  categorie: CategorieReclamation; priorite: Priorite; statut: StatutReclamation;
  auteurId: number; typeAuteur: TypeAuteur; reponse: string | null;
  dateCreation: string; dateModification: string; dateCloture: string | null;
}
export interface ReclamationRequest {
  objet: string; description: string; categorie: CategorieReclamation; priorite: Priorite;
  auteurId: number; typeAuteur: TypeAuteur;
}

// ---------- cours-service ----------
export interface Cours {
  id?: number; code: string; intitule: string; filiere: string; niveau: string;
  coefficient: number; volumeHoraire: number; enseignantId: number | null;
}
export interface Salle { id?: number; code: string; capacite: number; batiment: string; }
export type StatutSeance = 'PLANIFIEE' | 'CONFIRMEE' | 'TERMINEE' | 'ANNULEE';
export interface Seance {
  id?: number; cours: { id: number; code?: string; intitule?: string }; salle: { id: number; code?: string };
  date: string; heureDebut: string; heureFin: string; statut?: StatutSeance;
}
export interface InscriptionCours { id: number; cours: Cours; etudiantId: number; dateInscription: string; }

// ---------- bibliotheque ----------
export interface Ouvrage {
  id?: number; isbn: string; titre: string; auteur: string; categorie: string; anneeEdition: number | null;
}
export interface Exemplaire { id?: number; codeBarre: string; etat: string; disponible?: boolean; }
export type StatutEmprunt = 'EN_COURS' | 'RETOURNE' | 'EN_RETARD';
export interface Emprunt {
  id: number; etudiantId: number; dateEmprunt: string; dateRetourPrevue: string;
  dateRetourEffective: string | null; statut: StatutEmprunt; exemplaire: Exemplaire;
}
export interface Reservation { id: number; etudiantId: number; dateReservation: string; statut: string; ouvrage: Ouvrage; }

// ---------- evaluation-service ----------
export type TypeEvaluation = 'DS' | 'TP' | 'EXAMEN';
export type StatutEvaluation = 'BROUILLON' | 'PUBLIEE';
export interface Evaluation {
  id?: number; titre: string; description: string; type: TypeEvaluation; dateEvaluation: string;
  coefficient: number; bareme: number; coursId: number | null; enseignantId: number | null; statut: StatutEvaluation;
}
export interface Note {
  id?: number; evaluation?: { id: number; titre?: string }; etudiantId: number;
  valeur: number; appreciation: string; dateSaisie?: string;
}
export interface Bulletin {
  id?: number; etudiantId: number; semestre: string; anneeUniversitaire: string;
  moyenneGenerale: number | null; mention: string; dateGeneration?: string;
}

// ---------- frais-service ----------
export interface Tarif { id?: number; libelle: string; description: string; montant: number; actif: boolean; }
export interface Facture {
  id: number; numero: string; etudiantId: number; dateEmission: string;
  montantTotal: number; montantPaye: number; montantRestant: number;
  statut: 'EN_ATTENTE' | 'PARTIELLEMENT_PAYEE' | 'PAYEE' | 'ANNULEE';
  lignes: { id: number; libelle: string; quantite: number; prixUnitaire: number; montant: number }[];
  paiements: { id: number; montant: number; methode: string; reference: string; datePaiement: string }[];
}
export interface PaiementRequest { montant: number; methode: string; reference: string; }

// ---------- notification-service ----------
export type StatutNotification = 'PLANIFIEE' | 'EN_ATTENTE' | 'ENVOYEE' | 'ECHEC';
export interface Notification {
  id: string; destinataireId: string; canal: string; type: string; titre: string; contenu: string;
  statut: StatutNotification; tentatives: number; dateCreation: string; dateEnvoi: string | null; lue: boolean;
}

import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../api.config';
import {
  Absence, AbsenceRequest, Disponibilite, Enseignant, EnseignantRequest
} from '../models/enseignant.models';

@Injectable({ providedIn: 'root' })
export class EnseignantService {
  private http = inject(HttpClient);
  private base = `${API_URL}/enseignants`;

  // ------------------------- Enseignants -------------------------

  search(filters: { departement?: number | null; actif?: boolean | null; q?: string | null } = {}): Observable<Enseignant[]> {
    let params = new HttpParams();
    if (filters.departement != null) params = params.set('departement', filters.departement);
    if (filters.actif != null) params = params.set('actif', filters.actif);
    if (filters.q) params = params.set('q', filters.q);
    return this.http.get<Enseignant[]>(this.base, { params });
  }

  getById(id: number): Observable<Enseignant> {
    return this.http.get<Enseignant>(`${this.base}/${id}`);
  }

  create(body: EnseignantRequest): Observable<Enseignant> {
    return this.http.post<Enseignant>(this.base, body);
  }

  update(id: number, body: EnseignantRequest): Observable<Enseignant> {
    return this.http.put<Enseignant>(`${this.base}/${id}`, body);
  }

  changerStatut(id: number, actif: boolean): Observable<Enseignant> {
    return this.http.patch<Enseignant>(`${this.base}/${id}/statut`, { actif });
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }

  // ------------------------- Disponibilités -------------------------

  getDisponibilites(id: number): Observable<Disponibilite[]> {
    return this.http.get<Disponibilite[]>(`${this.base}/${id}/disponibilites`);
  }

  saveDisponibilites(id: number, plages: Disponibilite[]): Observable<Disponibilite[]> {
    const body = plages.map(({ jour, heureDebut, heureFin }) => ({ jour, heureDebut, heureFin }));
    return this.http.put<Disponibilite[]>(`${this.base}/${id}/disponibilites`, body);
  }

  // ------------------------- Absences -------------------------

  getAbsences(id: number): Observable<Absence[]> {
    return this.http.get<Absence[]>(`${this.base}/${id}/absences`);
  }

  declarerAbsence(id: number, body: AbsenceRequest): Observable<Absence> {
    return this.http.post<Absence>(`${this.base}/${id}/absences`, body);
  }

  justifierAbsence(id: number, absenceId: number, justifiee: boolean): Observable<Absence> {
    const params = new HttpParams().set('justifiee', justifiee);
    return this.http.patch<Absence>(`${this.base}/${id}/absences/${absenceId}/justification`, null, { params });
  }

  deleteAbsence(id: number, absenceId: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}/absences/${absenceId}`);
  }
}

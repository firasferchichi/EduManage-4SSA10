import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../api.config';
import { Departement, DepartementRequest } from '../models/enseignant.models';

@Injectable({ providedIn: 'root' })
export class DepartementService {
  private http = inject(HttpClient);
  private base = `${API_URL}/departements`;

  getAll(): Observable<Departement[]> {
    return this.http.get<Departement[]>(this.base);
  }

  create(body: DepartementRequest): Observable<Departement> {
    return this.http.post<Departement>(this.base, body);
  }

  update(id: number, body: DepartementRequest): Observable<Departement> {
    return this.http.put<Departement>(`${this.base}/${id}`, body);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }
}

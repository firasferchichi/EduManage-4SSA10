import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse, HttpParams } from '@angular/common/http';
import { environment } from '../../environments/environment';

/** Client HTTP générique : toutes les URLs passent par l'API Gateway. */
@Injectable({ providedIn: 'root' })
export class ApiService {
  readonly base = environment.apiUrl;
  constructor(private http: HttpClient) {}

  get<T>(path: string, params?: Record<string, string | number | boolean | null | undefined>) {
    return this.http.get<T>(this.base + path, { params: toParams(params) });
  }
  post<T>(path: string, body: unknown, params?: Record<string, string | number | boolean | null | undefined>) {
    return this.http.post<T>(this.base + path, body, { params: toParams(params) });
  }
  put<T>(path: string, body: unknown) {
    return this.http.put<T>(this.base + path, body);
  }
  patch<T>(path: string, body: unknown = {}, params?: Record<string, string | number | boolean | null | undefined>) {
    return this.http.patch<T>(this.base + path, body, { params: toParams(params) });
  }
  delete<T = void>(path: string) {
    return this.http.delete<T>(this.base + path);
  }
  blob(path: string) {
    return this.http.get(this.base + path, { responseType: 'blob' });
  }
}

function toParams(p?: Record<string, string | number | boolean | null | undefined>): HttpParams {
  let params = new HttpParams();
  for (const [k, v] of Object.entries(p ?? {})) {
    if (v !== null && v !== undefined && v !== '') params = params.set(k, String(v));
  }
  return params;
}

/** Message lisible à partir d'une erreur HTTP (format ErrorResponse des services). */
export function errorMessage(err: unknown): string {
  if (err instanceof HttpErrorResponse) {
    if (err.status === 0) return 'Gateway injoignable (http://localhost:8888). La plateforme est-elle démarrée ?';
    if (err.status === 401) return 'Session expirée : reconnectez-vous.';
    if (err.status === 403) return "Accès refusé : votre rôle ne permet pas cette action.";
    if (err.status === 503) return 'Service indisponible (non démarré ou pas encore enregistré dans Eureka).';
    const body = err.error;
    if (body && typeof body === 'object') {
      const fieldErrors = body.fieldErrors as Record<string, string> | undefined;
      if (fieldErrors && Object.keys(fieldErrors).length) {
        return Object.entries(fieldErrors).map(([f, m]) => `${f} : ${m}`).join(' · ');
      }
      if (body.message) return body.message;
      if (body.detail) return body.detail;
      if (body.error) return `${err.status} ${body.error}`;
    }
    return `Erreur ${err.status}`;
  }
  return 'Erreur inattendue';
}

import { Injectable, computed, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { catchError, of, tap } from 'rxjs';
import { keycloak } from './keycloak';
import { Role, User } from './models';
import { environment } from '../../environments/environment';

@Injectable({ providedIn: 'root' })
export class AuthService {
  /** Profil user-service de l'utilisateur connecté (null si absent, ex : admin créé dans Keycloak). */
  readonly me = signal<User | null>(null);
  readonly meLoaded = signal(false);

  readonly username = keycloak.tokenParsed?.['preferred_username'] as string;
  readonly fullName = [keycloak.tokenParsed?.['given_name'], keycloak.tokenParsed?.['family_name']]
    .filter(Boolean).join(' ') || this.username;
  readonly roles: Role[] = ((keycloak.tokenParsed?.realm_access?.roles ?? []) as string[])
    .filter((r): r is Role => ['ADMIN', 'ENSEIGNANT', 'ETUDIANT', 'BIBLIOTHECAIRE'].includes(r));

  /** Rôle principal affiché dans l'interface. */
  readonly mainRole = computed<Role | null>(() => this.me()?.role ?? this.roles[0] ?? null);

  constructor(private http: HttpClient) {}

  hasRole(...roles: Role[]): boolean {
    return roles.some((r) => this.roles.includes(r));
  }

  /** GET /api/users/me via la gateway. */
  loadMe() {
    return this.http.get<User>(`${environment.apiUrl}/api/users/me`).pipe(
      tap((u) => { this.me.set(u); this.meLoaded.set(true); }),
      catchError(() => { this.me.set(null); this.meLoaded.set(true); return of(null); }),
    );
  }

  /** Id user-service de l'utilisateur connecté (utilisé par les autres services). */
  myId(): number | null {
    return this.me()?.id ?? null;
  }

  token(): string | undefined {
    return keycloak.token;
  }

  logout(): void {
    keycloak.logout({ redirectUri: window.location.origin });
  }

  accountUrl(): string {
    return keycloak.createAccountUrl();
  }
}

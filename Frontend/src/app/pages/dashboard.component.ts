import { Component, computed } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../core/auth.service';
import { NAV } from '../layout/nav';

@Component({
  selector: 'app-dashboard',
  imports: [RouterLink],
  template: `
    <div class="page-head">
      <div>
        <h1>Bonjour {{ auth.fullName }}</h1>
        <p class="muted">Connecté en tant que <strong>{{ auth.roles.join(', ') }}</strong> — chaque appel passe par l'API Gateway avec votre token Keycloak.</p>
      </div>
    </div>
    @if (auth.meLoaded() && !auth.me()) {
      <div class="alert info">
        Ce compte existe dans Keycloak mais pas dans user-service (cas du compte <strong>admin</strong> initial).
        Créez les étudiants et enseignants depuis <a routerLink="/utilisateurs">Utilisateurs</a>.
      </div>
    }
    <div class="grid cards">
      @for (item of items(); track item.path) {
        <a class="card tile" [routerLink]="item.path">
          <span class="tile-icon">{{ item.icon }}</span>
          <strong>{{ item.label }}</strong>
          <span class="muted small">{{ item.service }}</span>
        </a>
      }
    </div>
  `,
})
export class DashboardComponent {
  constructor(public auth: AuthService) {}
  readonly items = computed(() =>
    NAV.flatMap((s) => s.items).filter((i) => i.path !== '/' && this.auth.hasRole(...i.roles)),
  );
}

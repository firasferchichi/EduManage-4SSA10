import { Component, computed } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../core/auth.service';
import { NAV } from './nav';

@Component({
  selector: 'app-shell',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
  <div class="layout">
    <aside class="sidebar">
      <a routerLink="/" class="brand">
        <img src="favicon.svg" alt="" width="30" height="30">
        <span>EduManage</span>
      </a>
      <nav>
        @for (section of sections(); track section.title) {
          <div class="nav-title">{{ section.title }}</div>
          @for (item of section.items; track item.path) {
            <a [routerLink]="item.path" routerLinkActive="active" [routerLinkActiveOptions]="{ exact: true }" [title]="item.service">
              <span class="nav-icon">{{ item.icon }}</span>{{ item.label }}
            </a>
          }
        }
      </nav>
      <div class="sidebar-foot">Entrée unique : API Gateway :8888</div>
    </aside>
    <div class="main">
      <header class="topbar">
        <div></div>
        <div class="user">
          <div class="user-text">
            <strong>{{ auth.fullName }}</strong>
            <span>{{ auth.roles.join(' · ') || 'aucun rôle' }}</span>
          </div>
          <button class="btn ghost" (click)="auth.logout()">Déconnexion</button>
        </div>
      </header>
      <main class="content">
        <router-outlet />
      </main>
    </div>
  </div>
  `,
})
export class ShellComponent {
  constructor(public auth: AuthService) {}
  readonly sections = computed(() =>
    NAV.map((s) => ({ ...s, items: s.items.filter((i) => this.auth.hasRole(...i.roles)) }))
       .filter((s) => s.items.length > 0),
  );
}

import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { filter, map } from 'rxjs';
import { IconComponent } from './shared/icon.component';
import { ToastsComponent } from './shared/toasts.component';
import { ConfirmDialogComponent } from './shared/confirm-dialog.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive, IconComponent, ToastsComponent, ConfirmDialogComponent],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="shell">
      <aside class="sidebar">
        <div class="brand">
          <span class="brand-logo"><app-icon name="logo" [size]="20" /></span>
          <div>
            <div class="brand-name">EduManage</div>
            <div class="brand-tag">SMART · INTEGRATED · SCALABLE</div>
          </div>
        </div>

        <nav class="nav">
          <div class="nav-section">Ressources pédagogiques</div>
          <a class="nav-link" routerLink="/enseignants" routerLinkActive="active">
            <app-icon name="users" /> Enseignants
          </a>
          <a class="nav-link" routerLink="/departements" routerLinkActive="active">
            <app-icon name="building" /> Départements
          </a>

          <div class="nav-section">Autres services</div>
          <span class="nav-link disabled"><app-icon name="graduation" /> Étudiants <span class="soon">bientôt</span></span>
          <span class="nav-link disabled"><app-icon name="calendar" /> Cours &amp; séances <span class="soon">bientôt</span></span>
          <span class="nav-link disabled"><app-icon name="clipboard" /> Évaluations <span class="soon">bientôt</span></span>
          <span class="nav-link disabled"><app-icon name="book" /> Bibliothèque <span class="soon">bientôt</span></span>
          <span class="nav-link disabled"><app-icon name="wallet" /> Frais <span class="soon">bientôt</span></span>
        </nav>

        <div class="sidebar-footer">Groupe UniCore · ESPRIT 2026-2027</div>
      </aside>

      <div class="main">
        <header class="topbar">
          <div class="crumbs">
            <span>EduManage</span>
            <app-icon name="chevron-right" [size]="14" />
            <strong>{{ section() }}</strong>
          </div>
          <div class="user-chip">
            <span class="avatar" style="background:linear-gradient(135deg,#0ea5b7,#1d4ed8)">AD</span>
            <div>
              <strong style="font-size:13px">Administrateur</strong>
              <small>ADMIN</small>
            </div>
          </div>
        </header>

        <main class="content">
          <router-outlet />
        </main>
      </div>
    </div>

    <app-toasts />
    <app-confirm-dialog />
  `,
})
export class AppComponent {
  private router = inject(Router);

  section = toSignal(
    this.router.events.pipe(
      filter((e): e is NavigationEnd => e instanceof NavigationEnd),
      map(e => (e.urlAfterRedirects.startsWith('/departements') ? 'Départements' : 'Enseignants'))
    ),
    { initialValue: 'Enseignants' }
  );
}

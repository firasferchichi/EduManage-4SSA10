import { Component, effect, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/auth.service';
import { ApiService, errorMessage } from '../../core/api.service';
import { UpdateUserRequest, User } from '../../core/models';
import { ErrorComponent, fmtDate } from '../shared';

@Component({
  selector: 'app-profile',
  imports: [FormsModule, ErrorComponent],
  template: `
    <div class="page-head"><div><h1>Mon profil</h1><p class="muted">GET /api/users/me · PUT /api/users/{{ '{' }}id{{ '}' }}</p></div></div>
    <app-error [message]="error()" />
    @if (saved()) { <div class="alert ok">Profil mis à jour.</div> }
    @if (auth.me(); as me) {
      <div class="grid two">
        <div class="card">
          <dl class="details">
            <dt>Identifiant</dt><dd>#{{ me.id }}</dd>
            <dt>Nom d'utilisateur</dt><dd>{{ me.username }}</dd>
            <dt>Rôle</dt><dd><span class="tag">{{ me.role }}</span></dd>
            <dt>Membre depuis</dt><dd>{{ fmtDate(me.createdAt) }}</dd>
            <dt>Id Keycloak</dt><dd class="mono small">{{ me.keycloakId }}</dd>
          </dl>
        </div>
        <form class="card form" (ngSubmit)="save(me)" #f="ngForm">
          <label>Prénom <input name="firstName" [(ngModel)]="form.firstName" required></label>
          <label>Nom <input name="lastName" [(ngModel)]="form.lastName" required></label>
          <label>Email <input name="email" type="email" [(ngModel)]="form.email" required email></label>
          <div class="actions"><button class="btn" [disabled]="f.invalid">Enregistrer</button></div>
        </form>
      </div>
    } @else if (auth.meLoaded()) {
      <div class="card">
        <p>Ce compte (<strong>{{ auth.username }}</strong>) n'a pas de profil dans user-service.</p>
        <p class="muted">C'est le cas du compte administrateur créé directement dans Keycloak.</p>
      </div>
    }
  `,
})
export class ProfileComponent {
  readonly fmtDate = fmtDate;
  form: UpdateUserRequest = { email: '', firstName: '', lastName: '' };
  error = signal<string | null>(null);
  saved = signal(false);

  constructor(public auth: AuthService, private api: ApiService) {
    effect(() => {
      const me = this.auth.me();
      if (me) this.form = { email: me.email, firstName: me.firstName, lastName: me.lastName };
    });
  }

  save(me: User) {
    this.error.set(null); this.saved.set(false);
    this.api.put<User>(`/api/users/${me.id}`, this.form).subscribe({
      next: (u) => { this.auth.me.set(u); this.saved.set(true); },
      error: (e) => this.error.set(errorMessage(e)),
    });
  }
}

import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService, errorMessage } from '../../core/api.service';
import { RegisterRequest, ROLES, User } from '../../core/models';
import { BadgeComponent, ErrorComponent, fmtDate } from '../shared';

const EMPTY: RegisterRequest = { username: '', email: '', password: '', firstName: '', lastName: '', role: 'ETUDIANT' };

@Component({
  selector: 'app-users',
  imports: [FormsModule, ErrorComponent, BadgeComponent],
  template: `
    <div class="page-head">
      <div><h1>Utilisateurs</h1><p class="muted">user-service · création simultanée dans Keycloak et MySQL</p></div>
      <button class="btn" (click)="showForm.set(!showForm())">{{ showForm() ? 'Fermer' : '+ Nouvel utilisateur' }}</button>
    </div>
    <app-error [message]="error()" />
    @if (success()) { <div class="alert ok">{{ success() }}</div> }

    @if (showForm()) {
      <form class="card form" (ngSubmit)="create()" #f="ngForm">
        <div class="row">
          <label>Prénom <input name="firstName" [(ngModel)]="form.firstName" required></label>
          <label>Nom <input name="lastName" [(ngModel)]="form.lastName" required></label>
        </div>
        <div class="row">
          <label>Nom d'utilisateur <input name="username" [(ngModel)]="form.username" required minlength="3"></label>
          <label>Email <input name="email" type="email" [(ngModel)]="form.email" required email></label>
        </div>
        <div class="row">
          <label>Mot de passe (8 caractères min.) <input name="password" type="password" [(ngModel)]="form.password" required minlength="8"></label>
          <label>Rôle
            <select name="role" [(ngModel)]="form.role">
              @for (r of roles; track r) { <option [value]="r">{{ r }}</option> }
            </select>
          </label>
        </div>
        <div class="actions"><button class="btn" [disabled]="f.invalid || busy()">Créer</button></div>
      </form>
    }

    <div class="card">
      <div class="toolbar">
        <input placeholder="Rechercher…" [(ngModel)]="q" name="q">
        <select [(ngModel)]="roleFilter" name="rf">
          <option value="">Tous les rôles</option>
          @for (r of roles; track r) { <option [value]="r">{{ r }}</option> }
        </select>
      </div>
      <table>
        <thead><tr><th>#</th><th>Nom</th><th>Utilisateur</th><th>Email</th><th>Rôle</th><th>Statut</th><th>Créé le</th><th></th></tr></thead>
        <tbody>
          @for (u of filtered(); track u.id) {
            <tr>
              <td>{{ u.id }}</td>
              <td>{{ u.firstName }} {{ u.lastName }}</td>
              <td>{{ u.username }}</td>
              <td>{{ u.email }}</td>
              <td><span class="tag">{{ u.role }}</span></td>
              <td><app-badge [value]="u.enabled ? 'ACTIF' : 'DESACTIVE'" /></td>
              <td>{{ fmtDate(u.createdAt) }}</td>
              <td class="right">
                <button class="btn small ghost" (click)="toggle(u)">{{ u.enabled ? 'Désactiver' : 'Activer' }}</button>
                <button class="btn small danger" (click)="remove(u)">Supprimer</button>
              </td>
            </tr>
          } @empty {
            <tr><td colspan="8" class="empty">{{ loading() ? 'Chargement…' : 'Aucun utilisateur' }}</td></tr>
          }
        </tbody>
      </table>
    </div>
  `,
})
export class UsersComponent implements OnInit {
  readonly roles = ROLES;
  readonly fmtDate = fmtDate;
  users = signal<User[]>([]);
  loading = signal(true);
  busy = signal(false);
  error = signal<string | null>(null);
  success = signal<string | null>(null);
  showForm = signal(false);
  form: RegisterRequest = { ...EMPTY };
  q = '';
  roleFilter = '';

  constructor(private api: ApiService) {}
  ngOnInit() { this.load(); }

  filtered() {
    const q = this.q.toLowerCase();
    return this.users().filter((u) =>
      (!this.roleFilter || u.role === this.roleFilter) &&
      (!q || `${u.firstName} ${u.lastName} ${u.username} ${u.email}`.toLowerCase().includes(q)));
  }

  load() {
    this.loading.set(true);
    this.api.get<User[]>('/api/users').subscribe({
      next: (u) => { this.users.set(u); this.loading.set(false); },
      error: (e) => { this.error.set(errorMessage(e)); this.loading.set(false); },
    });
  }

  create() {
    this.busy.set(true); this.error.set(null); this.success.set(null);
    this.api.post<User>('/api/users', this.form).subscribe({
      next: (u) => {
        this.success.set(`Utilisateur ${u.username} créé (id ${u.id}) — il peut se connecter avec son mot de passe.`);
        this.form = { ...EMPTY }; this.showForm.set(false); this.busy.set(false); this.load();
      },
      error: (e) => { this.error.set(errorMessage(e)); this.busy.set(false); },
    });
  }

  toggle(u: User) {
    this.api.patch<User>(`/api/users/${u.id}/status`, {}, { enabled: !u.enabled }).subscribe({
      next: () => this.load(), error: (e) => this.error.set(errorMessage(e)),
    });
  }

  remove(u: User) {
    if (!confirm(`Supprimer ${u.username} ? (Keycloak + base user-service)`)) return;
    this.api.delete(`/api/users/${u.id}`).subscribe({
      next: () => this.load(), error: (e) => this.error.set(errorMessage(e)),
    });
  }
}

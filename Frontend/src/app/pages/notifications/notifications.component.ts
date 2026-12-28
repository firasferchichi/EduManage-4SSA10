import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/auth.service';
import { ApiService, errorMessage } from '../../core/api.service';
import { Notification, StatutNotification } from '../../core/models';
import { BadgeComponent, ErrorComponent, fmtDateTime } from '../shared';

@Component({
  selector: 'app-notifications',
  imports: [FormsModule, ErrorComponent, BadgeComponent],
  template: `
    <div class="page-head"><div><h1>Notifications</h1><p class="muted">notification-service · événements RabbitMQ</p></div></div>
    <app-error [message]="error()" />
    <div class="list">
      @for (n of mine(); track n.id) {
        <div class="card item" [class.unread]="!n.lue">
          <div class="item-head">
            <div><span class="muted small">{{ n.type }} · {{ fmt(n.dateCreation) }}</span><h3>{{ n.titre }}</h3></div>
            @if (!n.lue) { <button class="btn small ghost" (click)="lire(n)">Marquer comme lue</button> }
          </div>
          <p>{{ n.contenu }}</p>
        </div>
      } @empty { <div class="card empty">{{ loading() ? 'Chargement…' : 'Aucune notification.' }}</div> }
    </div>

    @if (isAdmin) {
      <div class="card">
        <div class="toolbar">
          <h3>Supervision (ADMIN)</h3>
          <select [(ngModel)]="statut" name="st" (change)="loadAdmin()">
            @for (s of statuts; track s) { <option [value]="s">{{ s }}</option> }
          </select>
        </div>
        <table>
          <thead><tr><th>Titre</th><th>Destinataire</th><th>Canal</th><th>Tentatives</th><th>Statut</th><th></th></tr></thead>
          <tbody>
            @for (n of admin(); track n.id) {
              <tr><td>{{ n.titre }}</td><td class="mono small">{{ n.destinataireId }}</td><td>{{ n.canal }}</td>
                <td>{{ n.tentatives }}</td><td><app-badge [value]="n.statut" /></td>
                <td class="right"><button class="btn small ghost" (click)="renvoyer(n)">Renvoyer</button></td></tr>
            } @empty { <tr><td colspan="6" class="empty">Aucune notification {{ statut }}</td></tr> }
          </tbody>
        </table>
      </div>
    }
  `,
})
export class NotificationsComponent implements OnInit {
  readonly fmt = fmtDateTime;
  readonly statuts: StatutNotification[] = ['ECHEC', 'EN_ATTENTE', 'PLANIFIEE', 'ENVOYEE'];
  mine = signal<Notification[]>([]);
  admin = signal<Notification[]>([]);
  loading = signal(true);
  error = signal<string | null>(null);
  statut: StatutNotification = 'ECHEC';
  isAdmin: boolean;
  constructor(auth: AuthService, private api: ApiService) { this.isAdmin = auth.hasRole('ADMIN'); }
  ngOnInit() { this.load(); if (this.isAdmin) this.loadAdmin(); }
  load() {
    this.api.get<Notification[]>('/api/notifications/me').subscribe({
      next: (l) => { this.mine.set(l); this.loading.set(false); },
      error: (e) => { this.error.set(errorMessage(e)); this.loading.set(false); },
    });
  }
  loadAdmin() {
    this.api.get<Notification[]>('/api/notifications', { statut: this.statut }).subscribe({
      next: (l) => this.admin.set(l), error: (e) => this.error.set(errorMessage(e)),
    });
  }
  lire(n: Notification) {
    this.api.patch(`/api/notifications/${n.id}/lue`).subscribe({ next: () => this.load(), error: (e) => this.error.set(errorMessage(e)) });
  }
  renvoyer(n: Notification) {
    this.api.post(`/api/notifications/${n.id}/renvoyer`, {}).subscribe({ next: () => this.loadAdmin(), error: (e) => this.error.set(errorMessage(e)) });
  }
}

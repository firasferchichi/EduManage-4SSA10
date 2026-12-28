import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/auth.service';
import { ApiService, errorMessage } from '../../core/api.service';
import { Cours, Salle, Seance } from '../../core/models';
import { BadgeComponent, ErrorComponent, fmtDate } from '../shared';

@Component({
  selector: 'app-seances',
  imports: [FormsModule, ErrorComponent, BadgeComponent],
  template: `
    <div class="page-head"><div><h1>Séances</h1><p class="muted">cours-service · /api/seances</p></div></div>
    <app-error [message]="error()" />
    @if (canEdit) {
      <form class="card form inline" (ngSubmit)="create()" #f="ngForm">
        <label>Cours
          <select name="cours" [(ngModel)]="coursId" required>
            @for (c of cours(); track c.id) { <option [ngValue]="c.id">{{ c.code }} — {{ c.intitule }}</option> }
          </select>
        </label>
        <label>Salle
          <select name="salle" [(ngModel)]="salleId" required>
            @for (s of salles(); track s.id) { <option [ngValue]="s.id">{{ s.code }} ({{ s.capacite }})</option> }
          </select>
        </label>
        <label>Date <input type="date" name="date" [(ngModel)]="date" required></label>
        <label>Début <input type="time" name="hd" [(ngModel)]="heureDebut" required></label>
        <label>Fin <input type="time" name="hf" [(ngModel)]="heureFin" required></label>
        <button class="btn" [disabled]="f.invalid">Planifier</button>
      </form>
    }
    <div class="card">
      <table>
        <thead><tr><th>Date</th><th>Horaire</th><th>Cours</th><th>Salle</th><th>Statut</th><th></th></tr></thead>
        <tbody>
          @for (s of items(); track s.id) {
            <tr>
              <td>{{ fmtDate(s.date) }}</td><td>{{ s.heureDebut.slice(0,5) }} – {{ s.heureFin.slice(0,5) }}</td>
              <td>{{ s.cours.code }} {{ s.cours.intitule }}</td><td>{{ s.salle.code }}</td>
              <td><app-badge [value]="s.statut ?? 'PLANIFIEE'" /></td>
              <td class="right">
                @if (canEdit && s.statut === 'PLANIFIEE') {
                  <button class="btn small" (click)="action(s, 'confirmer')">Confirmer</button>
                  <button class="btn small ghost" (click)="action(s, 'annuler')">Annuler</button>
                }
                @if (auth.hasRole('ADMIN')) { <button class="btn small danger" (click)="remove(s)">Supprimer</button> }
              </td>
            </tr>
          } @empty { <tr><td colspan="6" class="empty">{{ loading() ? 'Chargement…' : 'Aucune séance' }}</td></tr> }
        </tbody>
      </table>
    </div>
  `,
})
export class SeancesComponent implements OnInit {
  readonly fmtDate = fmtDate;
  items = signal<Seance[]>([]);
  cours = signal<Cours[]>([]);
  salles = signal<Salle[]>([]);
  loading = signal(true);
  error = signal<string | null>(null);
  coursId: number | null = null;
  salleId: number | null = null;
  date = '';
  heureDebut = '08:30';
  heureFin = '10:00';
  canEdit: boolean;

  constructor(public auth: AuthService, private api: ApiService) { this.canEdit = auth.hasRole('ADMIN', 'ENSEIGNANT'); }
  ngOnInit() {
    this.load();
    if (this.canEdit) {
      this.api.get<Cours[]>('/api/cours').subscribe({ next: (l) => this.cours.set(l) });
      this.api.get<Salle[]>('/api/salles').subscribe({ next: (l) => this.salles.set(l) });
    }
  }
  load() {
    this.api.get<Seance[]>('/api/seances').subscribe({
      next: (l) => { this.items.set(l.sort((a, b) => (a.date + a.heureDebut).localeCompare(b.date + b.heureDebut))); this.loading.set(false); },
      error: (e) => { this.error.set(errorMessage(e)); this.loading.set(false); },
    });
  }
  create() {
    const body = { cours: { id: this.coursId }, salle: { id: this.salleId }, date: this.date,
                   heureDebut: this.heureDebut, heureFin: this.heureFin };
    this.api.post('/api/seances', body).subscribe({ next: () => this.load(), error: (e) => this.error.set(errorMessage(e)) });
  }
  action(s: Seance, a: 'confirmer' | 'annuler') {
    this.api.patch(`/api/seances/${s.id}/${a}`).subscribe({ next: () => this.load(), error: (e) => this.error.set(errorMessage(e)) });
  }
  remove(s: Seance) {
    if (!confirm('Supprimer cette séance ?')) return;
    this.api.delete(`/api/seances/${s.id}`).subscribe({ next: () => this.load(), error: (e) => this.error.set(errorMessage(e)) });
  }
}

import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/auth.service';
import { ApiService, errorMessage } from '../../core/api.service';
import { Cours, Evaluation } from '../../core/models';
import { BadgeComponent, ErrorComponent, fmtDate } from '../shared';

@Component({
  selector: 'app-evaluations',
  imports: [FormsModule, ErrorComponent, BadgeComponent],
  template: `
    <div class="page-head">
      <div><h1>Évaluations</h1><p class="muted">evaluation-service · /api/evaluations</p></div>
      @if (canEdit) { <button class="btn" (click)="openNew()">{{ editing() === 'new' ? 'Fermer' : '+ Nouvelle évaluation' }}</button> }
    </div>
    <app-error [message]="error()" />
    @if (editing()) {
      <form class="card form" (ngSubmit)="save()" #f="ngForm">
        <div class="row">
          <label>Titre <input name="titre" [(ngModel)]="form.titre" required></label>
          <label>Type <select name="type" [(ngModel)]="form.type"><option>DS</option><option>TP</option><option>EXAMEN</option></select></label>
          <label>Statut <select name="statut" [(ngModel)]="form.statut"><option>BROUILLON</option><option>PUBLIEE</option></select></label>
        </div>
        <label>Description <input name="desc" [(ngModel)]="form.description"></label>
        <div class="row">
          <label>Date <input type="date" name="date" [(ngModel)]="form.dateEvaluation" required></label>
          <label>Coefficient <input type="number" step="0.5" name="coef" [(ngModel)]="form.coefficient" required></label>
          <label>Barème <input type="number" name="bareme" [(ngModel)]="form.bareme" required></label>
          <label>Cours
            <select name="cours" [(ngModel)]="form.coursId">
              <option [ngValue]="null">—</option>
              @for (c of cours(); track c.id) { <option [ngValue]="c.id">{{ c.code }}</option> }
            </select>
          </label>
        </div>
        <div class="actions">
          <button type="button" class="btn ghost" (click)="editing.set(null)">Annuler</button>
          <button class="btn" [disabled]="f.invalid">Enregistrer</button>
        </div>
      </form>
    }
    <div class="card">
      <table>
        <thead><tr><th>Titre</th><th>Type</th><th>Date</th><th>Coef.</th><th>Barème</th><th>Cours</th><th>Statut</th><th></th></tr></thead>
        <tbody>
          @for (e of items(); track e.id) {
            <tr><td><strong>{{ e.titre }}</strong><div class="muted small">{{ e.description }}</div></td>
              <td><span class="tag">{{ e.type }}</span></td><td>{{ fmtDate(e.dateEvaluation) }}</td><td>{{ e.coefficient }}</td>
              <td>/{{ e.bareme }}</td><td>{{ e.coursId ? '#' + e.coursId : '—' }}</td><td><app-badge [value]="e.statut" /></td>
              <td class="right">
                @if (canEdit) { <button class="btn small ghost" (click)="edit(e)">Modifier</button> }
                @if (auth.hasRole('ADMIN')) { <button class="btn small danger" (click)="remove(e)">Supprimer</button> }
              </td></tr>
          } @empty { <tr><td colspan="8" class="empty">{{ loading() ? 'Chargement…' : 'Aucune évaluation' }}</td></tr> }
        </tbody>
      </table>
    </div>
  `,
})
export class EvaluationsComponent implements OnInit {
  readonly fmtDate = fmtDate;
  items = signal<Evaluation[]>([]);
  cours = signal<Cours[]>([]);
  loading = signal(true);
  error = signal<string | null>(null);
  editing = signal<'new' | number | null>(null);
  form: Evaluation = this.empty();
  canEdit: boolean;
  constructor(public auth: AuthService, private api: ApiService) { this.canEdit = auth.hasRole('ADMIN', 'ENSEIGNANT'); }
  ngOnInit() {
    this.load();
    if (this.canEdit) this.api.get<Cours[]>('/api/cours').subscribe({ next: (l) => this.cours.set(l), error: () => {} });
  }
  empty(): Evaluation {
    return { titre: '', description: '', type: 'DS', dateEvaluation: '', coefficient: 1, bareme: 20,
             coursId: null, enseignantId: this.auth.myId(), statut: 'BROUILLON' };
  }
  load() {
    this.api.get<Evaluation[]>('/api/evaluations').subscribe({
      next: (l) => { this.items.set(l); this.loading.set(false); },
      error: (e) => { this.error.set(errorMessage(e)); this.loading.set(false); },
    });
  }
  openNew() { if (this.editing() === 'new') { this.editing.set(null); return; } this.form = this.empty(); this.editing.set('new'); }
  edit(e: Evaluation) { const { ...copy } = e; delete (copy as { notes?: unknown }).notes; this.form = copy; this.editing.set(e.id!); }
  save() {
    const id = this.editing();
    const call = id === 'new' ? this.api.post('/api/evaluations', this.form) : this.api.put(`/api/evaluations/${id}`, this.form);
    call.subscribe({ next: () => { this.editing.set(null); this.load(); }, error: (e) => this.error.set(errorMessage(e)) });
  }
  remove(e: Evaluation) {
    if (!confirm(`Supprimer « ${e.titre} » ?`)) return;
    this.api.delete(`/api/evaluations/${e.id}`).subscribe({ next: () => this.load(), error: (err) => this.error.set(errorMessage(err)) });
  }
}

import { Component, OnInit, effect, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/auth.service';
import { ApiService, errorMessage } from '../../core/api.service';
import { Evaluation, Note } from '../../core/models';
import { ErrorComponent, fmtDate } from '../shared';

@Component({
  selector: 'app-notes',
  imports: [FormsModule, ErrorComponent],
  template: `
    <div class="page-head"><div><h1>{{ isStaff ? 'Notes' : 'Mes notes' }}</h1><p class="muted">evaluation-service · /api/notes</p></div></div>
    <app-error [message]="error()" />
    @if (isStaff) {
      <form class="card form inline" (ngSubmit)="add()" #f="ngForm">
        <label>Évaluation
          <select name="ev" [(ngModel)]="form.evaluationId" required>
            @for (e of evaluations(); track e.id) { <option [ngValue]="e.id">{{ e.titre }} (/{{ e.bareme }})</option> }
          </select>
        </label>
        <label>Id étudiant <input name="et" type="number" [(ngModel)]="form.etudiantId" required></label>
        <label>Note <input name="val" type="number" step="0.25" [(ngModel)]="form.valeur" required></label>
        <label>Appréciation <input name="app" [(ngModel)]="form.appreciation"></label>
        <button class="btn" [disabled]="f.invalid">Ajouter</button>
      </form>
    }
    <div class="card">
      <table>
        <thead><tr><th>Évaluation</th><th>Étudiant</th><th>Note</th><th>Appréciation</th><th>Saisie le</th><th></th></tr></thead>
        <tbody>
          @for (n of items(); track n.id) {
            <tr><td>{{ n.evaluation?.titre || (n.evaluation?.id ? '#' + n.evaluation?.id : 'Évaluation') }}</td><td>#{{ n.etudiantId }}</td>
              <td><strong>{{ n.valeur }}</strong></td><td>{{ n.appreciation || '—' }}</td><td>{{ fmtDate(n.dateSaisie) }}</td>
              <td class="right">@if (auth.hasRole('ADMIN')) { <button class="btn small danger" (click)="remove(n)">Supprimer</button> }</td></tr>
          } @empty { <tr><td colspan="6" class="empty">{{ loading() ? 'Chargement…' : 'Aucune note' }}</td></tr> }
        </tbody>
      </table>
    </div>
  `,
})
export class NotesComponent implements OnInit {
  readonly fmtDate = fmtDate;
  items = signal<Note[]>([]);
  evaluations = signal<Evaluation[]>([]);
  loading = signal(true);
  error = signal<string | null>(null);
  form = { evaluationId: null as number | null, etudiantId: null as number | null, valeur: null as number | null, appreciation: '' };
  isStaff: boolean;
  constructor(public auth: AuthService, private api: ApiService) {
    this.isStaff = auth.hasRole('ADMIN', 'ENSEIGNANT');
    effect(() => { if (this.auth.meLoaded()) this.load(); });
  }
  ngOnInit() {
    if (this.isStaff) this.api.get<Evaluation[]>('/api/evaluations').subscribe({ next: (l) => this.evaluations.set(l), error: () => {} });
  }
  load() {
    const path = this.isStaff ? '/api/notes' : `/api/notes/etudiant/${this.auth.myId()}`;
    if (!this.isStaff && !this.auth.myId()) { this.loading.set(false); return; }
    this.api.get<Note[]>(path).subscribe({
      next: (l) => { this.items.set(l); this.loading.set(false); },
      error: (e) => { this.error.set(errorMessage(e)); this.loading.set(false); },
    });
  }
  add() {
    const body = { evaluation: { id: this.form.evaluationId }, etudiantId: this.form.etudiantId,
                   valeur: this.form.valeur, appreciation: this.form.appreciation };
    this.api.post('/api/notes', body).subscribe({
      next: () => { this.form.valeur = null; this.form.appreciation = ''; this.load(); },
      error: (e) => this.error.set(errorMessage(e)),
    });
  }
  remove(n: Note) {
    if (!confirm('Supprimer cette note ?')) return;
    this.api.delete(`/api/notes/${n.id}`).subscribe({ next: () => this.load(), error: (e) => this.error.set(errorMessage(e)) });
  }
}

import { Component, effect, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/auth.service';
import { ApiService, errorMessage } from '../../core/api.service';
import { Bulletin } from '../../core/models';
import { ErrorComponent, fmtDate } from '../shared';

@Component({
  selector: 'app-bulletins',
  imports: [FormsModule, ErrorComponent],
  template: `
    <div class="page-head"><div><h1>{{ isStaff ? 'Bulletins' : 'Mes bulletins' }}</h1><p class="muted">evaluation-service · /api/bulletins</p></div></div>
    <app-error [message]="error()" />
    @if (auth.hasRole('ADMIN')) {
      <form class="card form inline" (ngSubmit)="add()" #f="ngForm">
        <label>Id étudiant <input name="et" type="number" [(ngModel)]="form.etudiantId" required></label>
        <label>Semestre <select name="sem" [(ngModel)]="form.semestre"><option>S1</option><option>S2</option></select></label>
        <label>Année <input name="an" [(ngModel)]="form.anneeUniversitaire" required placeholder="2026-2027"></label>
        <label>Moyenne <input name="moy" type="number" step="0.01" [(ngModel)]="form.moyenneGenerale"></label>
        <label>Mention <input name="men" [(ngModel)]="form.mention"></label>
        <button class="btn" [disabled]="f.invalid">Générer</button>
      </form>
    }
    <div class="grid cards">
      @for (b of items(); track b.id) {
        <div class="card">
          <span class="muted small">{{ b.semestre }} · {{ b.anneeUniversitaire }} · étudiant #{{ b.etudiantId }}</span>
          <div class="big">{{ b.moyenneGenerale ?? '—' }}<span class="muted small"> / 20</span></div>
          <span class="tag">{{ b.mention || 'Sans mention' }}</span>
          <p class="muted small">Généré le {{ fmtDate(b.dateGeneration) }}</p>
          @if (auth.hasRole('ADMIN')) { <button class="btn small danger" (click)="remove(b)">Supprimer</button> }
        </div>
      } @empty { <div class="card empty">{{ loading() ? 'Chargement…' : 'Aucun bulletin' }}</div> }
    </div>
  `,
})
export class BulletinsComponent {
  readonly fmtDate = fmtDate;
  items = signal<Bulletin[]>([]);
  loading = signal(true);
  error = signal<string | null>(null);
  form: Bulletin = { etudiantId: 0, semestre: 'S1', anneeUniversitaire: '2026-2027', moyenneGenerale: null, mention: '' };
  isStaff: boolean;
  constructor(public auth: AuthService, private api: ApiService) {
    this.isStaff = auth.hasRole('ADMIN', 'ENSEIGNANT');
    effect(() => { if (this.auth.meLoaded()) this.load(); });
  }
  load() {
    if (!this.isStaff && !this.auth.myId()) { this.loading.set(false); return; }
    const path = this.isStaff ? '/api/bulletins' : `/api/bulletins/etudiant/${this.auth.myId()}`;
    this.api.get<Bulletin[]>(path).subscribe({
      next: (l) => { this.items.set(l); this.loading.set(false); },
      error: (e) => { this.error.set(errorMessage(e)); this.loading.set(false); },
    });
  }
  add() {
    this.api.post('/api/bulletins', this.form).subscribe({ next: () => this.load(), error: (e) => this.error.set(errorMessage(e)) });
  }
  remove(b: Bulletin) {
    if (!confirm('Supprimer ce bulletin ?')) return;
    this.api.delete(`/api/bulletins/${b.id}`).subscribe({ next: () => this.load(), error: (e) => this.error.set(errorMessage(e)) });
  }
}

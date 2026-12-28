import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/auth.service';
import { ApiService, errorMessage } from '../../core/api.service';
import { Cours, InscriptionCours } from '../../core/models';
import { ErrorComponent, fmtDate } from '../shared';

const EMPTY: Cours = { code: '', intitule: '', filiere: '', niveau: '', coefficient: 1, volumeHoraire: 21, enseignantId: null };

@Component({
  selector: 'app-cours',
  imports: [FormsModule, ErrorComponent],
  template: `
    <div class="page-head">
      <div><h1>Cours</h1><p class="muted">cours-service · /api/cours</p></div>
      @if (canEdit) { <button class="btn" (click)="openNew()">{{ editing() === 'new' ? 'Fermer' : '+ Nouveau cours' }}</button> }
    </div>
    <app-error [message]="error()" />
    @if (info()) { <div class="alert ok">{{ info() }}</div> }

    @if (editing()) {
      <form class="card form" (ngSubmit)="save()" #f="ngForm">
        <div class="row">
          <label>Code <input name="code" [(ngModel)]="form.code" required></label>
          <label>Intitulé <input name="intitule" [(ngModel)]="form.intitule" required></label>
        </div>
        <div class="row">
          <label>Filière <input name="filiere" [(ngModel)]="form.filiere" required></label>
          <label>Niveau <input name="niveau" [(ngModel)]="form.niveau" required></label>
        </div>
        <div class="row">
          <label>Coefficient <input name="coef" type="number" step="0.5" [(ngModel)]="form.coefficient" required></label>
          <label>Volume horaire <input name="vh" type="number" [(ngModel)]="form.volumeHoraire" required></label>
          <label>Id enseignant (user-service) <input name="ens" type="number" [(ngModel)]="form.enseignantId"></label>
        </div>
        <div class="actions">
          <button type="button" class="btn ghost" (click)="editing.set(null)">Annuler</button>
          <button class="btn" [disabled]="f.invalid">Enregistrer</button>
        </div>
      </form>
    }

    <div class="card">
      <div class="toolbar">
        <input placeholder="Filtrer par filière" [(ngModel)]="filiere" name="fil" (keyup.enter)="load()">
        <button class="btn ghost small" (click)="load()">Filtrer</button>
      </div>
      <table>
        <thead><tr><th>Code</th><th>Intitulé</th><th>Filière</th><th>Niveau</th><th>Coef.</th><th>VH</th><th>Enseignant</th><th></th></tr></thead>
        <tbody>
          @for (c of items(); track c.id) {
            <tr>
              <td class="mono">{{ c.code }}</td><td>{{ c.intitule }}</td><td>{{ c.filiere }}</td><td>{{ c.niveau }}</td>
              <td>{{ c.coefficient }}</td><td>{{ c.volumeHoraire }} h</td><td>{{ c.enseignantId ? '#' + c.enseignantId : '—' }}</td>
              <td class="right">
                @if (auth.hasRole('ETUDIANT') && auth.myId()) { <button class="btn small" (click)="inscrire(c)">S'inscrire</button> }
                @if (canEdit) {
                  <button class="btn small ghost" (click)="showInscriptions(c)">Inscrits</button>
                  <button class="btn small ghost" (click)="edit(c)">Modifier</button>
                }
                @if (auth.hasRole('ADMIN')) { <button class="btn small danger" (click)="remove(c)">Supprimer</button> }
              </td>
            </tr>
          } @empty { <tr><td colspan="8" class="empty">{{ loading() ? 'Chargement…' : 'Aucun cours' }}</td></tr> }
        </tbody>
      </table>
    </div>

    @if (inscriptions(); as ins) {
      <div class="card">
        <h3>Inscrits — {{ inscriptionsCours() }}</h3>
        <table>
          <thead><tr><th>#</th><th>Étudiant</th><th>Date</th></tr></thead>
          <tbody>
            @for (i of ins; track i.id) { <tr><td>{{ i.id }}</td><td>#{{ i.etudiantId }}</td><td>{{ fmtDate(i.dateInscription) }}</td></tr> }
            @empty { <tr><td colspan="3" class="empty">Aucun inscrit</td></tr> }
          </tbody>
        </table>
      </div>
    }
  `,
})
export class CoursComponent implements OnInit {
  readonly fmtDate = fmtDate;
  items = signal<Cours[]>([]);
  loading = signal(true);
  error = signal<string | null>(null);
  info = signal<string | null>(null);
  editing = signal<'new' | number | null>(null);
  inscriptions = signal<InscriptionCours[] | null>(null);
  inscriptionsCours = signal('');
  form: Cours = { ...EMPTY };
  filiere = '';
  canEdit: boolean;

  constructor(public auth: AuthService, private api: ApiService) {
    this.canEdit = auth.hasRole('ADMIN', 'ENSEIGNANT');
  }
  ngOnInit() { this.load(); }

  load() {
    this.loading.set(true);
    this.api.get<Cours[]>('/api/cours', { filiere: this.filiere }).subscribe({
      next: (l) => { this.items.set(l); this.loading.set(false); },
      error: (e) => { this.error.set(errorMessage(e)); this.loading.set(false); },
    });
  }
  openNew() {
    if (this.editing() === 'new') { this.editing.set(null); return; }
    this.form = { ...EMPTY, enseignantId: this.auth.hasRole('ENSEIGNANT') ? this.auth.myId() : null };
    this.editing.set('new');
  }
  edit(c: Cours) { this.form = { ...c }; this.editing.set(c.id!); }
  save() {
    const id = this.editing();
    const call = id === 'new' ? this.api.post<Cours>('/api/cours', this.form) : this.api.put<Cours>(`/api/cours/${id}`, this.form);
    call.subscribe({
      next: (c) => { this.info.set(`Cours ${c.code} enregistré.`); this.editing.set(null); this.load(); },
      error: (e) => this.error.set(errorMessage(e)),
    });
  }
  remove(c: Cours) {
    if (!confirm(`Supprimer le cours ${c.code} ?`)) return;
    this.api.delete(`/api/cours/${c.id}`).subscribe({ next: () => this.load(), error: (e) => this.error.set(errorMessage(e)) });
  }
  inscrire(c: Cours) {
    this.api.post(`/api/cours/${c.id}/inscriptions`, { etudiantId: this.auth.myId() }).subscribe({
      next: () => this.info.set(`Inscription au cours ${c.code} enregistrée.`),
      error: (e) => this.error.set(errorMessage(e)),
    });
  }
  showInscriptions(c: Cours) {
    this.inscriptionsCours.set(`${c.code} ${c.intitule}`);
    this.api.get<InscriptionCours[]>(`/api/cours/${c.id}/inscriptions`).subscribe({
      next: (l) => this.inscriptions.set(l), error: (e) => this.error.set(errorMessage(e)),
    });
  }
}

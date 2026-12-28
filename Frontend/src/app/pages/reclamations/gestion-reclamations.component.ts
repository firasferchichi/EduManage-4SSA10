import { Component, OnInit, computed, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService, errorMessage } from '../../core/api.service';
import { CATEGORIES, Reclamation, STATUTS_RECLAMATION, StatutReclamation } from '../../core/models';
import { BadgeComponent, ErrorComponent, fmtDateTime } from '../shared';

@Component({
  selector: 'app-gestion-reclamations',
  imports: [FormsModule, ErrorComponent, BadgeComponent],
  template: `
    <div class="page-head">
      <div><h1>Traitement des réclamations</h1><p class="muted">reclamation-service · rôle ADMIN</p></div>
      <button class="btn ghost" (click)="load()">Actualiser</button>
    </div>
    <app-error [message]="error()" />
    @if (info()) { <div class="alert ok">{{ info() }}</div> }

    <div class="stats">
      @for (s of statuts; track s) {
        <button class="card stat clickable" [class.selected]="statut === s" (click)="statut = statut === s ? '' : s; load()">
          <span class="muted small">{{ s.replace('_', ' ') }}</span><strong>{{ count(s) }}</strong>
        </button>
      }
    </div>

    <div class="split">
      <div class="card">
        <div class="toolbar">
          <input placeholder="Référence, objet…" [(ngModel)]="q" name="q">
          <select [(ngModel)]="categorie" name="cat">
            <option value="">Toutes catégories</option>
            @for (c of categories; track c) { <option [value]="c">{{ c }}</option> }
          </select>
        </div>
        <table>
          <thead><tr><th>Référence</th><th>Objet</th><th>Auteur</th><th>Priorité</th><th>Statut</th><th>Date</th></tr></thead>
          <tbody>
            @for (r of filtered(); track r.id) {
              <tr class="clickable" [class.selected]="selected()?.id === r.id" (click)="select(r)">
                <td class="mono small">{{ r.reference }}</td>
                <td>{{ r.objet }}</td>
                <td class="small">{{ r.typeAuteur }} #{{ r.auteurId }}</td>
                <td><app-badge [value]="r.priorite" /></td>
                <td><app-badge [value]="r.statut" /></td>
                <td class="small">{{ fmt(r.dateCreation) }}</td>
              </tr>
            } @empty {
              <tr><td colspan="6" class="empty">{{ loading() ? 'Chargement…' : 'Aucune réclamation' }}</td></tr>
            }
          </tbody>
        </table>
      </div>

      @if (selected(); as r) {
        <div class="card detail">
          <span class="mono muted small">{{ r.reference }}</span>
          <h3>{{ r.objet }}</h3>
          <div class="badges"><app-badge [value]="r.statut" /><app-badge [value]="r.priorite" /><span class="tag">{{ r.categorie }}</span></div>
          <p>{{ r.description }}</p>
          <p class="muted small">{{ r.typeAuteur }} #{{ r.auteurId }} · déposée le {{ fmt(r.dateCreation) }}
            @if (r.dateCloture) { · clôturée le {{ fmt(r.dateCloture) }} }</p>
          @if (r.reponse) { <div class="reply"><strong>Réponse</strong><p>{{ r.reponse }}</p></div> }

          @if (r.statut !== 'RESOLUE' && r.statut !== 'REJETEE') {
            <form class="form" (ngSubmit)="traiter(r)">
              <label>Nouveau statut
                <select name="ns" [(ngModel)]="nouveauStatut">
                  <option value="EN_COURS">EN COURS</option>
                  <option value="RESOLUE">RÉSOLUE</option>
                  <option value="REJETEE">REJETÉE</option>
                </select>
              </label>
              <label>Réponse {{ nouveauStatut === 'EN_COURS' ? '(facultative)' : '(obligatoire pour clôturer)' }}
                <textarea name="rep" rows="4" [(ngModel)]="reponse" maxlength="2000"></textarea>
              </label>
              <div class="actions"><button class="btn">Valider</button></div>
            </form>
          } @else {
            <p class="muted small">Réclamation clôturée : elle ne peut plus changer de statut.</p>
          }
          <div class="actions left"><button class="btn small danger" (click)="remove(r)">Supprimer</button></div>
        </div>
      }
    </div>
  `,
})
export class GestionReclamationsComponent implements OnInit {
  readonly statuts = STATUTS_RECLAMATION;
  readonly categories = CATEGORIES;
  readonly fmt = fmtDateTime;
  all = signal<Reclamation[]>([]);
  items = signal<Reclamation[]>([]);
  selected = signal<Reclamation | null>(null);
  loading = signal(true);
  error = signal<string | null>(null);
  info = signal<string | null>(null);
  statut: StatutReclamation | '' = '';
  categorie = '';
  q = '';
  nouveauStatut: StatutReclamation = 'EN_COURS';
  reponse = '';

  constructor(private api: ApiService) {}
  ngOnInit() { this.load(); }

  count = (s: StatutReclamation) => this.all().filter((r) => r.statut === s).length;
  filtered = () => {
    const q = this.q.toLowerCase();
    return this.items().filter((r) => (!this.categorie || r.categorie === this.categorie) &&
      (!q || `${r.reference} ${r.objet} ${r.description}`.toLowerCase().includes(q)));
  };

  load() {
    this.loading.set(true);
    this.api.get<Reclamation[]>('/api/reclamations').subscribe({
      next: (l) => {
        this.all.set(l);
        this.items.set(this.statut ? l.filter((r) => r.statut === this.statut) : l);
        const sel = this.selected();
        this.selected.set(sel ? l.find((r) => r.id === sel.id) ?? null : null);
        this.loading.set(false);
      },
      error: (e) => { this.error.set(errorMessage(e)); this.loading.set(false); },
    });
  }

  select(r: Reclamation) {
    this.selected.set(r); this.info.set(null); this.error.set(null);
    this.nouveauStatut = r.statut === 'EN_ATTENTE' ? 'EN_COURS' : 'RESOLUE';
    this.reponse = r.reponse ?? '';
  }

  traiter(r: Reclamation) {
    this.error.set(null);
    this.api.patch<Reclamation>(`/api/reclamations/${r.id}/statut`, { statut: this.nouveauStatut, reponse: this.reponse || null })
      .subscribe({
        next: (u) => { this.info.set(`${u.reference} → ${u.statut}`); this.selected.set(u); this.load(); },
        error: (e) => this.error.set(errorMessage(e)),
      });
  }

  remove(r: Reclamation) {
    if (!confirm(`Supprimer la réclamation ${r.reference} ?`)) return;
    this.api.delete(`/api/reclamations/${r.id}`).subscribe({
      next: () => { this.selected.set(null); this.info.set(`${r.reference} supprimée.`); this.load(); },
      error: (e) => this.error.set(errorMessage(e)),
    });
  }
}

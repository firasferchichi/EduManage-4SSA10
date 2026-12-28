import { Component, OnInit, computed, effect, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/auth.service';
import { ApiService, errorMessage } from '../../core/api.service';
import { CATEGORIES, PRIORITES, Reclamation, ReclamationRequest, TypeAuteur } from '../../core/models';
import { BadgeComponent, ErrorComponent, fmtDateTime } from '../shared';

@Component({
  selector: 'app-mes-reclamations',
  imports: [FormsModule, ErrorComponent, BadgeComponent],
  template: `
    <div class="page-head">
      <div><h1>Mes réclamations</h1><p class="muted">reclamation-service · GET /api/reclamations/auteur/{{ typeAuteur() }}/{{ auth.myId() ?? '…' }}</p></div>
      @if (auth.myId()) {
        <button class="btn" (click)="openNew()">{{ editing() === 'new' ? 'Fermer' : '+ Déposer une réclamation' }}</button>
      }
    </div>
    <app-error [message]="error()" />
    @if (info()) { <div class="alert ok">{{ info() }}</div> }
    @if (auth.meLoaded() && !auth.myId()) {
      <div class="alert info">Votre compte n'a pas de profil user-service : impossible de déposer une réclamation.</div>
    }

    @if (editing()) {
      <form class="card form" (ngSubmit)="submit()" #f="ngForm">
        <h3>{{ editing() === 'new' ? 'Nouvelle réclamation' : 'Modifier la réclamation' }}</h3>
        <label>Objet <input name="objet" [(ngModel)]="form.objet" required minlength="5" maxlength="150" placeholder="Ex : Erreur dans ma note de Java"></label>
        <label>Description
          <textarea name="description" rows="5" [(ngModel)]="form.description" required minlength="10" maxlength="2000"
            placeholder="Expliquez votre demande (10 caractères minimum)"></textarea>
        </label>
        <div class="row">
          <label>Catégorie
            <select name="categorie" [(ngModel)]="form.categorie">
              @for (c of categories; track c) { <option [value]="c">{{ c }}</option> }
            </select>
          </label>
          <label>Priorité
            <select name="priorite" [(ngModel)]="form.priorite">
              @for (p of priorites; track p) { <option [value]="p">{{ p }}</option> }
            </select>
          </label>
        </div>
        <div class="actions">
          <button type="button" class="btn ghost" (click)="editing.set(null)">Annuler</button>
          <button class="btn" [disabled]="f.invalid || busy()">{{ editing() === 'new' ? 'Déposer' : 'Enregistrer' }}</button>
        </div>
      </form>
    }

    <div class="stats">
      @for (s of stats(); track s.label) {
        <div class="card stat"><span class="muted small">{{ s.label }}</span><strong>{{ s.value }}</strong></div>
      }
    </div>

    <div class="list">
      @for (r of items(); track r.id) {
        <div class="card item">
          <div class="item-head">
            <div>
              <span class="mono muted small">{{ r.reference }}</span>
              <h3>{{ r.objet }}</h3>
            </div>
            <div class="badges">
              <app-badge [value]="r.priorite" />
              <app-badge [value]="r.statut" />
            </div>
          </div>
          <p>{{ r.description }}</p>
          <div class="meta muted small">
            <span class="tag">{{ r.categorie }}</span>
            <span>Déposée le {{ fmt(r.dateCreation) }}</span>
            @if (r.dateCloture) { <span>· Clôturée le {{ fmt(r.dateCloture) }}</span> }
          </div>
          @if (r.reponse) {
            <div class="reply"><strong>Réponse de l'administration</strong><p>{{ r.reponse }}</p></div>
          }
          @if (r.statut === 'EN_ATTENTE') {
            <div class="actions left"><button class="btn small ghost" (click)="edit(r)">Modifier</button></div>
          }
        </div>
      } @empty {
        <div class="card empty">{{ loading() ? 'Chargement…' : 'Aucune réclamation pour le moment.' }}</div>
      }
    </div>
  `,
})
export class MesReclamationsComponent implements OnInit {
  readonly categories = CATEGORIES;
  readonly priorites = PRIORITES;
  readonly fmt = fmtDateTime;
  items = signal<Reclamation[]>([]);
  loading = signal(true);
  busy = signal(false);
  error = signal<string | null>(null);
  info = signal<string | null>(null);
  editing = signal<'new' | string | null>(null);
  form = this.empty();

  readonly typeAuteur = computed<TypeAuteur>(() => (this.auth.hasRole('ENSEIGNANT') ? 'ENSEIGNANT' : 'ETUDIANT'));
  readonly stats = computed(() => {
    const l = this.items();
    return [
      { label: 'Total', value: l.length },
      { label: 'En attente', value: l.filter((r) => r.statut === 'EN_ATTENTE').length },
      { label: 'En cours', value: l.filter((r) => r.statut === 'EN_COURS').length },
      { label: 'Clôturées', value: l.filter((r) => r.statut === 'RESOLUE' || r.statut === 'REJETEE').length },
    ];
  });

  constructor(public auth: AuthService, private api: ApiService) {
    // on attend le profil user-service (id de l'auteur) avant de charger
    effect(() => { if (this.auth.meLoaded()) this.load(); });
  }
  ngOnInit() {}

  empty(): ReclamationRequest {
    return { objet: '', description: '', categorie: 'NOTE', priorite: 'MOYENNE', auteurId: 0, typeAuteur: 'ETUDIANT' };
  }

  load() {
    const id = this.auth.myId();
    if (!id) { this.loading.set(false); return; }
    this.api.get<Reclamation[]>(`/api/reclamations/auteur/${this.typeAuteur()}/${id}`).subscribe({
      next: (l) => { this.items.set(l); this.loading.set(false); },
      error: (e) => { this.error.set(errorMessage(e)); this.loading.set(false); },
    });
  }

  openNew() {
    this.info.set(null);
    if (this.editing() === 'new') { this.editing.set(null); return; }
    this.form = this.empty();
    this.editing.set('new');
  }

  edit(r: Reclamation) {
    this.form = { objet: r.objet, description: r.description, categorie: r.categorie, priorite: r.priorite,
                  auteurId: r.auteurId, typeAuteur: r.typeAuteur };
    this.editing.set(r.id);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  submit() {
    const body: ReclamationRequest = { ...this.form, auteurId: this.auth.myId()!, typeAuteur: this.typeAuteur() };
    const id = this.editing();
    this.busy.set(true); this.error.set(null);
    const call = id === 'new'
      ? this.api.post<Reclamation>('/api/reclamations', body)
      : this.api.put<Reclamation>(`/api/reclamations/${id}`, body);
    call.subscribe({
      next: (r) => {
        this.info.set(id === 'new' ? `Réclamation ${r.reference} déposée.` : `Réclamation ${r.reference} modifiée.`);
        this.editing.set(null); this.busy.set(false); this.load();
      },
      error: (e) => { this.error.set(errorMessage(e)); this.busy.set(false); },
    });
  }
}

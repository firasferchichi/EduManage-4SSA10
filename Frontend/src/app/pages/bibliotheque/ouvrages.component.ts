import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/auth.service';
import { ApiService, errorMessage } from '../../core/api.service';
import { Exemplaire, Ouvrage } from '../../core/models';
import { ErrorComponent } from '../shared';

const EMPTY: Ouvrage = { isbn: '', titre: '', auteur: '', categorie: '', anneeEdition: null };

@Component({
  selector: 'app-ouvrages',
  imports: [FormsModule, ErrorComponent],
  template: `
    <div class="page-head">
      <div><h1>Catalogue</h1><p class="muted">bibliotheque · /api/ouvrages</p></div>
      @if (isBiblio) { <button class="btn" (click)="showForm.set(!showForm())">{{ showForm() ? 'Fermer' : '+ Nouvel ouvrage' }}</button> }
    </div>
    <app-error [message]="error()" />
    @if (info()) { <div class="alert ok">{{ info() }}</div> }

    @if (showForm()) {
      <form class="card form" (ngSubmit)="create()" #f="ngForm">
        <div class="row">
          <label>Titre <input name="titre" [(ngModel)]="form.titre" required></label>
          <label>Auteur <input name="auteur" [(ngModel)]="form.auteur" required></label>
        </div>
        <div class="row">
          <label>ISBN <input name="isbn" [(ngModel)]="form.isbn" required></label>
          <label>Catégorie <input name="cat" [(ngModel)]="form.categorie"></label>
          <label>Année <input name="annee" type="number" [(ngModel)]="form.anneeEdition"></label>
        </div>
        <div class="actions"><button class="btn" [disabled]="f.invalid">Ajouter</button></div>
      </form>
    }

    <div class="card">
      <div class="toolbar">
        <input placeholder="Rechercher un titre" [(ngModel)]="titre" name="t" (keyup.enter)="load()">
        <button class="btn ghost small" (click)="load()">Rechercher</button>
      </div>
      <table>
        <thead><tr><th>Titre</th><th>Auteur</th><th>Catégorie</th><th>Année</th><th>ISBN</th><th></th></tr></thead>
        <tbody>
          @for (o of items(); track o.id) {
            <tr>
              <td><strong>{{ o.titre }}</strong></td><td>{{ o.auteur }}</td><td>{{ o.categorie || '—' }}</td>
              <td>{{ o.anneeEdition || '—' }}</td><td class="mono small">{{ o.isbn }}</td>
              <td class="right">
                @if (canReserve && auth.myId()) { <button class="btn small" (click)="reserver(o)">Réserver</button> }
                @if (isBiblio) { <button class="btn small ghost" (click)="cible.set(o)">+ Exemplaire</button> }
              </td>
            </tr>
          } @empty { <tr><td colspan="6" class="empty">{{ loading() ? 'Chargement…' : 'Aucun ouvrage' }}</td></tr> }
        </tbody>
      </table>
    </div>

    @if (cible(); as o) {
      <form class="card form inline" (ngSubmit)="ajouterExemplaire(o)" #g="ngForm">
        <strong>Exemplaire de « {{ o.titre }} »</strong>
        <label>Code-barres <input name="cb" [(ngModel)]="exemplaire.codeBarre" required></label>
        <label>État
          <select name="etat" [(ngModel)]="exemplaire.etat"><option>NEUF</option><option>BON</option><option>USE</option></select>
        </label>
        <button class="btn" [disabled]="g.invalid">Ajouter</button>
        <button type="button" class="btn ghost" (click)="cible.set(null)">Fermer</button>
      </form>
    }
  `,
})
export class OuvragesComponent implements OnInit {
  items = signal<Ouvrage[]>([]);
  loading = signal(true);
  error = signal<string | null>(null);
  info = signal<string | null>(null);
  showForm = signal(false);
  cible = signal<Ouvrage | null>(null);
  form: Ouvrage = { ...EMPTY };
  exemplaire: Exemplaire = { codeBarre: '', etat: 'NEUF' };
  titre = '';
  isBiblio: boolean;
  canReserve: boolean;

  constructor(public auth: AuthService, private api: ApiService) {
    this.isBiblio = auth.hasRole('ADMIN', 'BIBLIOTHECAIRE');
    this.canReserve = auth.hasRole('ETUDIANT', 'ENSEIGNANT');
  }
  ngOnInit() { this.load(); }
  load() {
    this.api.get<Ouvrage[]>('/api/ouvrages', { titre: this.titre }).subscribe({
      next: (l) => { this.items.set(l); this.loading.set(false); },
      error: (e) => { this.error.set(errorMessage(e)); this.loading.set(false); },
    });
  }
  create() {
    this.api.post<Ouvrage>('/api/ouvrages', this.form).subscribe({
      next: (o) => { this.info.set(`« ${o.titre} » ajouté au catalogue.`); this.form = { ...EMPTY }; this.showForm.set(false); this.load(); },
      error: (e) => this.error.set(errorMessage(e)),
    });
  }
  ajouterExemplaire(o: Ouvrage) {
    this.api.post<Exemplaire>(`/api/ouvrages/${o.id}/exemplaires`, this.exemplaire).subscribe({
      next: (ex) => { this.info.set(`Exemplaire ${ex.codeBarre} ajouté (id ${ex.id}, à utiliser pour un emprunt).`); this.exemplaire = { codeBarre: '', etat: 'NEUF' }; },
      error: (e) => this.error.set(errorMessage(e)),
    });
  }
  reserver(o: Ouvrage) {
    this.api.post('/api/reservations', { etudiantId: this.auth.myId(), ouvrage: { id: o.id } }).subscribe({
      next: () => this.info.set(`Réservation de « ${o.titre} » enregistrée. Vous recevrez une notification.`),
      error: (e) => this.error.set(errorMessage(e)),
    });
  }
}

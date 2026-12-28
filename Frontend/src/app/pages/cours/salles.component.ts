import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/auth.service';
import { ApiService, errorMessage } from '../../core/api.service';
import { Salle } from '../../core/models';
import { ErrorComponent } from '../shared';

@Component({
  selector: 'app-salles',
  imports: [FormsModule, ErrorComponent],
  template: `
    <div class="page-head"><div><h1>Salles</h1><p class="muted">cours-service · /api/salles</p></div></div>
    <app-error [message]="error()" />
    @if (isAdmin) {
      <form class="card form inline" (ngSubmit)="save()" #f="ngForm">
        <label>Code <input name="code" [(ngModel)]="form.code" required></label>
        <label>Bâtiment <input name="bat" [(ngModel)]="form.batiment" required></label>
        <label>Capacité <input name="cap" type="number" [(ngModel)]="form.capacite" required min="1"></label>
        <button class="btn" [disabled]="f.invalid">{{ form.id ? 'Enregistrer' : 'Ajouter' }}</button>
        @if (form.id) { <button type="button" class="btn ghost" (click)="reset()">Annuler</button> }
      </form>
    }
    <div class="card">
      <table>
        <thead><tr><th>Code</th><th>Bâtiment</th><th>Capacité</th><th></th></tr></thead>
        <tbody>
          @for (s of items(); track s.id) {
            <tr><td class="mono">{{ s.code }}</td><td>{{ s.batiment }}</td><td>{{ s.capacite }} places</td>
              <td class="right">@if (isAdmin) {
                <button class="btn small ghost" (click)="edit(s)">Modifier</button>
                <button class="btn small danger" (click)="remove(s)">Supprimer</button> }</td></tr>
          } @empty { <tr><td colspan="4" class="empty">{{ loading() ? 'Chargement…' : 'Aucune salle' }}</td></tr> }
        </tbody>
      </table>
    </div>
  `,
})
export class SallesComponent implements OnInit {
  items = signal<Salle[]>([]);
  loading = signal(true);
  error = signal<string | null>(null);
  form: Salle = { code: '', batiment: '', capacite: 30 };
  isAdmin: boolean;
  constructor(auth: AuthService, private api: ApiService) { this.isAdmin = auth.hasRole('ADMIN'); }
  ngOnInit() { this.load(); }
  edit(s: Salle) { this.form = { ...s }; }
  reset() { this.form = { code: '', batiment: '', capacite: 30 }; }
  load() {
    this.api.get<Salle[]>('/api/salles').subscribe({
      next: (l) => { this.items.set(l); this.loading.set(false); },
      error: (e) => { this.error.set(errorMessage(e)); this.loading.set(false); },
    });
  }
  save() {
    const call = this.form.id ? this.api.put(`/api/salles/${this.form.id}`, this.form) : this.api.post('/api/salles', this.form);
    call.subscribe({ next: () => { this.reset(); this.load(); }, error: (e) => this.error.set(errorMessage(e)) });
  }
  remove(s: Salle) {
    if (!confirm(`Supprimer la salle ${s.code} ?`)) return;
    this.api.delete(`/api/salles/${s.id}`).subscribe({ next: () => this.load(), error: (e) => this.error.set(errorMessage(e)) });
  }
}

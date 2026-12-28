import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService, errorMessage } from '../../core/api.service';
import { Emprunt } from '../../core/models';
import { BadgeComponent, ErrorComponent, fmtDate } from '../shared';

@Component({
  selector: 'app-emprunts',
  imports: [FormsModule, ErrorComponent, BadgeComponent],
  template: `
    <div class="page-head"><div><h1>Emprunts</h1><p class="muted">bibliotheque · /api/emprunts</p></div></div>
    <app-error [message]="error()" />
    @if (info()) { <div class="alert ok">{{ info() }}</div> }
    <form class="card form inline" (ngSubmit)="creer()" #f="ngForm">
      <strong>Nouvel emprunt (14 jours)</strong>
      <label>Id exemplaire <input name="ex" type="number" [(ngModel)]="exemplaireId" required></label>
      <label>Id étudiant <input name="et" type="number" [(ngModel)]="etudiantId" required></label>
      <button class="btn" [disabled]="f.invalid">Enregistrer</button>
    </form>
    <form class="card form inline" (ngSubmit)="retour()" #g="ngForm">
      <strong>Retour d'un emprunt</strong>
      <label>Id emprunt <input name="em" type="number" [(ngModel)]="empruntId" required></label>
      <button class="btn ghost" [disabled]="g.invalid">Valider le retour</button>
    </form>
    <div class="card">
      <div class="toolbar"><h3>Emprunts en retard</h3><button class="btn small ghost" (click)="load()">Actualiser</button></div>
      <table>
        <thead><tr><th>#</th><th>Étudiant</th><th>Exemplaire</th><th>Emprunté le</th><th>Retour prévu</th><th>Statut</th><th></th></tr></thead>
        <tbody>
          @for (e of retards(); track e.id) {
            <tr><td>{{ e.id }}</td><td>#{{ e.etudiantId }}</td><td>{{ e.exemplaire.codeBarre }}</td>
              <td>{{ fmtDate(e.dateEmprunt) }}</td><td>{{ fmtDate(e.dateRetourPrevue) }}</td>
              <td><app-badge [value]="e.statut" /></td>
              <td class="right"><button class="btn small" (click)="empruntId = e.id; retour()">Retour</button></td></tr>
          } @empty { <tr><td colspan="7" class="empty">Aucun emprunt en retard</td></tr> }
        </tbody>
      </table>
    </div>
  `,
})
export class EmpruntsComponent implements OnInit {
  readonly fmtDate = fmtDate;
  retards = signal<Emprunt[]>([]);
  error = signal<string | null>(null);
  info = signal<string | null>(null);
  exemplaireId: number | null = null;
  etudiantId: number | null = null;
  empruntId: number | null = null;
  constructor(private api: ApiService) {}
  ngOnInit() { this.load(); }
  load() {
    this.api.get<Emprunt[]>('/api/emprunts/retards').subscribe({
      next: (l) => this.retards.set(l), error: (e) => this.error.set(errorMessage(e)),
    });
  }
  creer() {
    this.api.post<Emprunt>('/api/emprunts', { etudiantId: this.etudiantId, exemplaire: { id: this.exemplaireId } }).subscribe({
      next: (e) => { this.info.set(`Emprunt #${e.id} enregistré, retour prévu le ${fmtDate(e.dateRetourPrevue)}.`); this.exemplaireId = null; },
      error: (e) => this.error.set(errorMessage(e)),
    });
  }
  retour() {
    this.api.patch<Emprunt>(`/api/emprunts/${this.empruntId}/retour`).subscribe({
      next: (e) => { this.info.set(`Emprunt #${e.id} retourné.`); this.empruntId = null; this.load(); },
      error: (e) => this.error.set(errorMessage(e)),
    });
  }
}

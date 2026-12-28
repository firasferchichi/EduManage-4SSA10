import { Component, effect, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/auth.service';
import { ApiService, errorMessage } from '../../core/api.service';
import { Facture, PaiementRequest, Tarif } from '../../core/models';
import { BadgeComponent, ErrorComponent, fmtDate, fmtMoney } from '../shared';

@Component({
  selector: 'app-frais',
  imports: [FormsModule, ErrorComponent, BadgeComponent],
  template: `
    <div class="page-head"><div><h1>Frais & factures</h1><p class="muted">frais-service · /api/tarifs · /api/factures</p></div></div>
    <app-error [message]="error()" />
    @if (info()) { <div class="alert ok">{{ info() }}</div> }

    <div class="card">
      <h3>Tarifs</h3>
      @if (isAdmin) {
        <form class="form inline" (ngSubmit)="addTarif()" #t="ngForm">
          <label>Libellé <input name="lib" [(ngModel)]="tarif.libelle" required></label>
          <label>Description <input name="desc" [(ngModel)]="tarif.description"></label>
          <label>Montant (DT) <input name="mt" type="number" step="0.001" [(ngModel)]="tarif.montant" required></label>
          <button class="btn" [disabled]="t.invalid">Ajouter</button>
        </form>
      }
      <table>
        <thead><tr><th>Libellé</th><th>Description</th><th>Montant</th><th>Actif</th></tr></thead>
        <tbody>
          @for (t of tarifs(); track t.id) {
            <tr><td><strong>{{ t.libelle }}</strong></td><td>{{ t.description }}</td><td>{{ money(t.montant) }}</td>
              <td><app-badge [value]="t.actif ? 'ACTIF' : 'INACTIF'" /></td></tr>
          } @empty { <tr><td colspan="4" class="empty">Aucun tarif</td></tr> }
        </tbody>
      </table>
    </div>

    <div class="card">
      <div class="toolbar">
        <h3>{{ isAdmin ? 'Factures' : 'Mes factures' }}</h3>
        @if (isAdmin) {
          <input type="number" placeholder="Filtrer par id étudiant" [(ngModel)]="etudiantFilter" name="ef" (keyup.enter)="loadFactures()">
          <button class="btn small ghost" (click)="loadFactures()">Filtrer</button>
        }
      </div>
      <table>
        <thead><tr><th>Numéro</th><th>Étudiant</th><th>Émise le</th><th>Total</th><th>Payé</th><th>Reste</th><th>Statut</th><th></th></tr></thead>
        <tbody>
          @for (f of factures(); track f.id) {
            <tr>
              <td class="mono">{{ f.numero }}</td><td>#{{ f.etudiantId }}</td><td>{{ fmtDate(f.dateEmission) }}</td>
              <td>{{ money(f.montantTotal) }}</td><td>{{ money(f.montantPaye) }}</td><td><strong>{{ money(f.montantRestant) }}</strong></td>
              <td><app-badge [value]="f.statut" /></td>
              <td class="right">
                <button class="btn small ghost" (click)="pdf(f)">PDF</button>
                @if (isAdmin && f.statut !== 'PAYEE' && f.statut !== 'ANNULEE') {
                  <button class="btn small" (click)="payer.set(f); paiement.montant = f.montantRestant">Paiement</button>
                  <button class="btn small danger" (click)="annuler(f)">Annuler</button>
                }
              </td>
            </tr>
          } @empty { <tr><td colspan="8" class="empty">{{ loading() ? 'Chargement…' : 'Aucune facture' }}</td></tr> }
        </tbody>
      </table>
    </div>

    @if (payer(); as f) {
      <form class="card form inline" (ngSubmit)="enregistrerPaiement(f)" #p="ngForm">
        <strong>Paiement — {{ f.numero }}</strong>
        <label>Montant <input name="m" type="number" step="0.001" [(ngModel)]="paiement.montant" required></label>
        <label>Méthode
          <select name="me" [(ngModel)]="paiement.methode"><option>ESPECES</option><option>CHEQUE</option><option>VIREMENT</option><option>CARTE</option></select>
        </label>
        <label>Référence <input name="r" [(ngModel)]="paiement.reference"></label>
        <button class="btn" [disabled]="p.invalid">Enregistrer</button>
        <button type="button" class="btn ghost" (click)="payer.set(null)">Fermer</button>
      </form>
    }
  `,
})
export class FraisComponent {
  readonly fmtDate = fmtDate;
  readonly money = fmtMoney;
  tarifs = signal<Tarif[]>([]);
  factures = signal<Facture[]>([]);
  payer = signal<Facture | null>(null);
  loading = signal(true);
  error = signal<string | null>(null);
  info = signal<string | null>(null);
  tarif: Tarif = { libelle: '', description: '', montant: 0, actif: true };
  paiement: PaiementRequest = { montant: 0, methode: 'ESPECES', reference: '' };
  etudiantFilter: number | null = null;
  isAdmin: boolean;

  constructor(public auth: AuthService, private api: ApiService) {
    this.isAdmin = auth.hasRole('ADMIN');
    this.loadTarifs();
    effect(() => { if (this.auth.meLoaded()) this.loadFactures(); });
  }
  loadTarifs() {
    this.api.get<Tarif[]>('/api/tarifs').subscribe({ next: (l) => this.tarifs.set(l), error: (e) => this.error.set(errorMessage(e)) });
  }
  loadFactures() {
    const etudiantId = this.isAdmin ? this.etudiantFilter : this.auth.myId();
    if (!this.isAdmin && !etudiantId) { this.loading.set(false); return; }
    this.api.get<Facture[]>('/api/factures', { etudiantId }).subscribe({
      next: (l) => { this.factures.set(l); this.loading.set(false); },
      error: (e) => { this.error.set(errorMessage(e)); this.loading.set(false); },
    });
  }
  addTarif() {
    this.api.post('/api/tarifs', this.tarif).subscribe({
      next: () => { this.tarif = { libelle: '', description: '', montant: 0, actif: true }; this.loadTarifs(); },
      error: (e) => this.error.set(errorMessage(e)),
    });
  }
  enregistrerPaiement(f: Facture) {
    this.api.post<Facture>(`/api/factures/${f.id}/paiements`, this.paiement).subscribe({
      next: (u) => { this.info.set(`Paiement enregistré sur ${u.numero} — reste ${fmtMoney(u.montantRestant)}.`); this.payer.set(null); this.loadFactures(); },
      error: (e) => this.error.set(errorMessage(e)),
    });
  }
  annuler(f: Facture) {
    if (!confirm(`Annuler la facture ${f.numero} ?`)) return;
    this.api.patch(`/api/factures/${f.id}/annuler`).subscribe({ next: () => this.loadFactures(), error: (e) => this.error.set(errorMessage(e)) });
  }
  pdf(f: Facture) {
    this.api.blob(`/api/factures/${f.id}/pdf`).subscribe({
      next: (b) => { const url = URL.createObjectURL(b); const a = document.createElement('a');
                     a.href = url; a.download = `facture-${f.numero}.pdf`; a.click(); URL.revokeObjectURL(url); },
      error: (e) => this.error.set(errorMessage(e)),
    });
  }
}

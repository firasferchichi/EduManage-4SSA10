import { Component, input } from '@angular/core';

/** Bandeau d'erreur réutilisable. */
@Component({
  selector: 'app-error',
  template: `@if (message()) { <div class="alert error">{{ message() }}</div> }`,
})
export class ErrorComponent {
  message = input<string | null>(null);
}

/** Pastille de statut colorée. */
@Component({
  selector: 'app-badge',
  template: `<span class="badge" [class]="'badge b-' + tone()">{{ label() }}</span>`,
})
export class BadgeComponent {
  value = input.required<string>();
  label = () => this.value().replace(/_/g, ' ').toLowerCase();
  tone = () => {
    const v = this.value();
    if (['RESOLUE', 'PAYEE', 'CONFIRMEE', 'PUBLIEE', 'RETOURNE', 'ENVOYEE', 'DISPONIBLE', 'true'].includes(v)) return 'ok';
    if (['REJETEE', 'ANNULEE', 'EN_RETARD', 'ECHEC', 'URGENTE', 'false'].includes(v)) return 'ko';
    if (['EN_COURS', 'PARTIELLEMENT_PAYEE', 'HAUTE', 'PLANIFIEE'].includes(v)) return 'warn';
    return 'neutral';
  };
}

export function fmtDate(v: string | null | undefined): string {
  if (!v) return '—';
  const d = new Date(v);
  return isNaN(d.getTime()) ? v : d.toLocaleDateString('fr-FR', { day: '2-digit', month: 'short', year: 'numeric' });
}
export function fmtDateTime(v: string | null | undefined): string {
  if (!v) return '—';
  const d = new Date(v);
  return isNaN(d.getTime()) ? v : d.toLocaleString('fr-FR', { day: '2-digit', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit' });
}
export function fmtMoney(v: number | null | undefined): string {
  return v == null ? '—' : Number(v).toLocaleString('fr-FR', { minimumFractionDigits: 3, maximumFractionDigits: 3 }) + ' DT';
}

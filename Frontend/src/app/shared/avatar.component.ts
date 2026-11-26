import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';

const PALETTE = [
  'linear-gradient(135deg,#1d4ed8,#3b82f6)',
  'linear-gradient(135deg,#0e7490,#0ea5b7)',
  'linear-gradient(135deg,#7c3aed,#a78bfa)',
  'linear-gradient(135deg,#be185d,#f472b6)',
  'linear-gradient(135deg,#b45309,#f59e0b)',
  'linear-gradient(135deg,#15803d,#22c55e)',
  'linear-gradient(135deg,#334155,#64748b)',
];

/** Avatar à initiales, couleur stable dérivée du nom. */
@Component({
  selector: 'app-avatar',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  host: { style: 'display:inline-flex' },
  template: `<span class="avatar" [class.xl]="size() === 'xl'" [style.background]="color()">{{ initials() }}</span>`,
})
export class AvatarComponent {
  prenom = input('');
  nom = input('');
  size = input<'md' | 'xl'>('md');

  initials = computed(() => ((this.prenom()[0] ?? '') + (this.nom()[0] ?? '')).toUpperCase() || '?');

  color = computed(() => {
    const s = this.prenom() + this.nom();
    let h = 0;
    for (let i = 0; i < s.length; i++) h = (h * 31 + s.charCodeAt(i)) >>> 0;
    return PALETTE[h % PALETTE.length];
  });
}

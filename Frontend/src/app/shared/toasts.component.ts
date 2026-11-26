import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { ToastService } from '../core/services/toast.service';
import { IconComponent } from './icon.component';

@Component({
  selector: 'app-toasts',
  standalone: true,
  imports: [IconComponent],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="toasts" aria-live="polite">
      @for (t of toast.toasts(); track t.id) {
        <div class="toast" [class]="t.type">
          <span class="t-icon">
            <app-icon [name]="t.type === 'success' ? 'check' : t.type === 'error' ? 'alert' : 'info'" [size]="16" />
          </span>
          <span>{{ t.message }}</span>
          <button type="button" (click)="toast.dismiss(t.id)" aria-label="Fermer"><app-icon name="x" [size]="16" /></button>
        </div>
      }
    </div>
  `,
})
export class ToastsComponent {
  toast = inject(ToastService);
}

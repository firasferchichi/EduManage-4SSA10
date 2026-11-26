import { ChangeDetectionStrategy, Component, HostListener, inject } from '@angular/core';
import { ConfirmService } from '../core/services/confirm.service';
import { IconComponent } from './icon.component';

@Component({
  selector: 'app-confirm-dialog',
  standalone: true,
  imports: [IconComponent],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    @if (confirm.state(); as s) {
      <div class="backdrop" (click)="confirm.close(false)">
        <div class="modal" role="alertdialog" aria-modal="true" (click)="$event.stopPropagation()">
          <div class="modal-header">
            <span class="modal-icon" [class.danger]="s.danger" [class.info]="!s.danger">
              <app-icon [name]="s.danger ? 'alert' : 'info'" [size]="20" />
            </span>
            <div>
              <h3>{{ s.title }}</h3>
              <p>{{ s.message }}</p>
            </div>
          </div>
          <div class="modal-body"></div>
          <div class="modal-footer">
            <button type="button" class="btn btn-secondary" (click)="confirm.close(false)">Annuler</button>
            <button type="button" class="btn" [class.btn-danger]="s.danger" [class.btn-primary]="!s.danger"
                    (click)="confirm.close(true)">{{ s.confirmLabel ?? 'Confirmer' }}</button>
          </div>
        </div>
      </div>
    }
  `,
})
export class ConfirmDialogComponent {
  confirm = inject(ConfirmService);

  @HostListener('document:keydown.escape')
  onEscape() {
    if (this.confirm.state()) this.confirm.close(false);
  }
}

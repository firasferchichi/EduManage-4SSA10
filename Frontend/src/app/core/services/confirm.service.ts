import { Injectable, signal } from '@angular/core';

export interface ConfirmOptions {
  title: string;
  message: string;
  confirmLabel?: string;
  danger?: boolean;
}

interface ConfirmState extends ConfirmOptions {
  resolve: (ok: boolean) => void;
}

/**
 * Boîte de confirmation : const ok = await confirm.ask({...});
 */
@Injectable({ providedIn: 'root' })
export class ConfirmService {
  readonly state = signal<ConfirmState | null>(null);

  ask(options: ConfirmOptions): Promise<boolean> {
    return new Promise<boolean>(resolve => this.state.set({ ...options, resolve }));
  }

  close(ok: boolean) {
    const s = this.state();
    this.state.set(null);
    s?.resolve(ok);
  }
}

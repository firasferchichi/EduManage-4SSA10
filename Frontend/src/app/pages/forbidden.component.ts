import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-forbidden',
  imports: [RouterLink],
  template: `
    <div class="card empty">
      <h2>Accès refusé</h2>
      <p>Votre rôle ne permet pas d'ouvrir cette page.</p>
      <a routerLink="/" class="btn">Retour au tableau de bord</a>
    </div>`,
})
export class ForbiddenComponent {}

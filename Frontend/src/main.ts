import { bootstrapApplication } from '@angular/platform-browser';
import { AppComponent } from './app/app.component';
import { appConfig } from './app/app.config';
import { initKeycloak } from './app/core/keycloak';

// 1. Connexion Keycloak (redirection vers la page de login si besoin)
// 2. Démarrage d'Angular une fois l'utilisateur authentifié
initKeycloak()
  .then(() => bootstrapApplication(AppComponent, appConfig))
  .catch((err) => {
    console.error(err);
    document.body.innerHTML =
      '<div class="boot error">Impossible de joindre Keycloak (http://localhost:8089).<br>' +
      'Vérifiez que la plateforme est démarrée : <code>docker compose up -d</code></div>';
  });

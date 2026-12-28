import Keycloak from 'keycloak-js';
import { environment } from '../../environments/environment';

/** Instance unique de Keycloak pour toute l'application. */
export const keycloak = new Keycloak({
  url: environment.keycloak.url,
  realm: environment.keycloak.realm,
  clientId: environment.keycloak.clientId,
});

export function initKeycloak(): Promise<boolean> {
  return keycloak.init({
    onLoad: 'login-required', // pas de session → page de login Keycloak
    pkceMethod: 'S256',       // flux Authorization Code + PKCE (client public)
    checkLoginIframe: false,
  });
}

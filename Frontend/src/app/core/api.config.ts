/**
 * Toutes les requêtes passent par l'API Gateway (port 8080).
 * En développement, proxy.conf.json redirige /api vers http://localhost:8080 :
 * aucun problème de CORS. Lancer avec : ng serve --proxy-config proxy.conf.json
 */
export const API_URL = '/api';

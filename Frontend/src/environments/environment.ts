/**
 * Le frontend ne connaît que deux adresses :
 *  - Keycloak, pour se connecter et obtenir le token JWT ;
 *  - l'API Gateway, point d'entrée unique vers tous les microservices.
 */
export const environment = {
  apiUrl: 'http://localhost:8888',
  keycloak: {
    url: 'http://localhost:8089',
    realm: 'EduManage',
    clientId: 'edumanage-frontend',
  },
};

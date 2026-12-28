# EduManage — Frontend Angular

Application Angular 19 (standalone) qui consomme **uniquement l'API Gateway** (`http://localhost:8888`).
L'authentification passe par **Keycloak** (`http://localhost:8089`, realm `EduManage`, client `edumanage-frontend`,
flux Authorization Code + PKCE).

## Fonctionnement
1. Au démarrage, `keycloak-js` redirige vers la page de login Keycloak.
2. Le token JWT obtenu contient les rôles (`realm_access.roles`).
3. `auth.interceptor.ts` ajoute `Authorization: Bearer <token>` à chaque appel vers la gateway.
4. La gateway valide le token puis route vers le microservice via Eureka (`lb://`).
5. Le menu et les routes sont filtrés selon le rôle (ADMIN, ENSEIGNANT, ETUDIANT, BIBLIOTHECAIRE) ;
   la vraie sécurité reste côté backend (`@PreAuthorize`).

## Lancer
- Avec Docker (recommandé) : depuis `Backend/`, `docker compose up -d` → http://localhost:4200
- En développement : `npm install` puis `npm start` → http://localhost:4200

## Compte initial
`admin` / `admin123` (ADMIN). Les autres comptes se créent dans **Utilisateurs**
(user-service les crée dans Keycloak et MySQL).

## Pages
| Page | Service | Rôles |
|---|---|---|
| Mes réclamations / Traitement | reclamation-service | ETUDIANT, ENSEIGNANT / ADMIN |
| Utilisateurs, Mon profil | user-service | ADMIN / tous |
| Cours, Séances, Salles | cours-service | tous (édition ADMIN, ENSEIGNANT) |
| Catalogue, Emprunts | bibliotheque | tous / ADMIN, BIBLIOTHECAIRE |
| Évaluations, Notes, Bulletins | evaluation-service | ADMIN, ENSEIGNANT, ETUDIANT |
| Frais & factures | frais-service | ADMIN, ETUDIANT |
| Notifications | notification-service | tous |

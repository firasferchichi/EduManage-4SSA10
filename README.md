# EduManage — Groupe UniCore (4SSA10)

Plateforme de gestion intégrée d'une école / université basée sur une architecture microservices.

## Membres
| Membre | Microservice |
|---|---|
| Firas Ferchichi | enseignant |
| Doua Jlassi | etudiant |
| Emna Mejri | cours |
| Wassim Becharguia | evaluation |
| Sahar Oueslati | bibliotheque |
| Mohamed Dhia Mouha | frais |
| Toute l'équipe | notification, api-gateway, eureka-server, frontend |

## Structure
- `Backend/` : microservices Spring Boot
- `Frontend/` : application Angular
- `Documentation/` : présentation, diagrammes, dossier technique

## Lancement
1. Bases de donnees : MySQL (services existants) et PostgreSQL (`frais-service`)
2. `eureka-server` (8761)
3. Les microservices
4. `api-gateway` (8080)
5. `Frontend` : `npm install` puis `npm start` → http://localhost:4200

Le backend actuel (Eureka, API Gateway et frais-service) est documenté dans [`Backend/README.md`](Backend/README.md).

## Branches
`main` ← `develop` ← `feature/<service>` (pull request obligatoire)

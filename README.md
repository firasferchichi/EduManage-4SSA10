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
1. MySQL
2. `eureka-server` (8761)
3. Les microservices
4. `api-gateway` (8888)
5. `Frontend` : `npm install` puis `npm start` → http://localhost:4200

## Branches
`main` ← `develop` ← `feature/<service>` (pull request obligatoire)

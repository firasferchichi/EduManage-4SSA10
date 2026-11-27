# enseignant — microservice EduManage

Référentiel des enseignants, départements, disponibilités et absences.
Responsable : Doua Jlassi · Port **8082** · Base **MySQL 8.4** (`enseignant_db`).

## Lancer en local

1. Démarrer MySQL (utilisateur `root` / mot de passe `root` par défaut, modifiable par variables `DB_USER`, `DB_PASSWORD`, `DB_HOST`).
   La base `enseignant_db` est créée automatiquement.
2. Démarrer `eureka-server` (port 8761).
3. Lancer `EnseignantApplication` depuis IntelliJ, ou : `mvn spring-boot:run`.
4. Swagger : http://localhost:8082/swagger-ui.html

Des données de démonstration (4 départements, 4 enseignants) sont insérées par `data.sql`.
Pour les désactiver : `spring.sql.init.mode=never`.

MySQL rapide avec Docker :

```bash
docker run -d --name mysql-enseignant -p 3306:3306 -e MYSQL_ROOT_PASSWORD=root mysql:8.4
```

## Contrat d'API

| Méthode | URI | Description | Codes |
|---|---|---|---|
| POST | /api/enseignants | Créer un enseignant | 201 400 404 409 |
| GET | /api/enseignants?departement=&actif=&q= | Lister / rechercher | 200 |
| GET | /api/enseignants/{id} | Consulter (appelé par cours, evaluation) | 200 404 |
| GET | /api/enseignants/keycloak/{keycloakId} | Enseignant lié à un compte Keycloak | 200 404 |
| PUT | /api/enseignants/{id} | Modifier | 200 400 404 409 |
| PATCH | /api/enseignants/{id}/statut | Activer / désactiver | 200 404 |
| DELETE | /api/enseignants/{id} | Supprimer | 204 404 |
| GET | /api/enseignants/{id}/disponibilites | Disponibilités (appelé par cours) | 200 404 |
| PUT | /api/enseignants/{id}/disponibilites | Remplacer les disponibilités | 200 400 404 |
| POST | /api/enseignants/{id}/absences | Déclarer une absence | 201 400 404 409 |
| GET | /api/enseignants/{id}/absences | Historique des absences | 200 404 |
| PATCH | /api/enseignants/{id}/absences/{absenceId}/justification?justifiee= | Justifier | 200 404 |
| DELETE | /api/enseignants/{id}/absences/{absenceId} | Supprimer une absence | 204 404 |
| POST / GET / PUT / DELETE | /api/departements[/{id}] | CRUD des départements | 201 200 204 404 409 |

## Exemple

```bash
curl -X POST http://localhost:8082/api/enseignants \
  -H "Content-Type: application/json" \
  -d '{"matricule":"ENS-010","nom":"Jlassi","prenom":"Doua","email":"doua.jlassi@edumanage.tn",
       "grade":"MAITRE_ASSISTANT","specialite":"Microservices","departementId":1}'
```

Erreur type (409) :

```json
{ "timestamp": "2026-11-25T20:10:00", "status": 409, "error": "Conflict",
  "message": "Le matricule 'ENS-010' est déjà utilisé", "path": "/api/enseignants" }
```

## Prochaines étapes (planning)

- Publier l'événement RabbitMQ `enseignant.absent` dans `AbsenceServiceImpl.declarer` (Spring AMQP).
- Sécurité Keycloak : `spring-boot-starter-oauth2-resource-server` + `@PreAuthorize`.

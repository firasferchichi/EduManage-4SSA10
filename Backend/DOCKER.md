# Lancer toute la plateforme EduManage avec Docker

Depuis le dossier `Backend`, deux modes :

```powershell
# Mode léger (PC 8 Go) : infrastructure + Eureka + Gateway + user + reclamation + frontend
docker compose up -d --build

# Plateforme complète (16 Go conseillés) : ajoute cours, bibliothèque, évaluation, frais, notification
docker compose --profile full up -d --build

docker compose ps
```

Les services démarrent par vagues (healthchecks) : bases de données et Keycloak, puis Eureka,
puis user-service, puis les autres microservices, puis la gateway, puis le frontend.
Compter quelques minutes au premier démarrage.

Les `.jar` et le frontend sont construits dans Docker (Dockerfiles multi-stage) : ni Maven ni Node
ne sont nécessaires sur le PC. Arrêter d'abord les services lancés depuis IntelliJ, qui utilisent les mêmes ports.

| Composant | URL |
|---|---|
| **Frontend Angular** (admin / admin123) | http://localhost:4200 |
| API Gateway (point d'entrée unique) | http://localhost:8888 |
| Swagger (via la gateway) | http://localhost:8888/swagger-ui.html |
| Eureka | http://localhost:8761 |
| Keycloak (admin / admin) | http://localhost:8089 |
| RabbitMQ (guest / guest) | http://localhost:15672 |
| PostgreSQL (postgres / postgres) | localhost:5433 |
| MySQL (edu / edu123) | localhost:3307 |
| MongoDB | mongodb://localhost:27018 |

Les conteneurs se trouvent entre eux par leur nom (`eureka-server`, `keycloak`,
`postgres`, `mysql`, `mongodb`, `rabbitmq`) via les variables d'environnement du
`docker-compose.yml` ; le code et les `application.properties` ne changent pas.

Le realm Keycloak `EduManage` est importé au premier démarrage depuis
`docker/keycloak/`. Les données sont gardées dans les volumes
`postgres_data`, `mysql_data` et `mongo_data`.

```powershell
docker compose logs -f <service>   # logs d'un service
docker compose down                # tout arrêter (données conservées)
docker compose down -v             # tout arrêter et effacer les données
```

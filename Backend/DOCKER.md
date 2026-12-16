# Running the backend with Docker Compose

From the `Backend` directory, build and start the services and their dependencies:

```powershell
docker compose up --build
```

The `.jar` files are built inside Docker (multi-stage Dockerfiles), so Maven is
not needed on the host. Stop the services started from IntelliJ first, since
they use the same ports. MongoDB data is kept in the `mongo_data` volume.

| Component | Local URL |
|---|---|
| API gateway | http://localhost:8888 |
| Swagger (via gateway) | http://localhost:8888/swagger-ui.html |
| Eureka dashboard | http://localhost:8761 |
| Reclamation service | http://localhost:8087 |
| MongoDB (container) | mongodb://localhost:27018 |

Services use Compose DNS names for internal dependencies (`eureka-server`,
`mongodb`). Port 27018 is used on the host so the container does not conflict
with a MongoDB installed locally on 27017.

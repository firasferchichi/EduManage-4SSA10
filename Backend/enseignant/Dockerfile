# Build : mvn clean package -DskipTests   puis   docker build -t edumanage/enseignant .
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY target/enseignant-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]

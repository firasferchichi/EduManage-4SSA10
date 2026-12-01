package tn.unicore.edumanage.frais;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.servers.Server;

@OpenAPIDefinition(
        servers = {
                @Server(
                        url = "http://localhost:8888",
                        description = "API Gateway"
                )
        }
)
@SpringBootApplication
public class FraisServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(FraisServiceApplication.class, args);
    }
}

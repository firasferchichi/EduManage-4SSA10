package com.awd.enseignant;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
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
@EnableDiscoveryClient
public class EnseignantApplication {

    public static void main(String[] args) {
        SpringApplication.run(EnseignantApplication.class, args);
    }
}

package tn.unicore.edumanage.frais;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class FraisServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(FraisServiceApplication.class, args);
    }
}

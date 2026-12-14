package dev.joaoleal.folha;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class Folha {
    public static void main(String[] args) {
        SpringApplication.run(Folha.class, args);
    }
}

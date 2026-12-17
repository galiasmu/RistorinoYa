package ar.edu.ubp.das.ristorino;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

// Clase principal del portal: arranca Spring Boot y prende las tareas programadas (@EnableScheduling)
@SpringBootApplication
@EnableScheduling
public class RistorinoApplication {

    public static void main(String[] args) {
        SpringApplication.run(RistorinoApplication.class, args);
    }

}

package cl.duoc.msevaluaciones;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Punto de entrada del microservicio de evaluaciones (puerto 8082). */
@SpringBootApplication
public class MsEvaluacionesApplication {

    public static void main(String[] args) {
        SpringApplication.run(MsEvaluacionesApplication.class, args);
    }
}

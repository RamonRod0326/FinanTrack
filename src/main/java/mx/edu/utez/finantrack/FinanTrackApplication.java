package mx.edu.utez.finantrack;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Aquí empieza todo. Al darle Run, Spring Boot:
//  1. busca todas las clases con @Controller, @Service, @Repository, etc.
//  2. se conecta a MySQL con lo que dice application.properties
//  3. prende su propio Tomcat en el puerto 8080
// Después ya puedes abrir http://localhost:8080 en el navegador.
@SpringBootApplication
public class FinanTrackApplication {
    public static void main(String[] args) {
        SpringApplication.run(FinanTrackApplication.class, args);
    }
}

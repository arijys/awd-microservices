package com.awd.candidat.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    /*
     * Pas de "servers" fixe : springdoc calcule l'URL du serveur a partir de la requete recue.
     *  - appel direct            -> http://localhost:8081
     *  - appel via l'API Gateway -> http://localhost:8085/candidat
     * (la Gateway envoie les en-tetes X-Forwarded-*, pris en compte grace a
     *  server.forward-headers-strategy=framework). Ainsi "Try it out" fonctionne aussi
     *  depuis le portail Swagger unifie de la Gateway (Atelier 6, Partie 4).
     */
    @Bean
    public OpenAPI candidatOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Candidat Microservice API")
                        .version("1.0.0")
                        .description("REST API to manage candidates and their addresses " +
                                "(one-to-one relationship: each candidate has at most one address).")
                        .contact(new Contact().name("Badia Abouhdid")));
    }
}

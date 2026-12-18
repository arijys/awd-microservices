package com.awd.candidat.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    /*
     * Atelier Keycloak : schema "bearerAuth" -> bouton "Authorize" dans Swagger UI.
     * Coller l'access token Keycloak (sans le mot "Bearer") pour utiliser "Try it out".
     */
    private static final String BEARER = "bearerAuth";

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
                                "(one-to-one relationship: each candidate has at most one address). " +
                                "Secured by Keycloak: any valid token can read, the 'admin' role is required to write.")
                        .contact(new Contact().name("Badia Abouhdid")))
                .components(new Components().addSecuritySchemes(BEARER, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER));
    }
}

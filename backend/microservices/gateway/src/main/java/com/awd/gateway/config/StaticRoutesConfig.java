package com.awd.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Partie 2 - Methode 1 : routes STATIQUES declarees par une classe de configuration.
 *
 * <p>La Gateway pointe directement sur l'adresse du microservice, sans passer par Eureka.
 * Active uniquement avec le profil {@code static-java} :
 * {@code mvn spring-boot:run "-Dspring-boot.run.profiles=static-java"}</p>
 *
 * <p>Route = Predicate (path) + Filter (stripPrefix) + URI :</p>
 * <ul>
 *   <li>id : "Candidat" / "Job"</li>
 *   <li>path : chemin a utiliser pour atteindre le microservice a travers la Gateway</li>
 *   <li>uri : emplacement reel du microservice. Ports de CE projet : Candidat 8081, Job 8082
 *       (l'enonce utilise l'inverse, il demande d'adapter au port reel).</li>
 *   <li>stripPrefix(1) : retire le 1er segment ("/candidat") avant de transmettre, car le
 *       microservice expose /api/candidates, /v3/api-docs... et pas /candidat/...</li>
 * </ul>
 * Exemple : GET http://localhost:8085/candidat/api/candidates/1 -> GET http://localhost:8081/api/candidates/1
 */
@Configuration
@Profile("static-java")
public class StaticRoutesConfig {

    @Bean
    public RouteLocator gatewayRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("Candidat", r -> r.path("/candidat/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("http://localhost:8081"))
                .route("Job", r -> r.path("/jobs/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("http://localhost:8082"))
                .build();
    }
}

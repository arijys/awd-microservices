package com.awd.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Partie 3 - Methode 1 : routes DYNAMIQUES (Eureka) declarees par une classe de configuration.
 *
 * <p>{@code lb://candidat} : "lb" = load balancer. La Gateway demande a Eureka la liste des
 * instances du service "candidat", puis Spring Cloud LoadBalancer en choisit une.
 * Active uniquement avec le profil {@code dynamic-java} :
 * {@code mvn spring-boot:run "-Dspring-boot.run.profiles=dynamic-java"}</p>
 *
 * <p>Equivalent Java de {@code application-dynamic-props.properties}.</p>
 */
@Configuration
@Profile("dynamic-java")
public class DynamicRoutesConfig {

    @Bean
    public RouteLocator gatewayRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("Candidat", r -> r.path("/candidat/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://candidat"))
                .route("Job", r -> r.path("/jobs/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://job"))
                .route("Meeting", r -> r.path("/meeting/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://meeting"))
                .route("Notification", r -> r.path("/notification/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://notification"))
                .route("Candidature", r -> r.path("/candidature/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://candidature"))
                .build();
    }
}

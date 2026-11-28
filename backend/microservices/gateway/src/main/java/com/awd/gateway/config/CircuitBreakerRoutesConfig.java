package com.awd.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * BONUS (non note) : Circuit Breaker sur la route Candidat.
 *
 * <p>Equivalent Java de la route CANDIDAT-CB de l'enonce. Elle a un ordre de -1 : elle passe donc
 * devant la route CANDIDAT (ordre 0) pour le meme path {@code /candidat/**}.
 * A lancer avec un profil de routes dynamiques :
 * {@code mvn spring-boot:run "-Dspring-boot.run.profiles=dynamic-props,circuit-breaker"}</p>
 *
 * <p>Test : arreter Candidat, renvoyer plusieurs requetes, observer la reponse de repli
 * ({@code /fallback/candidat}) puis le passage du circuit a l'etat OPEN
 * (champ {@code cause = CallNotPermittedException} dans la reponse).</p>
 */
@Configuration
@Profile("circuit-breaker")
public class CircuitBreakerRoutesConfig {

    @Bean
    public RouteLocator circuitBreakerRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("CANDIDAT-CB", r -> r.order(-1)
                        .path("/candidat/**")
                        .filters(f -> f.stripPrefix(1)
                                .circuitBreaker(c -> c.setName("candidatCB")
                                        .setFallbackUri("forward:/fallback/candidat")))
                        .uri("lb://candidat"))
                .build();
    }
}

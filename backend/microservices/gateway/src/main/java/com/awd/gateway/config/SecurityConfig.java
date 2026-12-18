package com.awd.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

/**
 * Atelier Keycloak (partie 2) : securite de l'API Gateway.
 *
 * <p>La Gateway est en WebFlux (reactive) : on utilise {@code @EnableWebFluxSecurity},
 * {@link ServerHttpSecurity} et {@link SecurityWebFilterChain} (et non HttpSecurity /
 * SecurityFilterChain comme dans Candidat, qui est en Spring MVC).</p>
 *
 * <p>Toute requete vers un microservice ({@code /candidat/**}, {@code /jobs/**}, {@code /meeting/**}...)
 * doit porter un token Keycloak valide, sinon 401. La Gateway transmet ensuite l'en-tete
 * {@code Authorization} tel quel : Candidat revalide le token et applique ses propres roles.</p>
 */
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity serverHttpSecurity) {
        return serverHttpSecurity.csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchange -> exchange
                        // Code de l'enonce
                        .pathMatchers("/eureka/**").permitAll()
                        // Ajouts pour ce projet : supervision (health, info, gateway/routes) ...
                        .pathMatchers("/actuator/**").permitAll()
                        // ... et portail Swagger unifie (Atelier 6, Partie 4) : page, ressources et
                        // documentation de chaque microservice (/candidat/v3/api-docs, /jobs/v3/api-docs...).
                        // Chemin exact (sans /**) : seule la doc est publique, pas le reste du microservice.
                        .pathMatchers("/swagger-ui.html", "/swagger-ui/**", "/webjars/**", "/v3/api-docs/**").permitAll()
                        .pathMatchers("/*/v3/api-docs").permitAll()
                        // Tout le reste (routes vers les microservices) : token obligatoire
                        .anyExchange().authenticated()
                ).oauth2ResourceServer((oauth) -> oauth
                        .jwt(Customizer.withDefaults()))
                .build();
    }
}

package com.awd.candidat.config;

import com.awd.candidat.security.KeycloakRoleConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.ArrayList;
import java.util.List;

/**
 * Atelier Keycloak (partie 1) : Candidat devient un OAuth2 Resource Server.
 *
 * <p>Chaque requete doit porter un en-tete {@code Authorization: Bearer <token>} ; le token JWT est
 * emis par Keycloak (realm {@code Job_Board_Realm}) et Spring Security verifie sa signature, son
 * emetteur ({@code issuer-uri}) et sa date d'expiration. Sans token valide : 401 Unauthorized.</p>
 *
 * <p>{@code @EnableMethodSecurity} active {@code @PreAuthorize} dans les controleurs : c'est la que
 * l'on autorise chaque methode selon les roles du client Keycloak {@code candidat-service}
 * (lecture : tout utilisateur authentifie, ecriture : role {@code admin}). Role manquant : 403.</p>
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    /** Client Keycloak dont on lit les roles dans le token (resource_access.candidat-service.roles). */
    @Value("${atelier.keycloak.client-id:candidat-service}")
    private String keycloakClientId;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // API REST sans session ni formulaire : le token remplace le cookie, CSRF inutile
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // Autoriser Actuator (health, info) : Eureka et la supervision y accedent sans token
                        .requestMatchers("/actuator/**").permitAll()
                        // Autoriser Swagger : la doc reste lisible (aussi depuis le portail de la Gateway).
                        // Pour "Try it out", cliquer sur "Authorize" et coller un token.
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        // Console H2 de developpement (spring.h2.console.path=/h2), comme avant l'atelier
                        .requestMatchers("/h2/**").permitAll()
                        // Page d'erreur Spring Boot : garde le vrai code (404...) au lieu d'un 401
                        .requestMatchers("/error").permitAll()
                        // Toutes les autres requetes necessitent un token
                        .anyRequest().authenticated()
                )
                // La console H2 s'affiche dans des frames (meme origine)
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                // Validation des tokens JWT de Keycloak + lecture des roles Keycloak
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())));
        return http.build();
    }

    /**
     * Par defaut, Spring Security ne lit que le claim "scope" (autorites SCOPE_xxx).
     * Keycloak range les roles ailleurs dans le token : on ajoute donc les roles Keycloak
     * sous forme ROLE_xxx, ce qui permet d'ecrire {@code @PreAuthorize("hasRole('admin')")}.
     */
    private JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter scopes = new JwtGrantedAuthoritiesConverter();
        KeycloakRoleConverter keycloakRoles = new KeycloakRoleConverter(keycloakClientId);

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            List<GrantedAuthority> authorities = new ArrayList<>(scopes.convert(jwt));
            authorities.addAll(keycloakRoles.convert(jwt));
            return authorities;
        });
        return converter;
    }
}

package com.awd.candidat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.startsWith;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Atelier Keycloak : Candidat securise par des tokens JWT.
 *
 * <p>Keycloak n'a pas besoin de tourner : le {@link JwtDecoder} est remplace par un mock qui
 * renvoie des tokens ayant la meme forme que ceux de Keycloak (resource_access.candidat-service.roles).
 * Tout le reste est reel : filtre Bearer, SecurityConfig, KeycloakRoleConverter, @PreAuthorize.</p>
 *
 * <ul>
 *   <li>ahmed : role admin (comme dans l'atelier)</li>
 *   <li>amine : role user</li>
 *   <li>gateway : token "client credentials" du client gateway, sans role sur candidat-service</li>
 * </ul>
 */
@SpringBootTest
@AutoConfigureMockMvc
class CandidatSecurityIntegrationTest {

    private static final String AHMED = "token-ahmed";
    private static final String AMINE = "token-amine";
    private static final String GATEWAY = "token-gateway";

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @BeforeEach
    void keycloakTokens() {
        when(jwtDecoder.decode(AHMED)).thenReturn(keycloakToken(AHMED, "ahmed", "admin"));
        when(jwtDecoder.decode(AMINE)).thenReturn(keycloakToken(AMINE, "amine", "user"));
        when(jwtDecoder.decode(GATEWAY)).thenReturn(keycloakToken(GATEWAY, "service-account-gateway"));
    }

    /** Access token au format Keycloak, avec les roles du client candidat-service. */
    private static Jwt keycloakToken(String value, String username, String... candidatRoles) {
        return Jwt.withTokenValue(value)
                .header("alg", "RS256")
                .issuer("http://localhost:8080/realms/Job_Board_Realm")
                .subject(username)
                .claim("preferred_username", username)
                .claim("realm_access", Map.of("roles", List.of("offline_access", "uma_authorization")))
                .claim("resource_access", Map.of(
                        "candidat-service", Map.of("roles", List.of(candidatRoles)),
                        "account", Map.of("roles", List.of("manage-account", "view-profile"))))
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(300))
                .build();
    }

    private static String newCandidate(String email) {
        return "{\"firstname\":\"Keycloak\",\"lastname\":\"Test\",\"email\":\"" + email + "\"}";
    }

    @Test
    void withoutTokenReturns401() throws Exception {
        mvc.perform(get("/api/candidates"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, startsWith("Bearer")));
        mvc.perform(post("/api/candidates").contentType(MediaType.APPLICATION_JSON)
                        .content(newCandidate("anonymous@example.com")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unknownTokenReturns401() throws Exception {
        when(jwtDecoder.decode("forged-token"))
                .thenThrow(new BadJwtException("Invalid signature"));

        mvc.perform(get("/api/candidates").header(HttpHeaders.AUTHORIZATION, "Bearer forged-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void actuatorAndSwaggerArePublic() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"));
        mvc.perform(get("/actuator/health"))
                .andExpect(result -> assertThat(result.getResponse().getStatus()).isNotEqualTo(401));
    }

    @Test
    void userCanReadButCannotWrite() throws Exception {
        mvc.perform(get("/api/candidates").header(HttpHeaders.AUTHORIZATION, "Bearer " + AMINE))
                .andExpect(status().isOk());
        mvc.perform(post("/api/candidates").header(HttpHeaders.AUTHORIZATION, "Bearer " + AMINE)
                        .contentType(MediaType.APPLICATION_JSON).content(newCandidate("amine@example.com")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanWrite() throws Exception {
        mvc.perform(post("/api/candidates").header(HttpHeaders.AUTHORIZATION, "Bearer " + AHMED)
                        .contentType(MediaType.APPLICATION_JSON).content(newCandidate("ahmed@example.com")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("ahmed@example.com"));
    }

    @Test
    void clientCredentialsTokenOfTheGatewayCanReadOnly() throws Exception {
        // Atelier 2 : token "client credentials" du client gateway, sans role sur candidat-service
        mvc.perform(get("/api/candidates").header(HttpHeaders.AUTHORIZATION, "Bearer " + GATEWAY))
                .andExpect(status().isOk());
        mvc.perform(post("/api/candidates").header(HttpHeaders.AUTHORIZATION, "Bearer " + GATEWAY)
                        .contentType(MediaType.APPLICATION_JSON).content(newCandidate("gateway@example.com")))
                .andExpect(status().isForbidden());
    }
}

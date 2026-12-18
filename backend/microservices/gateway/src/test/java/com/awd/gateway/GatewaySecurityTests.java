package com.awd.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Atelier Keycloak (partie 2) : la Gateway refuse les requetes sans token.
 * Keycloak n'a pas besoin de tourner : le decodeur de tokens est remplace par un mock.
 */
@SpringBootTest(properties = "eureka.client.enabled=false")
@AutoConfigureWebTestClient
class GatewaySecurityTests {

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private ReactiveJwtDecoder jwtDecoder;

    @Test
    void routeWithoutTokenReturns401() {
        webTestClient.get().uri("/candidat/api/candidates")
                .exchange()
                .expectStatus().isUnauthorized()
                .expectHeader().valueMatches(HttpHeaders.WWW_AUTHENTICATE, "Bearer.*");

        webTestClient.get().uri("/jobs/api/jobs")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void actuatorAndSwaggerDocsArePublic() {
        webTestClient.get().uri("/actuator/info").exchange().expectStatus().isOk();
        webTestClient.get().uri("/actuator/gateway/routes").exchange().expectStatus().isOk();

        // Doc d'un microservice pour le portail Swagger : pas de token demande
        // (503 ici car Eureka est coupe : aucune instance de Candidat a appeler)
        webTestClient.get().uri("/candidat/v3/api-docs")
                .exchange()
                .expectStatus().value(status -> assertThat(status).isNotEqualTo(401));
    }

    @Test
    void validTokenGoesThroughTheGateway() {
        Jwt jwt = Jwt.withTokenValue("token-gateway")
                .header("alg", "RS256")
                .issuer("http://localhost:8080/realms/Job_Board_Realm")
                .subject("service-account-gateway")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(300))
                .build();
        when(jwtDecoder.decode("token-gateway")).thenReturn(Mono.just(jwt));

        // Le token est accepte. Eureka etant coupe dans ce test, aucune instance de Candidat
        // n'est trouvee (503) : l'important est que la securite ne bloque plus (ni 401 ni 403).
        webTestClient.get().uri("/candidat/api/candidates")
                .headers(headers -> headers.setBearerAuth("token-gateway"))
                .exchange()
                .expectStatus().value(status -> assertThat(status).isNotIn(401, 403));
    }
}

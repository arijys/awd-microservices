package com.awd.candidat.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** Atelier Keycloak : lecture des roles Keycloak dans le token (sans Spring). */
class KeycloakRoleConverterTest {

    private final KeycloakRoleConverter converter = new KeycloakRoleConverter("candidat-service");

    private static Jwt.Builder token() {
        return Jwt.withTokenValue("token").header("alg", "RS256").subject("ahmed");
    }

    private List<String> authorities(Jwt jwt) {
        return converter.convert(jwt).stream().map(GrantedAuthority::getAuthority).toList();
    }

    @Test
    void clientRolesOfCandidatServiceBecomeSpringRoles() {
        Jwt jwt = token()
                .claim("resource_access", Map.of(
                        "candidat-service", Map.of("roles", List.of("admin", "user")),
                        "account", Map.of("roles", List.of("manage-account"))))
                .build();

        assertThat(authorities(jwt)).containsExactly("ROLE_admin", "ROLE_user");
    }

    @Test
    void realmRolesAreAlsoRead() {
        Jwt jwt = token()
                .claim("realm_access", Map.of("roles", List.of("user")))
                .build();

        assertThat(authorities(jwt)).containsExactly("ROLE_user");
    }

    @Test
    void tokenWithoutRolesGivesNoAuthority() {
        // ex. token client credentials du client gateway : aucun role sur candidat-service
        Jwt jwt = token()
                .claim("resource_access", Map.of("account", Map.of("roles", List.of("view-profile"))))
                .build();

        assertThat(authorities(jwt)).isEmpty();
    }
}

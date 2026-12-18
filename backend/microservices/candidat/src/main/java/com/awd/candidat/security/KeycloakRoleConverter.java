package com.awd.candidat.security;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Atelier Keycloak : transforme les roles Keycloak du token en autorites Spring Security.
 *
 * <p>Extrait d'un access token Keycloak pour ahmed :</p>
 * <pre>
 * "realm_access":    { "roles": ["default-roles-job_board_realm", "offline_access", ...] },
 * "resource_access": { "candidat-service": { "roles": ["admin"] }, "account": { ... } }
 * </pre>
 *
 * <p>Les roles du client {@code candidat-service} (crees dans l'atelier : user et admin) et les
 * roles du realm deviennent {@code ROLE_admin}, {@code ROLE_user}... Les roles des autres clients
 * (account...) sont ignores.</p>
 */
public class KeycloakRoleConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    private final String clientId;

    public KeycloakRoleConverter(String clientId) {
        this.clientId = clientId;
    }

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        Set<String> roles = new LinkedHashSet<>();

        // Roles du realm : "realm_access": { "roles": [...] }
        roles.addAll(rolesOf(jwt.getClaimAsMap("realm_access")));

        // Roles du client : "resource_access": { "candidat-service": { "roles": [...] } }
        Map<String, Object> resourceAccess = jwt.getClaimAsMap("resource_access");
        if (resourceAccess != null && resourceAccess.get(clientId) instanceof Map<?, ?> clientAccess) {
            roles.addAll(rolesOf(clientAccess));
        }

        List<GrantedAuthority> authorities = new ArrayList<>();
        for (String role : roles) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + role));
        }
        return authorities;
    }

    private static List<String> rolesOf(Map<?, ?> access) {
        if (access == null || !(access.get("roles") instanceof Collection<?> roles)) {
            return List.of();
        }
        List<String> names = new ArrayList<>();
        for (Object role : roles) {
            names.add(String.valueOf(role));
        }
        return names;
    }
}

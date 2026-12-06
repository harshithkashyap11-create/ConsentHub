package com.consenthub.security;

import java.util.Collection;
import java.util.Map;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;

public final class IdentityResolver {
    private IdentityResolver() {}

    public static boolean hasRole(Jwt token, String role) {
        Object realm = token.getClaims().get("realm_access");
        return realm instanceof Map<?, ?> claims && claims.get("roles") instanceof Collection<?> roles && roles.contains(role);
    }

    public static String human(Jwt token, String role) {
        if (!hasRole(token, role) || !"consenthub-web".equals(token.getClaimAsString("azp")) || token.getSubject() == null)
            throw new AccessDeniedException("Role required");
        return token.getSubject();
    }

    public static String service(Jwt token, String role) {
        String client = token.getClaimAsString("azp");
        if (client == null || "consenthub-web".equals(client) || !hasRole(token, role))
            throw new AccessDeniedException("Application identity required");
        return client;
    }
}

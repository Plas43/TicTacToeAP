package com.ttt.di.security.jwt;

import io.jsonwebtoken.Claims;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Component
public class JwtUtil {

    private static final String CLAIM_ROLE = "role";
    private static final String ROLE_PREFIX = "ROLE_";

    /**
     * Создаёт JwtAuthentication по утверждениям токена.
     * UUID берётся из subject, роль — из claim "role".
     */
    public JwtAuthentication createAuthentication(Claims claims) {
        UUID userId = UUID.fromString(claims.getSubject());
        String role = claims.get(CLAIM_ROLE, String.class);

        Collection<? extends GrantedAuthority> authorities =
                (role == null || role.isBlank())
                        ? List.of()
                        : List.of(new SimpleGrantedAuthority(ROLE_PREFIX + role));

        return new JwtAuthentication(userId, authorities, true);
    }
}
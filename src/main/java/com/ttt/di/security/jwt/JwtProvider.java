package com.ttt.di.security.jwt;

import com.ttt.domain.model.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Component
public class JwtProvider {

    private static final String CLAIM_ROLE = "role";
    private static final String CLAIM_TYPE = "type";
    private static final String TYPE_ACCESS = "access";
    private static final String TYPE_REFRESH = "refresh";
    private static final String CLAIM_ROLES = "roles";

    private final SecretKey secretKey;
    private final long accessExpiration;
    private final long refreshExpiration;

    public JwtProvider(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-expiration}") long accessExpiration,
            @Value("${jwt.refresh-expiration}") long refreshExpiration) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessExpiration = accessExpiration;
        this.refreshExpiration = refreshExpiration;
    }

    public String generateAccessToken(UUID userId, Set<Role> roles) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + accessExpiration);

        List<String> roleNames = roles.stream()
                                      .map(Role::name)          // если enum; для сущности — Role::getName
                                      .sorted()                 // детерминированный порядок (полезно для кэша/подписи)
                                      .toList();

        return Jwts.builder()
                   .subject(userId.toString())
                   .claim(CLAIM_ROLES, roleNames)   // CLAIM_ROLES = "roles"
                   .claim(CLAIM_TYPE, TYPE_ACCESS)
                   .issuedAt(now)
                   .expiration(expiry)
                   .signWith(secretKey)
                   .compact();
    }

    /**
     * Генерация refreshToken для пользователя.
     * В утверждениях: только UUID (subject).
     */
    public String generateRefreshToken(UUID userId) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + refreshExpiration);

        return Jwts.builder()
                .subject(userId.toString())
                .claim(CLAIM_TYPE, TYPE_REFRESH)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(secretKey)
                .compact();
    }

    /**
     * Валидация accessToken: подпись, срок действия и тип токена.
     */
    public boolean validateAccessToken(String token) {
        return validate(token, TYPE_ACCESS);
    }

    /**
     * Валидация refreshToken: подпись, срок действия и тип токена.
     */
    public boolean validateRefreshToken(String token) {
        return validate(token, TYPE_REFRESH);
    }

    private boolean validate(String token, String expectedType) {
        try {
            Claims claims = getClaims(token);
            String type = claims.get(CLAIM_TYPE, String.class);
            return expectedType.equals(type);
        } catch (JwtException | IllegalArgumentException e) {
            // просрочен, неверная подпись, битый формат и т.п.
            return false;
        }
    }

    /**
     * Получение утверждений (claims) из токена.
     * Бросает JwtException, если токен невалиден/просрочен.
     */
    public Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // ---- Удобные геттеры поверх claims ----

    public UUID getUserId(String token) {
        return UUID.fromString(getClaims(token).getSubject());
    }

    public String getRole(String token) {
        return getClaims(token).get(CLAIM_ROLE, String.class);
    }
}
package com.ttt.di.security;

import com.ttt.di.security.jwt.JwtAuthentication;
import com.ttt.di.security.jwt.JwtProvider;
import com.ttt.di.security.jwt.JwtUtil;
import com.ttt.domain.service.impl.AuthService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.GenericFilterBean;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Component
public class AuthFilter extends GenericFilterBean {

    private final AuthService authService;
    private final JwtProvider jwtProvider;
    private final JwtUtil jwtUtil;

    public AuthFilter(AuthService authService, JwtProvider jwtProvider, JwtUtil jwtUtil) {
        this.authService = authService;
        this.jwtProvider = jwtProvider;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // 1. Публичные эндпоинты — пропускаем без токена
        String uri = httpRequest.getRequestURI();
        if (uri.equals("/auth/sign-up")
                || uri.equals("/auth/sign-in")
                || uri.equals("/auth/refresh-access")
                || uri.equals("/")
                || uri.equals("/index.html")
                || uri.equals("/js/auth.js")
                || uri.equals("/js/game.js")
                || uri.equals("/css/gothic.css")
                || uri.equals("/game.html")) {
            chain.doFilter(request, response);
            return;
        }

        // 2. Достаём токен из заголовка Authorization: "Bearer {accessToken}"
        String authHeader = httpRequest.getHeader(HttpHeaders.AUTHORIZATION);
        String token = null;
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
        }

        if (token == null || token.isBlank()) {
            httpResponse.setHeader("WWW-Authenticate", "Bearer realm=\"api\"");
            httpResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        // 3. Расшифровываем токен через JwtProvider
        try {
            jwtProvider.validateAccessToken(token);

            // 4. Получаем утверждения
            Claims claims = jwtProvider.getClaims(token);

            // 5. Создаём JwtAuthentication через JwtUtil
            JwtAuthentication authentication = jwtUtil.createAuthentication(claims);

            // 6. Кладём в SecurityContext
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // при необходимости — прокинуть данные дальше
            httpRequest.setAttribute("userId", authentication.getUserId());

        } catch (JwtException | IllegalArgumentException e) {
            SecurityContextHolder.clearContext();
            httpResponse.setHeader("WWW-Authenticate", "Bearer realm=\"api\", error=\"invalid_token\"");
            httpResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        chain.doFilter(request, response);
    }
}
package com.ttt.domain.service.impl;

import com.ttt.datasource.model.MyUser;
import com.ttt.di.security.jwt.JwtAuthentication;
import com.ttt.di.security.jwt.JwtProvider;
import com.ttt.di.security.jwt.JwtRequest;
import com.ttt.di.security.jwt.JwtResponse;
import com.ttt.domain.model.Role;
import com.ttt.domain.service.UserService;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class AuthService {

    private static final String BEARER = "Bearer";

    private final UserService userService;
    private final JwtProvider jwtProvider;

    public AuthService(UserService userService, JwtProvider jwtProvider) {
        this.userService = userService;
        this.jwtProvider = jwtProvider;
    }

    /**
     * Авторизация по логину/паролю из JwtRequest. Возвращает пару токенов.
     * Бросает IllegalArgumentException при невалидных данных — контроллер/advice мапят в 401.
     */
    public JwtResponse authorize(JwtRequest request) {
        if (request == null
                || request.getLogin() == null || request.getLogin().isBlank()
                || request.getPassword() == null) {
            throw new IllegalArgumentException("Не указаны логин или пароль");
        }

        MyUser myUser = userService.getUserByLogin(request.getLogin())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Пользователь не найден: " + request.getLogin()));

        if (!myUser.getPassword().equals(request.getPassword())) {
            throw new IllegalArgumentException("Неверный логин или пароль");
        }

        return buildJwtResponse(myUser);
    }

    /**
     * Обновление accessToken по refreshToken.
     */
    public JwtResponse refreshAccessToken(String refreshToken) {
        if (!jwtProvider.validateRefreshToken(refreshToken)) {
            throw new IllegalArgumentException("Недействительный refresh-токен");
        }

        UUID userId = jwtProvider.getUserId(refreshToken);
        MyUser myUser = userService.getUserByUuid(userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Пользователь не найден: " + userId));

        return buildJwtResponse(myUser);        // todo ap 5/10 should return simpleUser?
    }

    /**
     * Обновление refreshToken по refreshToken (ротация).
     */
    public JwtResponse refreshRefreshToken(String refreshToken) {
        return refreshAccessToken(refreshToken);
    }

    /**
     * Восстанавливает JwtAuthentication из accessToken и кладёт в SecurityContext.
     */
    public JwtAuthentication getJwtAuthentication(String accessToken) {
        if (!jwtProvider.validateAccessToken(accessToken)) {
            return null;
        }

        UUID userId = jwtProvider.getUserId(accessToken);
        String role = jwtProvider.getRole(accessToken);

        List<GrantedAuthority> authorities = role == null
                ? List.of()
                : List.of(new SimpleGrantedAuthority(role));

        JwtAuthentication authentication = new JwtAuthentication(userId, authorities, true);
        SecurityContextHolder.getContext().setAuthentication(authentication);
        return authentication;
    }

    // ---- helpers ----

    private JwtResponse buildJwtResponse(MyUser myUser) {
        UUID userId = myUser.getUUID();
        Set<Role> roles = myUser.getRoles();   // было: String role = myUser.getRoles() — тип не совпадал

        String accessToken = jwtProvider.generateAccessToken(userId, roles);
        String refreshToken = jwtProvider.generateRefreshToken(userId);     // todo ap 6/10 make sure is supposed to happen each time

        return new JwtResponse(BEARER, accessToken, refreshToken);
    }
}
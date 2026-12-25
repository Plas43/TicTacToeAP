package com.ttt.web.controller.impl;


import com.ttt.datasource.model.MyUser;
import com.ttt.di.security.jwt.*;
import com.ttt.domain.model.Role;
import com.ttt.domain.service.UserService;
import com.ttt.domain.service.impl.AuthService;
import com.ttt.web.model.FrontUser;
import com.ttt.web.model.SignUpRequest;
import com.ttt.web.model.UserInfoResponse;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;
    private final AuthService authService;

    private JwtProvider jwtProvider;
    private JwtUtil jwtUtil;

    public AuthController(UserService userService, AuthService authService, JwtProvider jwtProvider, JwtUtil jwtUtil) {
        this.userService = userService;
        this.authService = authService;
        this.jwtProvider = jwtProvider;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/sign-up")
    public ResponseEntity<?> signUp(@RequestBody SignUpRequest request) {
        
        boolean isOk = userService.signUp(request);
        
        
        if (isOk) {
            return new ResponseEntity<String>(HttpStatus.OK);
        }
        return new ResponseEntity<String>(HttpStatus.BAD_REQUEST);
    }

    @PostMapping("/sign-in")
    public ResponseEntity<?> signIn(@RequestBody JwtRequest jwtRequest) {
        JwtResponse jwtResponse = authService.authorize(jwtRequest);
        return ResponseEntity.ok(jwtResponse);

        // todo ap 7/10 how does new response affect front?
    }

    /** Обновление accessToken по refreshToken. */
    @PostMapping("/refresh-access")
    public ResponseEntity<JwtResponse> refreshAccessToken(
            @RequestBody RefreshJwtRequest request) {
        return ResponseEntity.ok(authService.refreshAccessToken(request.getRefreshToken()));
    }

    /** Обновление refreshToken (ротация) по текущему refreshToken. */
    @PostMapping("/refresh-token")
    public ResponseEntity<JwtResponse> refreshRefreshToken(
            @RequestBody RefreshJwtRequest request) {
        return ResponseEntity.ok(authService.refreshRefreshToken(request.getRefreshToken()));
    }

// todo ap 6/10 delete this method? and remove referernce in game.html?
    @GetMapping(value = "/getUserInfo")     // todo ap 4/10 заменено на другой эндпойнт ниже? удалить этот?
    public ResponseEntity<?> getUserLoginByUuid(@RequestParam(name = "uuid") String uuidAsString) {

        String login = userService.getUserLoginByUuid(uuidAsString);
        HashSet<Role> roles = new HashSet<>();
        roles.add(Role.USER);
        FrontUser frontUser = new FrontUser(uuidAsString, login, roles);       // todo ap 6/10 extract user roles?

        return ResponseEntity.ok(frontUser.toString());

    }


    // todo ap 4/10 удалить FrontUser и метод выше?
    @GetMapping("/getUserInfoByToken")
    public ResponseEntity<?> getUserIdLoginAndRoles(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader) {

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String token = authHeader.substring(7);

        if (token.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        JwtAuthentication authentication;
        try {
            jwtProvider.validateAccessToken(token);
            Claims claims = jwtProvider.getClaims(token);
            authentication = jwtUtil.createAuthentication(claims);
        } catch (JwtException | IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        UUID userId = authentication.getUserId();

        MyUser user = userService.getUserByUuid(userId)           // todo ap ?/10 or simple user?
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Пользователь не найден"));

        UserInfoResponse response = new UserInfoResponse();
        response.setId(user.getUUID());
        response.setLogin(user.getLogin());
        response.setRoles(user.getRoles().stream()
                                        .map(Enum::name)
                                        .collect(Collectors.toSet()));

        return ResponseEntity.ok(response);
    }


}
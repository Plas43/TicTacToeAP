package com.ttt.web.controller.impl;


import com.ttt.datasource.model.MyUser;
import com.ttt.di.security.jwt.JwtAuthentication;
import com.ttt.di.security.jwt.JwtRequest;
import com.ttt.di.security.jwt.JwtResponse;
import com.ttt.di.security.jwt.RefreshJwtRequest;
import com.ttt.domain.service.UserService;
import com.ttt.domain.service.impl.AuthService;
import com.ttt.web.model.FrontUser;
import com.ttt.web.model.SignUpRequest;
import com.ttt.web.model.UserInfoResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;
    private final AuthService authService;

    public AuthController(UserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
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

// todo ap dummy uncomment
//    @GetMapping(value = "/getUserInfo")     // todo ap 4/10 заменено на другой эндпойнт ниже? удалить этот?
//    public ResponseEntity<?> getUserLoginByUuid(@RequestParam(name = "uuid") String uuidAsString) {
//
//        String login = userService.getUserLoginByUuid(uuidAsString);
//        FrontUser frontUser = new FrontUser(uuidAsString, login);       // todo ap 6/10 extract user roles?
//
//        return ResponseEntity.ok(frontUser.toString());
//
//    }


    // todo ap 4/10 удалить FrontUser и метод выше?
    @GetMapping("/getUserInfoByToken")      // todo ap 5/10 или всё-таки в параметрах accessToken?
    public ResponseEntity<?> getUserIdLoginAndRoles(
            @AuthenticationPrincipal JwtAuthentication authentication) {

        if (authentication == null) {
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
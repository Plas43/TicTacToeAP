package com.ttt.web.controller.impl;


import com.ttt.domain.service.UserService;
import com.ttt.domain.service.impl.AuthService;
import com.ttt.web.model.FrontUser;
import com.ttt.web.model.SignUpRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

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
    public ResponseEntity<?> signIn(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader) {

        UUID userId = authService.authorize(authHeader);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Неверные учётные данные"));
        }
        return ResponseEntity.status(HttpStatus.OK).body(Map.of("userId", userId));     // code 200
    }

    @GetMapping(value = "/getUserInfo")
    public ResponseEntity<?> getUserLoginByUuid(@RequestParam(name = "uuid") String uuidAsString) {

        String login = userService.getUserLoginByUuid(uuidAsString);
        FrontUser frontUser = new FrontUser(uuidAsString, login);

        return ResponseEntity.ok(frontUser.toString());

    }
}
package com.example.share.controller;

import com.example.share.model.User;
import com.example.share.service.AuthService;
import com.example.share.service.UserService;
import com.example.share.util.UserView;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    public AuthController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody RegisterRequest req) {
        User u = authService.register(req.username, req.password, req.nickname);
        return ResponseEntity.status(HttpStatus.CREATED).body(UserView.map(u));
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody LoginRequest req) {
        String token = authService.login(req.username, req.password);
        User u = authService.getUserByToken(token);
        Map<String, Object> m = new HashMap<>();
        m.put("token", token);
        m.put("user", UserView.map(u));
        return m;
    }

    @PostMapping("/logout")
    public Map<String, String> logout(@RequestHeader(value = "Authorization", required = false) String auth) {
        authService.logout(extractToken(auth));
        return Map.of("status", "ok");
    }

    @GetMapping("/user/me")
    public Map<String, Object> me(@RequestHeader(value = "Authorization", required = false) String auth) {
        User u = authService.requireUser(auth);
        return UserView.mapWithCounts(u, userService.countMaterials(u.getId()), userService.countPosts(u.getId()));
    }

    private String extractToken(String authorizationHeader) {
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            return authorizationHeader.substring(7);
        }
        return authorizationHeader;
    }

    public static class RegisterRequest {
        public String username;
        public String password;
        public String nickname;
    }

    public static class LoginRequest {
        public String username;
        public String password;
    }
}

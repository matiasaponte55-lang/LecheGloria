package com.gloria.trazabilidad.controller;

import com.gloria.trazabilidad.config.JwtService;
import com.gloria.trazabilidad.config.UserDirectory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {

    public record LoginRequest(String email, String password) {}

    private final JwtService jwtService;

    public AuthController(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "service", "Leche Gloria S.A. - Planta Arequipa");
    }

    @GetMapping("/auth/profiles")
    public List<Map<String, String>> getDemoProfiles() {
        return UserDirectory.listPublicProfiles();
    }

    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        var optUser = UserDirectory.authenticate(request.email(), request.password());
        if (optUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Credenciales corporativas invalidas"));
        }
        var user = optUser.get();
        String token = jwtService.generateToken(user);
        return ResponseEntity.ok(Map.of(
            "token", token,
            "user", Map.of(
                "id", user.id().toString(),
                "email", user.email(),
                "nombreCompleto", user.nombreCompleto(),
                "rol", user.rol(),
                "area", user.area()
            )
        ));
    }
}

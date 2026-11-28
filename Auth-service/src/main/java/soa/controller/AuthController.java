
package soa.controller;

import java.util.Map;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import soa.Auth_service.entity.User;
import soa.service.AuthService;
import soa.service.JwtUtil;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtUtil jwtUtil;

    public AuthController(AuthService authService, JwtUtil jwtUtil) {
        this.authService = authService;
        this.jwtUtil = jwtUtil;
    }

    // USER REGISTRATION
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody User user) {

        try {
            // Every newly registered account gets USER role
            user.setRole("USER");

            User savedUser = authService.register(user);

            return ResponseEntity.ok(Map.of(
                    "message", "User registered successfully",
                    "id", savedUser.getId(),
                    "email", savedUser.getEmail(),
                    "role", savedUser.getRole()
            ));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // USER LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody Map<String, String> request) {

        try {
            String email = request.get("email");
            String password = request.get("password");

            User user = authService.login(email, password);

            // Generate JWT with email and actual role
            String token = jwtUtil.generateToken(
                    user.getEmail(),
                    user.getRole()
            );

            return ResponseEntity.ok(Map.of(
                    "message", "Login successful",
                    "token", token,
                    "email", user.getEmail(),
                    "role", user.getRole()
            ));

        } catch (RuntimeException e) {
            return ResponseEntity.status(401)
                    .body("Invalid email or password");
        }
    }
}

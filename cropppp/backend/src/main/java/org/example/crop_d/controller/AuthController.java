package org.example.crop_d.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.crop_d.dto.agent.AgentRegistrationRequest;
import org.example.crop_d.dto.agent.AgentResponse;
import org.example.crop_d.dto.auth.LoginRequest;
import org.example.crop_d.dto.auth.LoginResponse;
import org.example.crop_d.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication Controller
 * Handles login and agent registration
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Authentication endpoints")
@CrossOrigin(origins = "http://localhost:4200", allowCredentials = "true")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "User login", description = "Authenticate user and return JWT token")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/register/agent")
    @Operation(summary = "Agent registration", description = "Register new agent (pending approval)")
    public ResponseEntity<AgentResponse> registerAgent(@RequestBody AgentRegistrationRequest request) {
        AgentResponse response = authService.registerAgent(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}

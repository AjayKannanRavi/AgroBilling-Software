package com.yourorg.agrobilling.controller;

import com.yourorg.agrobilling.config.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final Logger log = LoggerFactory.getLogger(getClass());

    private final AuthenticationManager authManager;
    private final UserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;

    public AuthController(AuthenticationManager authManager,
                          UserDetailsService userDetailsService,
                          JwtUtil jwtUtil) {
        this.authManager = authManager;
        this.userDetailsService = userDetailsService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String,String> body) {
        String username = body.get("username");
        String password = body.get("password");
        log.info("Login attempt for username='{}' (password present? {})", username, password != null);

        if (username == null || password == null) {
            return ResponseEntity.badRequest().body(Map.of("error","username and password required"));
        }

        try {
            authManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));
            UserDetails ud = userDetailsService.loadUserByUsername(username);
            String token = jwtUtil.generateToken(ud);
            log.info("Authenticated {} successfully", username);
            return ResponseEntity.ok(Map.of("token", token));
        } catch (BadCredentialsException ex) {
            log.warn("Bad credentials for user {}", username);
            return ResponseEntity.status(405).body(Map.of("error", "Invalid credentials"));
        } catch (Exception ex) {
            log.error("Auth error for user {}: {}", username, ex.getMessage(), ex);
            return ResponseEntity.status(500).body(Map.of("error", "Authentication error"));
        }
    }
}

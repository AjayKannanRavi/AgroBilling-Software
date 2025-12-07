package com.yourorg.agrobilling.service;

import com.yourorg.agrobilling.config.JwtUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authManager;
    private final UserDetailsService uds;
    private final JwtUtil jwtUtil;

    public AuthService(AuthenticationManager authManager, UserDetailsService uds, JwtUtil jwtUtil) {
        this.authManager = authManager;
        this.uds = uds;
        this.jwtUtil = jwtUtil;
    }

    public String loginAndGetToken(String username, String password) {
        authManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));
        var user = uds.loadUserByUsername(username);
        return jwtUtil.generateToken(user);
    }
}

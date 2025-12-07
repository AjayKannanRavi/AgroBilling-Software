package com.yourorg.agrobilling.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest(properties = {
        "jwt.secret=abcdefghijklmnopqrstuvwxyzabcdefghijklmnopqrstuvwxyz",
        "jwt.expiration-ms=3600000"
})
@ActiveProfiles("test")
public class JwtUtilTest {

    @Autowired private JwtUtil jwtUtil;

    @Test
    void generate_and_validate_token() {
        UserDetails u = User.withUsername("admin").password("noop").roles("ADMIN").build();
        String token = jwtUtil.generateToken(u);
        assertThat(token).isNotBlank();
        assertThat(jwtUtil.validateToken(token)).isTrue();
        assertThat(jwtUtil.extractUsername(token)).isEqualTo("admin");
    }
}

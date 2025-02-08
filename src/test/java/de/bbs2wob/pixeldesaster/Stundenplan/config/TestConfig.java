package de.bbs2wob.pixeldesaster.Stundenplan.config;

import de.bbs2wob.pixeldesaster.Stundenplan.security.JwtUtil;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

@TestConfiguration
public class TestConfig {

    @Bean
    public JwtUtil jwtUtil() {
        return new JwtUtil();
    }

    @Bean
    public UserDetailsService userDetailsService(SecurityConfig securityConfig) {
        return new InMemoryUserDetailsManager(
                User.withUsername("testuser@example.com")
                        .password(securityConfig.passwordEncoder().encode("password123"))
                        .roles("USER")
                        .build());
    }

    @Bean
    public AuthenticationProvider authenticationProvider(SecurityConfig securityConfig) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService(securityConfig));
        provider.setPasswordEncoder(securityConfig.passwordEncoder());
        return provider;
    }
}
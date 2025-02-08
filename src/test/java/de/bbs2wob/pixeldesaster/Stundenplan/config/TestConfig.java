package de.bbs2wob.pixeldesaster.Stundenplan.config;

import de.bbs2wob.pixeldesaster.Stundenplan.repository.CourseRepository;
import de.bbs2wob.pixeldesaster.Stundenplan.repository.LessonRepository;
import de.bbs2wob.pixeldesaster.Stundenplan.repository.UserRepository;
import de.bbs2wob.pixeldesaster.Stundenplan.security.JwtUtil;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;

@TestConfiguration
public class TestConfig {

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private CourseRepository courseRepository;

    @MockBean
    private LessonRepository lessonRepository;

    @Bean
    public JwtUtil jwtUtil() {
        return new JwtUtil();
    }

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        return new InMemoryUserDetailsManager(
                User.withUsername("admin@example.com")
                        .password(passwordEncoder.encode("password123"))
                        .roles("ADMIN")
                        .build(),
                User.withUsername("teacher@example.com")
                        .password(passwordEncoder.encode("password123"))
                        .roles("TEACHER")
                        .build(),
                User.withUsername("student@example.com")
                        .password(passwordEncoder.encode("password123"))
                        .roles("STUDENTS")
                        .build());
    }

    @Bean
    public AuthenticationProvider authenticationProvider(UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }
}
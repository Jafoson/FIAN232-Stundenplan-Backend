package de.bbs2wob.pixeldesaster.Stundenplan.service;

import de.bbs2wob.pixeldesaster.Stundenplan.model.User;
import de.bbs2wob.pixeldesaster.Stundenplan.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;


import java.util.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    // Konstruktorbasierte Injektion des UserRepository
    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String mail) throws UsernameNotFoundException {
        User userEntity = userRepository.findByEmail(mail)
                .orElseThrow(() -> new UsernameNotFoundException("Benutzer nicht gefunden: " + mail));

        return new org.springframework.security.core.userdetails.User(
                userEntity.getEmail(),
                userEntity.getEncryptedPassword(),
                userEntity.getRoles().stream()
                        .map(role -> new SimpleGrantedAuthority(role.getName()))
                        .toList() // Rollen in eine Spring Security-kompatible Liste umwandeln
        );
    }
}
package com.example.demo.infrastructure.security;

import com.example.demo.domain.port.out.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

/**
 * Servicio para cargar usuarios en Spring Security.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements ReactiveUserDetailsService {

    private final UserRepositoryPort userRepository;

    @Override
    public Mono<UserDetails> findByUsername(String usernameOrId) {
        log.debug("Buscando usuario: {}", usernameOrId);
        
        // Primero intentar buscar por ID
        return userRepository.findById(usernameOrId)
                .switchIfEmpty(
                        // Si no encuentra por ID, buscar por email
                        userRepository.findByEmail(usernameOrId)
                                .switchIfEmpty(
                                        // Si no encuentra por email, buscar por username
                                        userRepository.findByUsername(usernameOrId)
                                )
                )
                .map(user -> User.builder()
                        .username(user.getId())
                        .password(user.getPassword())
                        .roles("USER")
                        .build())
                .switchIfEmpty(Mono.error(new UsernameNotFoundException("Usuario no encontrado: " + usernameOrId)));
    }
}

package com.example.demo.infrastructure.security;

import com.example.demo.domain.port.out.TokenServicePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.Collections;

/**
 * Filtro de autenticación JWT para Spring WebFlux.
 * Extrae el token del header Authorization y valida.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter implements WebFilter {

    private final TokenServicePort tokenService;
    private final ReactiveUserDetailsService userDetailsService;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return chain.filter(exchange);
        }

        String token = authHeader.substring(7);

        return tokenService.validateToken(token)
                .flatMap(isValid -> {
                    if (!isValid) {
                        return chain.filter(exchange);
                    }
                    return tokenService.extractUserId(token)
                            .flatMap(userId -> 
                                userDetailsService.findByUsername(userId)
                                    .flatMap(userDetails -> {
                                        UsernamePasswordAuthenticationToken auth = 
                                                new UsernamePasswordAuthenticationToken(
                                                        userDetails,
                                                        null,
                                                        Collections.emptyList()
                                                );
                                        return chain.filter(exchange)
                                                .contextWrite(ReactiveSecurityContextHolder
                                                        .withAuthentication(auth));
                                    })
                            );
                });
    }
}

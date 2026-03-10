package com.example.demo.infrastructure.config;

import com.example.demo.infrastructure.adapter.websocket.WebSocketNotificationPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.socket.server.support.WebSocketHandlerAdapter;

/**
 * Configuración de WebSocket para WebFlux.
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class WebSocketConfig {

    private final WebSocketNotificationPublisher notificationPublisher;

    @Bean
    public WebSocketHandlerAdapter webSocketHandlerAdapter() {
        return new WebSocketHandlerAdapter();
    }
}

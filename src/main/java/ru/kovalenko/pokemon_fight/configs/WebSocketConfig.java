package ru.kovalenko.pokemon_fight.configs;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    public static final String PLAYER_PREFIX = "/play";
    public static final String GAME_PREFIX = "/game";
    public static final String WEB_SOCKET_PATH = "/ws";

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.setApplicationDestinationPrefixes(PLAYER_PREFIX);
        registry.enableSimpleBroker(GAME_PREFIX);
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint(WEB_SOCKET_PATH)
                .setAllowedOrigins("http://localhost:8080", "http://127.0.0.1:8080")
                .withSockJS();
    }
}

package ru.kovalenko.pokemon_fight.configs;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * WebSocket configuration for the Pokemon Fight application.
 * <p>
 * This class configures WebSocket connections using the STOMP protocol for real-time
 * message exchange between clients.
 * </p>
 * <p>
 * Configuration includes:
 * <ul>
 *     <li>Application prefix (sending messages): {@code /play}</li>
 *     <li>Broker prefix (receiving messages): {@code /game}</li>
 *     <li>WebSocket endpoint: {@code /ws} with SockJS support</li>
 *     <li>Allowed origins: {@code http://localhost:8080}, {@code http://127.0.0.1:8080}</li>
 * </ul>
 * </p>
 *
 * @author da.d.kovalenko
 * @see WebSocketMessageBrokerConfigurer
 * @see EnableWebSocketMessageBroker
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    /**
     * Prefix for sending messages from clients.
     */
    public static final String PLAYER_PREFIX = "/play";

    /**
     * Prefix for receiving messages from the broker.
     */
    public static final String GAME_PREFIX = "/game";

    /**
     * Prefix for receiving messages from the broker.
     */
    public static final String STORY_PREFIX = "/story";

    /**
     * WebSocket endpoint connection path.
     */
    public static final String WEB_SOCKET_PATH = "/ws";

    /**
     * Configures the message broker for STOMP message routing.
     * <p>
     * This method configures:
     * <ul>
     *     <li>Simple built-in broker for {@code /game} prefix — messages are broadcast to subscribers</li>
     *     <li>Application destination prefix {@code /play} for messages routed to application controllers</li>
     * </ul>
     * </p>
     *
     * @param registry message broker registry for routing configuration
     */
    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.setApplicationDestinationPrefixes(PLAYER_PREFIX);
        registry.enableSimpleBroker(GAME_PREFIX, STORY_PREFIX);
    }

    /**
     * Registers STOMP endpoints for WebSocket connections.
     * <p>
     * Configures the {@code /ws} endpoint with SockJS support for compatibility with
     * browsers that do not support native WebSocket. Allows connections only from
     * the local frontend (port 8080).
     * </p>
     *
     * @param registry STOMP endpoint registry for endpoint registration
     */
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint(WEB_SOCKET_PATH)
                .setAllowedOrigins("http://localhost:8080", "http://127.0.0.1:8080")
                .withSockJS();
    }
}

package ru.kovalenko.pokemon_fight.handlers;

import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class GameWSConnectionHandler {

    private static final Pattern JOIN_GAME_PATTERN = Pattern.compile("/game/join/([0-9a-fA-F\\-]{36})");

    private final Map<UUID, Set<String>> gameSubscriptions = new ConcurrentHashMap<>();

    @EventListener
    public void handleSubscribe(SessionSubscribeEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String destination = headerAccessor.getDestination();
        String sessionId = headerAccessor.getSessionId();

        System.out.println("Подписка на " + destination + " от сессии " + sessionId);

        if (destination != null) {
            extractGameId(destination).ifPresent(gameId -> {
                gameSubscriptions
                        .computeIfAbsent(gameId, k -> ConcurrentHashMap.newKeySet())
                        .add(sessionId);

                System.out.println("Сессия " + sessionId + " подписалась на игру: " + gameId);
            });
        }
    }
    /**
     * Извлечение gameId из destination
     */
    private Optional<UUID> extractGameId(String destination) {
        Matcher joinMatcher = JOIN_GAME_PATTERN.matcher(destination);

        if (joinMatcher.matches()) {
            return Optional.of(UUID.fromString(joinMatcher.group(1)));
        }

        return Optional.empty();
    }

}

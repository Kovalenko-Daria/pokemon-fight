package ru.kovalenko.pokemon_fight.handlers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.springframework.web.socket.messaging.SessionUnsubscribeEvent;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Handler for tracking WebSocket connections in story mode.
 * Unlike game mode, this handler only tracks connections without join logic.
 *
 * @author da.d.kovalenko
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StoryWSConnectionHandler {

    private static final Pattern STORY_LEVEL_PATTERN = Pattern.compile("/story/level/update/([0-9a-fA-F\\-]{36})");

    private final Map<UUID, Set<String>> storyLevelSubscriptions = new ConcurrentHashMap<>();

    @EventListener
    public void handleConnect(SessionConnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();
        log.info("Session " + sessionId + " connected to story WebSocket");
    }

    @EventListener
    public void handleUnsubscribe(SessionUnsubscribeEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String destination = headerAccessor.getDestination();
        String sessionId = headerAccessor.getSessionId();

        if (destination != null) {
            extractStoryLevelProgressId(destination).ifPresent(storyLevelProgressId -> {
                storyLevelSubscriptions.computeIfPresent(storyLevelProgressId, (id, sessions) -> {
                    sessions.remove(sessionId);
                    if (sessions.isEmpty()) {
                        storyLevelSubscriptions.remove(id);
                    }
                    return sessions;
                });
                log.info("Session " + sessionId + " unsubscribed from story level " + storyLevelProgressId);
            });
        }
    }

    @EventListener
    public void handleDisconnect(SessionDisconnectEvent event) {
        String sessionId = event.getSessionId();

        storyLevelSubscriptions.forEach((storyLevelProgressId, sessions) -> {
            sessions.remove(sessionId);
        });

        storyLevelSubscriptions.entrySet().removeIf(entry -> entry.getValue().isEmpty());

        log.info("Session " + sessionId + " disconnected. All story level subscriptions were deleted");
    }

    /**
     * Extract storyLevelProgressId from destination.
     */
    private Optional<UUID> extractStoryLevelProgressId(String destination) {
        Matcher matcher = STORY_LEVEL_PATTERN.matcher(destination);

        if (matcher.matches()) {
            return Optional.of(UUID.fromString(matcher.group(1)));
        }

        return Optional.empty();
    }
}

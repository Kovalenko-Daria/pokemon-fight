package ru.kovalenko.pokemon_fight.handlers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;
import org.springframework.web.socket.messaging.SessionUnsubscribeEvent;
import ru.kovalenko.pokemon_fight.controllers.GameWSController;
import ru.kovalenko.pokemon_fight.entities.Game;
import ru.kovalenko.pokemon_fight.entities.Skill;
import ru.kovalenko.pokemon_fight.event.GameJoinEvent;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.exceptions.UnavailableItemException;
import ru.kovalenko.pokemon_fight.model.GameActionDTO;
import ru.kovalenko.pokemon_fight.model.GameStatus;
import ru.kovalenko.pokemon_fight.model.GameType;
import ru.kovalenko.pokemon_fight.model.WSMessageType;
import ru.kovalenko.pokemon_fight.services.GameService;
import ru.kovalenko.pokemon_fight.utils.GameActionUtil;
import ru.kovalenko.pokemon_fight.utils.GameRepositoryUtil;
import ru.kovalenko.pokemon_fight.utils.SkillRepositoryUtil;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Component
@RequiredArgsConstructor
public class GameWSConnectionHandler {

    private static final Pattern JOIN_GAME_PATTERN = Pattern.compile("/game/join/([0-9a-fA-F\\-]{36})");
    private final GameRepositoryUtil gameRepositoryUtil;
    private final GameService gameService;

    public static final Integer REACTION_MS = 3000;
    /**
     * Object for sending messages in WebSocket connection.
     */
    @Autowired
    private final GameWSController gameWSController;

    /**
     * Mapper for converting GameActionDTO.
     */
    private final GameActionUtil gameActionMapper;

    private final SkillRepositoryUtil skillRepositoryUtil;


    private final Map<UUID, Set<String>> gameSubscriptions = new ConcurrentHashMap<>();

    @EventListener
    public void handleJoin(GameJoinEvent event) {
        gameSubscriptions
                .computeIfAbsent(event.getGameId(), k -> ConcurrentHashMap.newKeySet())
                .add(event.getSessionId());
        log.info("Session " + event.getSessionId() + " subscribed on game " + event.getGameId());
        try {
            checkGameType(event.getGameId());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @EventListener
    public void handleUnsubscribe(SessionUnsubscribeEvent event) {
            StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
            String destination = headerAccessor.getDestination();
            String sessionId = headerAccessor.getSessionId();

            if (destination != null) {
                extractGameId(destination).ifPresent(gameId -> {
                    gameSubscriptions.computeIfPresent(gameId, (id, sessions) -> {
                        sessions.remove(sessionId);
                        if (sessions.isEmpty()) {
                            gameSubscriptions.remove(id);
                        }
                        return sessions;
                    });
                    log.info("Session " + sessionId + " unsubscribed from game " + gameId);
                });
            }
    }

    @EventListener
    public void handleDisconnect(SessionDisconnectEvent event) {
        String sessionId = event.getSessionId();

        gameSubscriptions.forEach((gameId, sessions) -> {
            sessions.remove(sessionId);
        });

        gameSubscriptions.entrySet().removeIf(entry -> entry.getValue().isEmpty());

        log.info("Session " + sessionId + " disconnected. All it's subscriptions were deleted");
    }

    private void checkGameType(UUID gameId) throws NotFoundException, UnavailableItemException, InterruptedException {
        Game game = gameRepositoryUtil.getGameByGameId(gameId);

        if (game.getType() == GameType.COMPUTER) {
            triggerComputerMove(gameId);
        }
    }

    private void triggerComputerMove(UUID gameId) throws NotFoundException, UnavailableItemException, InterruptedException {
        log.info("Computer move triggered for game " + gameId);
        while (gameSubscriptions.containsKey(gameId)) {
            Thread.sleep(REACTION_MS);
            Game game = gameRepositoryUtil.getGameByGameId(gameId);
            if (game.getStatus() == GameStatus.FINISHED) {
                break;
            }
            GameActionDTO computerAction = gameService.createMoveComputer(gameId);
            gameWSController.sendMessage(gameId, WSMessageType.MOVE, gameActionMapper.gameActionDTOToWSDTO(computerAction), "move computer ");
            gameWSController.sendMessage(gameId, WSMessageType.GAME_UPDATE, gameService.moveComputer(computerAction), "game computer ");
            Skill skill = skillRepositoryUtil.getSkillBySkillId(computerAction.getAttackSkillId());
            Thread.sleep(skill.getCooldown());
        }
        log.info("Computer stopped triggering actions for game " + gameId);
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

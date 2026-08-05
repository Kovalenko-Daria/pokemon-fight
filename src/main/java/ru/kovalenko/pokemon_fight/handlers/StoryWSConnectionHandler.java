package ru.kovalenko.pokemon_fight.handlers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;
import org.springframework.web.socket.messaging.SessionUnsubscribeEvent;
import ru.kovalenko.pokemon_fight.controllers.StoryWSController;
import ru.kovalenko.pokemon_fight.entities.Game;
import ru.kovalenko.pokemon_fight.entities.Skill;
import ru.kovalenko.pokemon_fight.entities.StoryLevel;
import ru.kovalenko.pokemon_fight.entities.StoryLevelProgress;
import ru.kovalenko.pokemon_fight.events.StoryLevelProgressEvent;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.exceptions.UnavailableItemException;
import ru.kovalenko.pokemon_fight.model.GameActionDTO;
import ru.kovalenko.pokemon_fight.model.GameStatus;
import ru.kovalenko.pokemon_fight.model.StoryLevelActionDTO;
import ru.kovalenko.pokemon_fight.model.WSMessageType;
import ru.kovalenko.pokemon_fight.services.StoryService;
import ru.kovalenko.pokemon_fight.utils.GameActionUtil;
import ru.kovalenko.pokemon_fight.utils.SkillRepositoryUtil;
import ru.kovalenko.pokemon_fight.utils.StoryActionUtil;
import ru.kovalenko.pokemon_fight.utils.StoryLevelProgressRepositoryUtil;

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

    public static final Integer REACTION_MS = 3000;

    private final Map<String, UUID> storyLevelSubscriptions = new ConcurrentHashMap<>();

    private final StoryLevelProgressRepositoryUtil storyLevelProgressRepositoryUtil;

    private final StoryWSController storyWSController;

    private final SkillRepositoryUtil skillRepositoryUtil;

    private final StoryService storyService;

    private final StoryActionUtil storyActionMapper;

    @EventListener
    public void handleConnect(StoryLevelProgressEvent event) throws NotFoundException, InterruptedException, UnavailableItemException {
        storyLevelSubscriptions.put(event.getSessionId(), event.getStoryLevelProgressId());
        log.info("Session " + event.getSessionId() + " subscribed to story level progress " + event.getStoryLevelProgressId());
        triggerStoryComputerMove(event.getSessionId(), event.getStoryLevelProgressId());
    }

    @EventListener
    public void handleDisconnect(SessionDisconnectEvent event) {
        String sessionId = event.getSessionId();

        storyLevelSubscriptions.remove(sessionId);

        log.info("Session " + sessionId + " disconnected. All it's subscriptions were deleted");
    }

    private void triggerStoryComputerMove(String sessionId, UUID storyLevelProgressId) throws NotFoundException, UnavailableItemException, InterruptedException {
        log.info("Computer move triggered for story level " + storyLevelProgressId);
        Thread.sleep(REACTION_MS);
        while (storyLevelSubscriptions.containsKey(sessionId)) {
            StoryLevelProgress storyLevelProgress = storyLevelProgressRepositoryUtil.getStoryLevelProgressByStoryLevelProgressId(storyLevelProgressId);
            if (StoryService.FINAL_STORY_LEVEL_PROGRESS_STATUS.contains(storyLevelProgress.getStatus())) {
                break;
            }
            StoryLevelActionDTO computerAction = storyService.createMoveComputer(storyLevelProgressId);
            storyWSController.sendMessage(storyLevelProgressId, WSMessageType.STORY_LEVEL_MOVE, storyActionMapper.storyLevelActionDTOToWSDTO(computerAction), "story move computer ");
            storyWSController.sendMessage(storyLevelProgressId, WSMessageType.STORY_LEVEL_UPDATE, storyService.movePlayer(computerAction), "story computer ");
            Skill skill = skillRepositoryUtil.getSkillBySkillId(computerAction.getAttackSkillId());
            Thread.sleep(skill.getCooldown());
            Thread.sleep(REACTION_MS);
        }
        log.info("Computer stopped triggering actions for story level " + storyLevelProgressId);
    }
}

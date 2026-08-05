package ru.kovalenko.pokemon_fight.controllers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.annotation.SubscribeMapping;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import ru.kovalenko.pokemon_fight.events.GameJoinEvent;
import ru.kovalenko.pokemon_fight.events.StoryLevelProgressEvent;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.exceptions.UnavailableItemException;
import ru.kovalenko.pokemon_fight.model.*;
import ru.kovalenko.pokemon_fight.services.StoryService;
import ru.kovalenko.pokemon_fight.utils.StoryActionUtil;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

/**
 * WebSocket controller for processing player actions in story mode.
 *
 * @author da.d.kovalenko
 * @see Controller
 * @see StoryService
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class StoryWSController {

    public static final String STORY_LEVEL_JOIN_PATH = "/story/level/join/{storyLevelProgressId}";

    /**
     * Topic for sending story level state.
     */
    public static final String STORY_LEVEL_UPDATE_PATH = "/story/level/update/";

    /**
     * Topic for sending move in story level.
     */
    public static final String STORY_LEVEL_MOVE_PATH = "/story/level/move/{storyLevelProgressId}";

    /**
     * Service with story business logic.
     */
    private final StoryService storyService;

    /**
     * Mapper for converting StoryLevelActionDTO.
     */
    private final StoryActionUtil storyActionMapper;

    /**
     * Mapper for serializing objects to JSON for logging.
     */
    @Autowired
    private final ObjectMapper mapper;

    /**
     * Object for sending messages in WebSocket connection.
     */
    @Autowired
    private final SimpMessagingTemplate messagingTemplate;

    @Autowired
    private ApplicationEventPublisher publish;

    @MessageMapping(STORY_LEVEL_JOIN_PATH)
    public void joinStoryLevel(@DestinationVariable UUID storyLevelProgressId, StompHeaderAccessor headerAccessor) throws NotFoundException {
        log.info("Attempt to join story level " + storyLevelProgressId);
        sendMessage(storyLevelProgressId, WSMessageType.STORY_LEVEL_UPDATE, storyService.getStoryLevelData(storyLevelProgressId), "join story ");
        publish.publishEvent(StoryLevelProgressEvent.builder()
                .storyLevelProgressId(storyLevelProgressId)
                .sessionId(headerAccessor.getSessionId())
                .build());
    }

    /**
     * Handles message with player move in the story level.
     *
     * @param storyLevelProgressId identifier of the story level progress where action is done
     * @param storyLevelActionDTO  object with description of the player move
     */

    @MessageMapping(STORY_LEVEL_MOVE_PATH)
    public void moveStoryLevel(@DestinationVariable UUID storyLevelProgressId,
                               @Payload @Validated StoryLevelActionDTO storyLevelActionDTO) throws NotFoundException, UnavailableItemException {
        sendMessage(storyLevelProgressId, WSMessageType.STORY_LEVEL_MOVE, storyActionMapper.storyLevelActionDTOToWSDTO(storyLevelActionDTO), "story move player ");
        sendMessage(storyLevelProgressId, WSMessageType.STORY_LEVEL_UPDATE, storyService.movePlayer(storyLevelActionDTO), "story player ");
    }

    /**
     * Handles sending message to user.
     *
     * @param storyLevelProgressId identifier of the story level progress where action is done
     * @param storyLevelData       object with description of the story level status
     * @param logPrefix            start of log message
     */
    public void sendMessage(UUID storyLevelProgressId, WSMessageType type, WSDTO storyLevelData, String logPrefix) {
        WSMessageDTO message = WSMessageDTO.builder()
                .type(type)
                .data(storyLevelData)
                .build();
        messagingTemplate.convertAndSend(STORY_LEVEL_UPDATE_PATH + storyLevelProgressId, message);
        log.info(logPrefix + mapper.writeValueAsString(message));
    }
}

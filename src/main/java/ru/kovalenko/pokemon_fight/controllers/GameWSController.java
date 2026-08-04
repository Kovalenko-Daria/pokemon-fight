package ru.kovalenko.pokemon_fight.controllers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import ru.kovalenko.pokemon_fight.events.GameJoinEvent;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.exceptions.UnavailableItemException;
import ru.kovalenko.pokemon_fight.exceptions.WrongAmountPokemonException;
import ru.kovalenko.pokemon_fight.utils.GameActionUtil;
import ru.kovalenko.pokemon_fight.model.*;
import ru.kovalenko.pokemon_fight.services.GameService;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

/**
 * WebSocket controller for processing player actions.
 *
 * @author da.d.kovalenko
 * @see Controller
 * @see GameService
 */

@Slf4j
@Controller
@RequiredArgsConstructor
public class GameWSController {

    /**
     * Topic for joining game.
     */
    public static final String JOIN_GAME_PATH = "/game/join/{gameId}";
    /**
     * Topic for getting player move actions.
     */
    public static final String MOVE_GAME_PATH = "/game/move/{gameId}";
    /**
     * Topic for sending game state.
     */
    public static final String GAME_UPDATE_PATH = "/game/update/";

    /**
     * Service with game business logic.
     */
    private final GameService gameService;

    /**
     * Mapper for converting GameActionDTO.
     */
    private final GameActionUtil gameActionMapper;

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

    /**
     * Handles message of joining game.
     *
     * @param gameId identifier of the gama which is joined
     */
    @MessageMapping(JOIN_GAME_PATH)
    public void joinGame(@DestinationVariable UUID gameId,
                         @Payload @Validated JoinGameDTO joinGameDTO,
                         StompHeaderAccessor headerAccessor) throws NotFoundException, WrongAmountPokemonException, UnavailableItemException {
        log.info("Player " + joinGameDTO.getPlayerId() + " attempts to join game " + gameId);
        gameService.joinGame(gameId, joinGameDTO);
        log.info("Player " + joinGameDTO.getPlayerId() + " joined game " + gameId);
        sendMessage(gameId, WSMessageType.GAME_UPDATE, gameService.getGameData(gameId), "join game ");
        publish.publishEvent(GameJoinEvent.builder()
                .gameId(gameId)
                .sessionId(headerAccessor.getSessionId())
                .build());
    }

    /**
     * Handles message with player move in the game.
     *
     * @param gameId              identifier of the gama where action is done
     * @param playerGameActionDTO object with description of the player move
     */
    @MessageMapping(MOVE_GAME_PATH)
    public void moveGame(@DestinationVariable UUID gameId,
                         @Payload @Validated GameActionDTO playerGameActionDTO) throws NotFoundException, UnavailableItemException {
        sendMessage(gameId, WSMessageType.GAME_MOVE, gameActionMapper.gameActionDTOToWSDTO(playerGameActionDTO), "move player ");
        sendMessage(gameId, WSMessageType.GAME_UPDATE, gameService.movePlayer(playerGameActionDTO), "game player ");
    }

    /**
     * Handles sending message to user.
     *
     * @param gameId    identifier of the gama where action is done
     * @param gameData  object with description of the game status
     * @param logPrefix start of log message
     */
    public void sendMessage(UUID gameId, WSMessageType type, WSDTO gameData, String logPrefix) {
        WSMessageDTO message = WSMessageDTO.builder()
                .type(type)
                .data(gameData)
                .build();
        messagingTemplate.convertAndSend(GAME_UPDATE_PATH + gameId, message);
        log.info(logPrefix + mapper.writeValueAsString(message));
    }

}

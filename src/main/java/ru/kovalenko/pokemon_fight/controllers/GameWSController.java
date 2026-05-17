package ru.kovalenko.pokemon_fight.controllers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.exceptions.UnavailableItemException;
import ru.kovalenko.pokemon_fight.mappers.GameActionMapperImpl;
import ru.kovalenko.pokemon_fight.model.GameActionDTO;
import ru.kovalenko.pokemon_fight.model.GameDataWSDTO;
import ru.kovalenko.pokemon_fight.model.WSMessageDTO;
import ru.kovalenko.pokemon_fight.model.WSMessageType;
import ru.kovalenko.pokemon_fight.services.GameServiceImpl;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

/**
 * WebSocket controller for processing player actions.
 * @author da.d.kovalenko
 * @see Controller
 * @see GameServiceImpl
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
    private final GameServiceImpl gameService;

    /**
     * Mapper for converting GameActionDTO.
     */
    private final GameActionMapperImpl gameActionMapper;

    /**
     * Mapper for serializing objects to JSON for logging.
     */
    private final ObjectMapper mapper;

    /**
     * Object for sending messages in WebSocket connection.
     */
    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    /**
     * Handles message of joining game.
     * @param gameId identifier of the gama which is joined
     */
    @MessageMapping(JOIN_GAME_PATH)
    public void joinGame(@DestinationVariable UUID gameId) throws NotFoundException {
        GameDataWSDTO gameData = gameService.getGameData(gameId);
        WSMessageDTO message = WSMessageDTO.builder()
                .type(WSMessageType.GAME_UPDATE)
                .data(gameData)
                .build();
        log.info("join game " + mapper.writeValueAsString(message));
        messagingTemplate.convertAndSend(GAME_UPDATE_PATH + gameId, message);
    }

    /**
     * Handles message with player move in the game.
     * @param gameId identifier of the gama where action is done
     * @param playerGameActionDTO object with description of the player move
     */
    @MessageMapping(MOVE_GAME_PATH)
    public void moveGame(@DestinationVariable UUID gameId,
                         @Payload @Validated GameActionDTO playerGameActionDTO) throws NotFoundException, UnavailableItemException {
        WSMessageDTO messageMove = WSMessageDTO.builder()
                .type(WSMessageType.MOVE)
                .data(gameActionMapper.gameActionDTOToWSDTO(playerGameActionDTO))
                .build();
        log.info("move player " + mapper.writeValueAsString(messageMove));
        messagingTemplate.convertAndSend(GAME_UPDATE_PATH + gameId, messageMove);
        GameDataWSDTO gameData = gameService.movePlayer(playerGameActionDTO);
        WSMessageDTO messageGame = WSMessageDTO.builder()
                .type(WSMessageType.GAME_UPDATE)
                .data(gameData)
                .build();
        log.info("game player " + messageGame.toString());
        messagingTemplate.convertAndSend(GAME_UPDATE_PATH + gameId, messageGame);
    }

}

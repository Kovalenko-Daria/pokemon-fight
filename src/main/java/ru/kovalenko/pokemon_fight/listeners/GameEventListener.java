package ru.kovalenko.pokemon_fight.listeners;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.controllers.GameWSController;
import ru.kovalenko.pokemon_fight.events.GameMoveEvent;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.exceptions.UnavailableItemException;
import ru.kovalenko.pokemon_fight.mappers.GameActionMapperImpl;
import ru.kovalenko.pokemon_fight.model.*;
import ru.kovalenko.pokemon_fight.services.GameServiceImpl;
import ru.kovalenko.pokemon_fight.services.GameServiceImpl;;

/**
 * Listener to handle event for triggering computer move in game
 * @author da.d.kovalenko
 * @see GameServiceImpl
 * @see GameEventListener
 */

@Slf4j
@Component
@RequiredArgsConstructor
public class GameEventListener {

    /**
     * Service with game business logic.
     */
    private final GameServiceImpl gameService;
    /**
     * Mapper.
     */
    private final GameActionMapperImpl gameActionMapper;

    /**
     * Object for sending messages in WebSocket connection.
     */
    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    /**
     * Handles event for triggering computer move in game
     * @param event event for triggering computer move in game
     */
    @Async
    @EventListener
    public void listen(GameMoveEvent event) throws NotFoundException, UnavailableItemException {
        log.info("Game move event: {}", event);
        if (event.getGameData().getGame().getStatus() == GameStatus.FINISHED) {
            return;
        }
        GameActionDTO gameActionDTO = gameService.createMoveComputer(event.getGameData().getGame().getId());
        WSMessageDTO messageMove = WSMessageDTO.builder()
                .type(WSMessageType.MOVE)
                .data(gameActionMapper.gameActionDTOToWSDTO(gameActionDTO))
                .build();
        log.info("computer move " + messageMove.toString());
        messagingTemplate.convertAndSend(GameWSController.GAME_UPDATE_PATH + gameActionDTO.getGameId(), messageMove);
        GameDataWSDTO gameData = gameService.moveComputer(gameActionDTO);
        WSMessageDTO messageGame = WSMessageDTO.builder()
                .type(WSMessageType.GAME_UPDATE)
                .data(gameData)
                .build();
        log.info("computer game " + messageGame.toString());
        messagingTemplate.convertAndSend(GameWSController.GAME_UPDATE_PATH + gameActionDTO.getGameId(), messageGame);
    }
}

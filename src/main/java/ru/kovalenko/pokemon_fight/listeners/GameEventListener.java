package ru.kovalenko.pokemon_fight.listeners;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.controllers.GameWSController;
import ru.kovalenko.pokemon_fight.events.GameMoveEvent;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.exceptions.UnavailableItemException;
import ru.kovalenko.pokemon_fight.mappers.GameActionMapperImpl;
import ru.kovalenko.pokemon_fight.model.*;
import ru.kovalenko.pokemon_fight.services.GameServiceImpl;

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
    private GameWSController gameWSController;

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
        gameWSController.sendMessage(event.getGameData().getGame().getId(), WSMessageType.MOVE, gameActionMapper.gameActionDTOToWSDTO(gameActionDTO), "move computer ");
        gameWSController.sendMessage(event.getGameData().getGame().getId(), WSMessageType.GAME_UPDATE, gameService.moveComputer(gameActionDTO), "game computer ");
    }
}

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
import ru.kovalenko.pokemon_fight.mappers.GameActionMapper;
import ru.kovalenko.pokemon_fight.model.*;
import ru.kovalenko.pokemon_fight.services.GameService;;

@Slf4j
@Component
@RequiredArgsConstructor
public class GameEventListener {

    private final GameService gameService;
    private final GameActionMapper gameActionMapper;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Async
    @EventListener
    public void listen(GameMoveEvent event) {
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

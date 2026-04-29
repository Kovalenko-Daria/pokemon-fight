package ru.kovalenko.pokemon_fight.listeners;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.controllers.GameWSController;
import ru.kovalenko.pokemon_fight.events.GameMoveEvent;
import ru.kovalenko.pokemon_fight.model.GameDataDTO;
import ru.kovalenko.pokemon_fight.services.GameService;;

@Component
@RequiredArgsConstructor
public class GameEventListener {

    private final GameService gameService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Async
    @EventListener
    public void listen(GameMoveEvent event) {
        GameDataDTO gameData = gameService.moveComputer(event.getGameData().getGame().getId());
        messagingTemplate.convertAndSend(GameWSController.GAME_UPDATE_PATH + event.getGameData().getGame().getId(), gameData);
    }
}

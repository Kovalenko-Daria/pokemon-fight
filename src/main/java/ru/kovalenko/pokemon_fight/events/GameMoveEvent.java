package ru.kovalenko.pokemon_fight.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import ru.kovalenko.pokemon_fight.listeners.GameEventListener;
import ru.kovalenko.pokemon_fight.model.GameDataWSDTO;
import ru.kovalenko.pokemon_fight.services.GameServiceImpl;

/**
 * Event to trigger computer move in game
 * @author da.d.kovalenko
 * @see GameServiceImpl
 * @see GameEventListener
 */

@Data
@AllArgsConstructor
public class GameMoveEvent {
    private GameDataWSDTO gameData;
}

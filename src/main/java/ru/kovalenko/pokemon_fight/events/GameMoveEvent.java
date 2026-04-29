package ru.kovalenko.pokemon_fight.events;

import lombok.Getter;
import ru.kovalenko.pokemon_fight.model.GameDataDTO;

@Getter
public class GameMoveEvent {
    private GameDataDTO gameData;
}

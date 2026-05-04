package ru.kovalenko.pokemon_fight.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import ru.kovalenko.pokemon_fight.model.GameDataWSDTO;

@Data
@AllArgsConstructor
public class GameMoveEvent {
    private GameDataWSDTO gameData;
}

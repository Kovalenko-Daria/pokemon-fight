package ru.kovalenko.pokemon_fight.model;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Data
@Getter
@Setter
public class GameDTO {
    private UUID id;

    private GameStatus status;

    private GameType type;

    private PlayerDTO winnerPlayerDTO;
}

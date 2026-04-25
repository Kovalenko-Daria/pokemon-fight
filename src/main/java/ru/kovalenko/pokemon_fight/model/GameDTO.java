package ru.kovalenko.pokemon_fight.model;

import lombok.Data;

import java.util.UUID;

@Data
public class GameDTO {
    private UUID id;

    private GameStatus status;

    private GameType type;

    private PlayerDTO winnerPlayerDTO;
}

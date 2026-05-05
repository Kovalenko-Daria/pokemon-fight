package ru.kovalenko.pokemon_fight.model;

import lombok.*;

import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GameDTO {
    private UUID id;

    private GameStatus status;

    private GameType type;

    private PlayerDTO winnerPlayerDTO;
}

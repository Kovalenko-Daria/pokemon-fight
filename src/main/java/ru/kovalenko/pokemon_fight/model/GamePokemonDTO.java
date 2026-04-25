package ru.kovalenko.pokemon_fight.model;

import lombok.Data;

import java.util.UUID;

@Data
public class GamePokemonDTO {
    private UUID id;

    private GameDTO gameDTO;

    private PlayerPokemonDTO playerPokemonDTO;

    private Integer hp;
}

package ru.kovalenko.pokemon_fight.model;

import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Data
@Builder
public class GamePokemonDTO {
    private UUID id;

    private GameDTO game;

    private PlayerPokemonDTO playerPokemon;

    private Integer hp;
}

package ru.kovalenko.pokemon_fight.model;

import lombok.Data;
import ru.kovalenko.pokemon_fight.entities.BuyTransaction;

import java.util.UUID;

@Data
public class PlayerPokemonDTO {
    private UUID id;

    private String name;

    private PlayerDTO playerDTO;

    private PokemonDTO pokemon;

    private PokemonLevelDTO pokemon_level;

    private BuyTransaction transaction;
}

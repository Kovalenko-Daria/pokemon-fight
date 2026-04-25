package ru.kovalenko.pokemon_fight.model;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class GameActionDTO {
    private UUID id;

    private GameDTO gameDTO;

    private GamePokemonDTO attackPokemon;

    private SkillDTO attackSkillDTO;

    private GamePokemonDTO defensePokemon;

    private LocalDateTime time;
}

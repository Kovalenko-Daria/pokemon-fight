package ru.kovalenko.pokemon_fight.model;

import lombok.Data;

import java.util.Set;
import java.util.UUID;

@Data
public class PokemonDTO {
    private UUID id;

    private PokemonType pokemonType;

    private Integer price;

    private Set<SkillDTO> defaultSkillDTOs;
}

package ru.kovalenko.pokemon_fight.model;

import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;
import java.util.UUID;

@Data
@Getter
@Setter
public class PokemonDTO {
    private UUID id;

    private PokemonType pokemonType;

    private Integer price;

    private String imageName;

    private Set<SkillDTO> defaultSkillDTOs;
}

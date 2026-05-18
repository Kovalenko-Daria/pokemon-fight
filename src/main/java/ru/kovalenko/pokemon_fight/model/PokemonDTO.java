package ru.kovalenko.pokemon_fight.model;

import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;
import java.util.UUID;

@Data
@Builder
public class PokemonDTO {
    private UUID id;

    private PokemonType pokemonType;

    private Integer price;

    private String imageName;

    private Boolean available;

    private Set<SkillDTO> defaultSkillDTOs;
}

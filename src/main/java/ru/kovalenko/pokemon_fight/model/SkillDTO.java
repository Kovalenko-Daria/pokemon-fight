package ru.kovalenko.pokemon_fight.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Data
@Builder
public class SkillDTO {

    @NotNull
    @NotBlank
    private UUID id;

    private String name;
    private Integer heal;
    private Integer harm;
    private Integer price;
    private Integer cooldown;
    private String imageName;


    private Set<PokemonDTO> pokemons;
}

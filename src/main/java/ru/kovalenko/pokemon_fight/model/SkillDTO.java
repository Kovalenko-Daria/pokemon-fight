package ru.kovalenko.pokemon_fight.model;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
public class SkillDTO {

    private UUID id;

    private String name;
    private Integer heal;
    private Integer harm;
    private Integer price;


    private Set<PokemonDTO> pokemons;
}

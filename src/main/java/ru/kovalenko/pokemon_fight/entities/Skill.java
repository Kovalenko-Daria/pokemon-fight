package ru.kovalenko.pokemon_fight.entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Skill {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String name;
    private Integer heal;
    private Integer harm;
    private Integer price;
    private String imageName;
    private Integer cooldown;

    @ManyToMany(mappedBy = "defaultSkills")
    private Set<Pokemon> pokemons = new HashSet<>();
}

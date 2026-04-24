package ru.kovalenko.pokemon_fight.entities;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
public class GamePokemon {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "game_id")
    private Game game;

    @ManyToOne
    @JoinColumn(name = "player_pokemon_id")
    private PlayerPokemon playerPokemon;

    private Integer hp;
}

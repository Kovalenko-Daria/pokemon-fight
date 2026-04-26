package ru.kovalenko.pokemon_fight.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Getter
@Setter
public class PlayerPokemon {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String name;

    @ManyToOne
    @JoinColumn(name = "player_id")
    private Player player;

    @ManyToOne
    @JoinColumn(name = "pokemon_id")
    private Pokemon pokemon;

    @ManyToOne
    @JoinColumn(name = "pokemon_level_id")
    private PokemonLevel pokemon_level;

    @OneToOne
    @JoinColumn(name = "transaction_id")
    private BuyTransaction transaction;
}

package ru.kovalenko.pokemon_fight.entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PlayerPokemon {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String name;

    private Integer winAmt;

    private Boolean storyFlg;

    @ManyToOne
    @JoinColumn(name = "player_id")
    private Player player;

    @ManyToOne
    @JoinColumn(name = "pokemon_id")
    private Pokemon pokemon;

    @ManyToOne
    @JoinColumn(name = "pokemon_level_id")
    private PokemonLevel pokemonLevel;

    @OneToOne
    @JoinColumn(name = "pokemon_transaction_id")
    private PokemonTransaction transaction;

    public boolean getAva() {
        return false;
    }
}

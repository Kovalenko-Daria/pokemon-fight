package ru.kovalenko.pokemon_fight.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Getter
@Setter
public class Player {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private String nickname;
    private Integer score;
    private Integer coin_amt;

    @ManyToOne
    @JoinColumn(name = "player_level_id")
    private PlayerLevel playerLevel;

    @OneToMany(mappedBy = "player", cascade = CascadeType.ALL)
    private Set<PlayerPokemon> playerPokemons = new HashSet<>();

    @OneToMany(mappedBy = "winnerPlayer", cascade = CascadeType.ALL)
    private Set<Game> winGames = new HashSet<>();

}

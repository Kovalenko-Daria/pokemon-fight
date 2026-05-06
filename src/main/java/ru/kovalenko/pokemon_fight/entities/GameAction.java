package ru.kovalenko.pokemon_fight.entities;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Builder
public class GameAction {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "game_id")
    private Game game;

    @ManyToOne
    @JoinColumn(name = "attack_game_pokemon_id")
    private GamePokemon attackPokemon;

    @ManyToOne
    @JoinColumn(name = "attack_skill_id")
    private Skill attackSkill;

    @ManyToOne
    @JoinColumn(name = "defense_game_pokemon_id")
    private GamePokemon defensePokemon;

    @CreationTimestamp
    private LocalDateTime time;
}

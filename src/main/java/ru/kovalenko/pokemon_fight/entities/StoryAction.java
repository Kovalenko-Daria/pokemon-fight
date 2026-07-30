package ru.kovalenko.pokemon_fight.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StoryAction {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "story_level_progress_id")
    private StoryLevelProgress storyLevelProgress;

    @ManyToOne
    @JoinColumn(name = "attack_player_pokemon_id")
    private PlayerPokemon attackPlayerPokemon;

    @ManyToOne
    @JoinColumn(name = "attack_skill_id")
    private Skill attackSkill;

    @ManyToOne
    @JoinColumn(name = "defense_player_pokemon_id")
    private PlayerPokemon defensePlayerPokemon;

    @CreationTimestamp
    private LocalDateTime time;
}

package ru.kovalenko.pokemon_fight.entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Player {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private String nickname;
    private Integer score;
    private Integer coinAmt;

    @ManyToOne
    @JoinColumn(name = "player_level_id")
    private PlayerLevel playerLevel;

}

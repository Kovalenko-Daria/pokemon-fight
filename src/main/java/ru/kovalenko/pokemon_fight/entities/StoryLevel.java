package ru.kovalenko.pokemon_fight.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.List;
import java.util.UUID;

@Entity
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StoryLevel {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private String storyLevelName;
    private String hashSum;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(columnDefinition = "UUID[]")
    private List<UUID> storyPokemonList;
}

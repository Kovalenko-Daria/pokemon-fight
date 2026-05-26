package ru.kovalenko.pokemon_fight.entities;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcType;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;
import org.hibernate.type.SqlTypes;
import ru.kovalenko.pokemon_fight.model.StoryLevelPokemonDTO;
import ru.kovalenko.pokemon_fight.model.StoryLevelStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
public class StoryLevelProgress {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private String levelName;

    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "status", columnDefinition = "storylevelstatus")
    private StoryLevelStatus status;

    @ManyToOne
    @JoinColumn(name = "story_progress_id")
    private StoryProgress storyProgress;

    @JdbcTypeCode(SqlTypes.JSON)
    private List<StoryLevelPokemonDTO> storyLevelPokemonList = new ArrayList<>();
}

package ru.kovalenko.pokemon_fight.entities;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcType;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;
import org.hibernate.type.SqlTypes;
import ru.kovalenko.pokemon_fight.model.StoryLevelPokemonDTO;
import ru.kovalenko.pokemon_fight.model.StoryLevelProgressStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Getter
@Setter
@Builder
public class StoryLevelProgress {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "status", columnDefinition = "storylevelstatus")
    private StoryLevelProgressStatus status;

    @ManyToOne
    @JoinColumn(name = "story_progress_id")
    private StoryProgress storyProgress;

    @ManyToOne
    @JoinColumn(name = "story_level_id")
    private StoryLevel storyLevel;

    @JdbcTypeCode(SqlTypes.JSON)
    private List<StoryLevelPokemonDTO> storyLevelPokemonList = new ArrayList<>();
}

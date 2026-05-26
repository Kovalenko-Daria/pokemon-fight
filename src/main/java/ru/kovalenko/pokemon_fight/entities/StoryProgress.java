package ru.kovalenko.pokemon_fight.entities;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcType;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;
import org.hibernate.type.SqlTypes;
import ru.kovalenko.pokemon_fight.model.StoryProgressStatus;

import java.util.List;
import java.util.UUID;

@Entity
@Builder
@Getter
@Setter
public class StoryProgress {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "status", columnDefinition = "storystatus")
    private StoryProgressStatus status;

    @ManyToOne
    @JoinColumn(name = "player_id")
    private Player player;

    @ManyToOne
    @JoinColumn(name = "story_id")
    private Story story;

    @ManyToOne
    @JoinColumn(name = "next_story_level_id")
    private StoryLevel nextStoryLevel;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(columnDefinition = "UUID[]")
    private List<UUID> playerPokemonList;
}

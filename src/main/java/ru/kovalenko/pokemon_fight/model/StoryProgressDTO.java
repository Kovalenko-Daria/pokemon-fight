package ru.kovalenko.pokemon_fight.model;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;
import ru.kovalenko.pokemon_fight.entities.Player;

import java.util.UUID;

@Data
@Builder
public class StoryProgressDTO {
    private UUID id;
    private String viewStoryName;
    private StoryProgressStatus status;
    private StoryLevelProgressDTO storyLevelProgress;
}

package ru.kovalenko.pokemon_fight.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.JdbcType;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;
import org.hibernate.type.SqlTypes;
import ru.kovalenko.pokemon_fight.entities.StoryProgress;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
public class StoryLevelProgressDTO {
    private UUID storyProgressId;
    private UUID storyLevelProgressId;
    private String levelName;
    private StoryLevelStatus status;
    private List<StoryLevelPokemonDTO> storyLevelPokemonList;
}

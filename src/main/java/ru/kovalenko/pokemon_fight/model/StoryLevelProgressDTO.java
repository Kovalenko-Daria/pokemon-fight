package ru.kovalenko.pokemon_fight.model;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
@Builder
public class StoryLevelProgressDTO {
    private UUID storyProgressId;
    private UUID storyLevelProgressId;
    private String levelName;
    private Integer levelVersion;
    private StoryLevelProgressStatus status;
    private List<StoryLevelPokemonDTO> storyLevelPokemonList;
}

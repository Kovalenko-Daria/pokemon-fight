package ru.kovalenko.pokemon_fight.model;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
@Builder
public class StoryLevelDTO {
    private String viewStoryLevelName;
    private String storyLevelLocation;
    private Integer storyLevelCoin;
    private Integer storyLevelScore;
    private List<LevelCharacterDTO> storyLevelCharacters;
    private UUID storyLevelProgressId;

}

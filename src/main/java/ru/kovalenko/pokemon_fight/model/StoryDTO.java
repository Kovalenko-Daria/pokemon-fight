package ru.kovalenko.pokemon_fight.model;

import jakarta.persistence.Entity;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;

import java.util.UUID;

@Data
@Builder
public class StoryDTO {
    private UUID id;
    private String storyName;
    private String viewStoryName;
    private String storyDescription;
    private String storyStart;
    private String storyFinish;
    private Integer version;
}

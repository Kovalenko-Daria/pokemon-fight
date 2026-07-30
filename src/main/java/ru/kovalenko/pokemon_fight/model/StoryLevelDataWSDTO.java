package ru.kovalenko.pokemon_fight.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StoryLevelDataWSDTO extends WSDTO {
    private StoryLevelProgressDTO storyLevelProgress;
}

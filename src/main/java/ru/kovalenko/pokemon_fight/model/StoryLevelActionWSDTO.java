package ru.kovalenko.pokemon_fight.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StoryLevelActionWSDTO extends WSDTO {

    private UUID attackPlayerPokemonId;

    private SkillDTO attackSkill;

    private UUID defensePlayerPokemonId;
}

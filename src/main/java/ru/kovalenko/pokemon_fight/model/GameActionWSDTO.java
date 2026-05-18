package ru.kovalenko.pokemon_fight.model;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.kovalenko.pokemon_fight.entities.GamePokemon;

import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GameActionWSDTO extends WSDTO {

    private UUID attackGamePokemonId;

    private UUID attackPlayerPokemonId;

    private SkillDTO attackSkill;

    private UUID defenseGamePokemonId;

    private UUID defensePlayerPokemonId;
}

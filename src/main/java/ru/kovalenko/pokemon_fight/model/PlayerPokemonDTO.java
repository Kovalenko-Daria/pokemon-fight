package ru.kovalenko.pokemon_fight.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.Set;
import java.util.UUID;

@Data
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlayerPokemonDTO {
    @NotNull
    private UUID id;

    @NotNull
    @NotBlank
    private String name;

    private UUID playerId;

    private UUID pokemonId;

    private Integer winAmt;

    private Boolean storyFlg;

    private PokemonType pokemonType;

    private Integer pokemonLevel;

    private Set<SkillDTO> defaultSkills;

    private UUID transactionId;

    private String imageName;
}

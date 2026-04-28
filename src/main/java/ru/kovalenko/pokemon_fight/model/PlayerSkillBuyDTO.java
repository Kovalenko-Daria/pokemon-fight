package ru.kovalenko.pokemon_fight.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class PlayerSkillBuyDTO {

    @NotBlank
    @NotNull
    private UUID playerId;

    @NotBlank
    @NotNull
    private UUID skillId;
}

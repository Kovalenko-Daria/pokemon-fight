package ru.kovalenko.pokemon_fight.model;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import ru.kovalenko.pokemon_fight.entities.BuyTransaction;

import java.util.UUID;

@Data
@Getter
@Setter
public class PlayerSkillDTO {

    private UUID id;

    private String playerId;

    private SkillDTO skill;

    private BuyTransaction transaction;

    private SkillStatus status;
}

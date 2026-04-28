package ru.kovalenko.pokemon_fight.model;

import lombok.Data;
import ru.kovalenko.pokemon_fight.entities.Transaction;

import java.util.UUID;

@Data
public class PlayerSkillDTO {

    private UUID id;

    private String playerId;

    private SkillDTO skill;

    private SkillStatus status;

    private UUID buyTransactionId;

    private UUID returnTransactionId;
}

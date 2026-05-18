package ru.kovalenko.pokemon_fight.model;

import lombok.Builder;
import lombok.Data;
import ru.kovalenko.pokemon_fight.entities.Transaction;

import java.util.UUID;

@Data
@Builder
public class PlayerSkillDTO {

    private UUID id;

    private UUID playerId;

    private SkillDTO skill;

    private SkillStatus status;

    private UUID buyTransactionId;

    private UUID buySkillTransactionId;

    private UUID returnTransactionId;

    private UUID returnSkillTransactionId;
}

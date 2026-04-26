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

    private PlayerDTO player_DTO_id;

    private SkillDTO skillDTO;

    private BuyTransaction transaction;

    private SkillStatus status;
}

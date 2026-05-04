package ru.kovalenko.pokemon_fight.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kovalenko.pokemon_fight.entities.PlayerSkill;
import ru.kovalenko.pokemon_fight.model.SkillStatus;

import java.util.List;
import java.util.UUID;

public interface PlayerSkillRepository extends JpaRepository<PlayerSkill, UUID> {
    List<PlayerSkill> findAllByPlayerId(UUID playerId);
    List<PlayerSkill> findAllByPlayerIdAndSkillIdAndStatus(UUID playerId, UUID skillId, SkillStatus skillStatus);
    List<PlayerSkill> findAllByPlayerIdAndStatus(UUID playerId, SkillStatus skillStatus);
}

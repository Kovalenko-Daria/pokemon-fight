package ru.kovalenko.pokemon_fight.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kovalenko.pokemon_fight.entities.PlayerSkill;

import java.util.List;
import java.util.UUID;

public interface PlayerSkillRepository extends JpaRepository<PlayerSkill, UUID> {
    List<PlayerSkill> findAllByPlayerId(UUID playerId);
}

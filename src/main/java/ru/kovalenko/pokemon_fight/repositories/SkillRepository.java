package ru.kovalenko.pokemon_fight.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kovalenko.pokemon_fight.entities.Skill;

import java.util.UUID;

public interface SkillRepository extends JpaRepository<Skill, UUID> {
}

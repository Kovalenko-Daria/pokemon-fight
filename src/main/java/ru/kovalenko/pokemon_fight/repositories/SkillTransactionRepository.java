package ru.kovalenko.pokemon_fight.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kovalenko.pokemon_fight.entities.PokemonTransaction;
import ru.kovalenko.pokemon_fight.entities.SkillTransaction;

import java.util.UUID;

public interface SkillTransactionRepository extends JpaRepository<SkillTransaction, UUID> {
}

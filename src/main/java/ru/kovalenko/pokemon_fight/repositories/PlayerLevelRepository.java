package ru.kovalenko.pokemon_fight.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kovalenko.pokemon_fight.entities.PlayerLevel;

import java.util.UUID;

public interface PlayerLevelRepository extends JpaRepository<PlayerLevel, UUID> {

    public PlayerLevel findByNumber(Integer number);
}

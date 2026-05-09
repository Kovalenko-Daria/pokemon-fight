package ru.kovalenko.pokemon_fight.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kovalenko.pokemon_fight.entities.Player;
import ru.kovalenko.pokemon_fight.entities.PlayerLevel;

import java.util.List;
import java.util.UUID;

public interface PlayerLevelRepository extends JpaRepository<PlayerLevel, UUID> {

    PlayerLevel findByNumber(Integer number);

    PlayerLevel findFirstByStartScoreLessThanEqualOrderByNumberDesc(Integer score);
}

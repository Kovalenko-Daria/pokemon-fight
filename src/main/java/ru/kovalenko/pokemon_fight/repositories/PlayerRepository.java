package ru.kovalenko.pokemon_fight.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kovalenko.pokemon_fight.entities.Player;

import java.util.UUID;

public interface PlayerRepository extends JpaRepository<Player, UUID> {

    Player findByNickname(String nickname);
}

package ru.kovalenko.pokemon_fight.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kovalenko.pokemon_fight.entities.PokemonLevel;

import java.util.UUID;

public interface  PokemonLevelRepository extends JpaRepository<PokemonLevel, UUID> {

    PokemonLevel findByNumber(Integer number);
    PokemonLevel findFirstByStartWinAmtLessThanEqualOrderByNumberDesc(Integer winAmt);
}

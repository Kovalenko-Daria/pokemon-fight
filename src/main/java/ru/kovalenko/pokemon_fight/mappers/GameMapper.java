package ru.kovalenko.pokemon_fight.mappers;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;
import ru.kovalenko.pokemon_fight.entities.Game;
import ru.kovalenko.pokemon_fight.model.GameDTO;
import ru.kovalenko.pokemon_fight.model.GameStatus;
import ru.kovalenko.pokemon_fight.model.GameType;

import java.util.UUID;

public interface GameMapper {

    Game gameDTOToGame(GameDTO gameDTO);

    GameDTO gameToGameDTO (Game game);
}

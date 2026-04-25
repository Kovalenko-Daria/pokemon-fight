package ru.kovalenko.pokemon_fight.mappers;

import ru.kovalenko.pokemon_fight.entities.Player;
import ru.kovalenko.pokemon_fight.model.PlayerDTO;

public interface PlayerMapper {

    Player playerDTOToPlayer(PlayerDTO playerDTO);
    PlayerDTO playerToPlayerDTO(Player player);

}

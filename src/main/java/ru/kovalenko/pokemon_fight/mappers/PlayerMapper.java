package ru.kovalenko.pokemon_fight.mappers;

import ru.kovalenko.pokemon_fight.entities.Player;
import ru.kovalenko.pokemon_fight.model.PlayerDTO;
import ru.kovalenko.pokemon_fight.model.PlayerTopDTO;

public interface PlayerMapper {

    Player playerDTOToPlayer(PlayerDTO playerDTO);
    PlayerDTO playerToPlayerDTO(Player player);
    PlayerTopDTO playerToPlayerTopDTO(Player player);

}

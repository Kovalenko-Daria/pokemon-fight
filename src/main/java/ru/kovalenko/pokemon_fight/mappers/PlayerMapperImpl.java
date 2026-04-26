package ru.kovalenko.pokemon_fight.mappers;

import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.Player;
import ru.kovalenko.pokemon_fight.model.PlayerDTO;

@Component
public class PlayerMapperImpl implements PlayerMapper {

    @Override
    public Player playerDTOToPlayer(PlayerDTO playerDTO) {
        if (playerDTO == null) {
            return null;
        }
        Player player = new Player();
        player.setId(playerDTO.getId());
        player.setNickname(playerDTO.getNickname());
        player.setScore(playerDTO.getScore());
        player.setCoin_amt(playerDTO.getCoin_amt());
        return player;
    }

    @Override
    public PlayerDTO playerToPlayerDTO(Player player) {
        if (player == null) {
            return null;
        }
        PlayerDTO playerDTO = new PlayerDTO();
        playerDTO.setId(player.getId());
        playerDTO.setNickname(player.getNickname());
        playerDTO.setScore(player.getScore());
        playerDTO.setCoin_amt(player.getCoin_amt());
        return playerDTO;
    }
}

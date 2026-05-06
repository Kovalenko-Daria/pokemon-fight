package ru.kovalenko.pokemon_fight.mappers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.Player;
import ru.kovalenko.pokemon_fight.model.PlayerDTO;
import ru.kovalenko.pokemon_fight.model.PlayerTopDTO;
import ru.kovalenko.pokemon_fight.repositories.PlayerLevelRepository;

@Component
@RequiredArgsConstructor
public class PlayerMapperImpl implements PlayerMapper {

    private final PlayerLevelRepository playerLevelRepository;

    @Override
    public Player playerDTOToPlayer(PlayerDTO playerDTO) {
        if (playerDTO == null) {
            return null;
        }
        return Player.builder()
                .id(playerDTO.getId())
                .nickname(playerDTO.getNickname())
                .score(playerDTO.getScore())
                .coinAmt(playerDTO.getCoinAmt())
                .playerLevel(playerLevelRepository.findByNumber(playerDTO.getPlayerLevel()))
                .build();
    }

    @Override
    public PlayerDTO playerToPlayerDTO(Player player) {
        if (player == null) {
            return null;
        }
        return PlayerDTO.builder()
                .id(player.getId())
                .nickname(player.getNickname())
                .score(player.getScore())
                .coinAmt(player.getCoinAmt())
                .playerLevel(player.getPlayerLevel().getNumber())
                .build();
    }

    @Override
    public PlayerTopDTO playerToPlayerTopDTO(Player player) {
        return PlayerTopDTO.builder()
                .playerLevel(player.getPlayerLevel().getNumber())
                .nickname(player.getNickname())
                .score(player.getScore())
                .build();
    }
}

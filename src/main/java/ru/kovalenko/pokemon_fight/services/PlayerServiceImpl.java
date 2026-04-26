package ru.kovalenko.pokemon_fight.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.kovalenko.pokemon_fight.controllers.InvalidDataException;
import ru.kovalenko.pokemon_fight.entities.Player;
import ru.kovalenko.pokemon_fight.mappers.PlayerLevelMapper;
import ru.kovalenko.pokemon_fight.mappers.PlayerMapper;
import ru.kovalenko.pokemon_fight.mappers.PlayerPokemonMapper;
import ru.kovalenko.pokemon_fight.model.PlayerDTO;
import ru.kovalenko.pokemon_fight.repositories.PlayerLevelRepository;
import ru.kovalenko.pokemon_fight.repositories.PlayerRepository;

import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class PlayerServiceImpl implements PlayerService {

    private final PlayerRepository playerRepository;
    private final PlayerMapper playerMapper;


    private final PlayerLevelRepository playerLevelRepository;
    private final PlayerPokemonMapper playerPokemonMapper;

    @Override
    public Optional<PlayerDTO> getPlayerByNickname(PlayerDTO playerDTO) {
        return Optional.ofNullable(playerMapper.playerToPlayerDTO(playerRepository.findByNickname(playerDTO.getNickname())));
    }

    @Override
    public Optional<PlayerDTO> getPlayerById(UUID playerId) {
        return Optional.ofNullable(playerMapper.playerToPlayerDTO(playerRepository.findById(playerId).orElse(null)));
    }

    @Override
    public PlayerDTO postPlayer(PlayerDTO playerDTO) throws InvalidDataException {
        if (getPlayerByNickname(playerDTO).isPresent()) {
            throw new InvalidDataException();
        }
        Player player = playerMapper.playerDTOToPlayer(playerDTO);
        player.setCoinAmt(100);
        player.setScore(0);
        player.setPlayerLevel(playerLevelRepository.findByNumber(1));
        return playerMapper.playerToPlayerDTO(
                playerRepository.save(player));
    }
}

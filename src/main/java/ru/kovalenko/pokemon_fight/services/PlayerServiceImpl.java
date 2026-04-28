package ru.kovalenko.pokemon_fight.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.kovalenko.pokemon_fight.exceptions.InvalidDataException;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.entities.Player;
import ru.kovalenko.pokemon_fight.mappers.PlayerMapper;
import ru.kovalenko.pokemon_fight.mappers.PlayerPokemonMapper;
import ru.kovalenko.pokemon_fight.mappers.PlayerSkillMapper;
import ru.kovalenko.pokemon_fight.model.PlayerDTO;
import ru.kovalenko.pokemon_fight.model.PlayerPokemonDTO;
import ru.kovalenko.pokemon_fight.model.PlayerSkillDTO;
import ru.kovalenko.pokemon_fight.repositories.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class PlayerServiceImpl implements PlayerService {

    private final PlayerRepository playerRepository;
    private final PlayerMapper playerMapper;
    private final PlayerLevelRepository playerLevelRepository;

    private final PlayerPokemonRepository playerPokemonRepository;
    private final PlayerPokemonMapper playerPokemonMapper;

    private final PlayerSkillRepository playerSkillRepository;
    private final PlayerSkillMapper playerSkillMapper;

    private final ShopService shopService;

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
        if (playerRepository.findByNickname(playerDTO.getNickname()) != null) {
            throw new InvalidDataException();
        }
        Player player = playerMapper.playerDTOToPlayer(playerDTO);
        player.setCoinAmt(START_COIN_AMT);
        player.setScore(START_SCORE);
        player.setPlayerLevel(playerLevelRepository.findByNumber(START_PLAYER_LEVEL));
        Player savedPlayer = playerRepository.save(player);
        shopService.initPokemon(savedPlayer.getId());
        return playerMapper.playerToPlayerDTO(savedPlayer);
    }

    @Override
    public List<PlayerPokemonDTO> getPlayerPokemons(UUID playerId) {
        if (playerRepository.findById(playerId).isEmpty()) {
            throw new NotFoundException();
        }
        return  playerPokemonRepository.findAllByPlayerId(playerId)
                .stream()
                .map(playerPokemonMapper::playerPokemonToPlayerPokemonDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<PlayerSkillDTO> getPlayerSkills(UUID playerId) {
        if (playerRepository.findById(playerId).isEmpty()) {
            throw new NotFoundException();
        }
        return  playerSkillRepository.findAllByPlayerId(playerId)
                .stream()
                .map(playerSkillMapper::playerSkillToPlayerSkillDTO)
                .collect(Collectors.toList());
    }
}

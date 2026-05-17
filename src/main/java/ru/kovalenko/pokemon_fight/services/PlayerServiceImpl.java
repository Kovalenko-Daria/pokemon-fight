package ru.kovalenko.pokemon_fight.services;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import ru.kovalenko.pokemon_fight.entities.PlayerPokemon;
import ru.kovalenko.pokemon_fight.exceptions.InvalidDataException;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.entities.Player;
import ru.kovalenko.pokemon_fight.mappers.GameMapper;
import ru.kovalenko.pokemon_fight.mappers.PlayerMapper;
import ru.kovalenko.pokemon_fight.mappers.PlayerPokemonMapper;
import ru.kovalenko.pokemon_fight.mappers.PlayerSkillMapper;
import ru.kovalenko.pokemon_fight.model.*;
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
    private final GamePokemonRepository gamePokemonRepository;
    private final PlayerPokemonMapper playerPokemonMapper;

    private final PlayerSkillRepository playerSkillRepository;
    private final GameMapper gameMapper;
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
    public PlayerDTO postPlayer(PlayerDTO playerDTO) throws InvalidDataException, NotFoundException {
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
    public List<PlayerPokemonDTO> getPlayerPokemons(UUID playerId) throws NotFoundException {
        if (playerRepository.findById(playerId).isEmpty()) {
            throw new NotFoundException();
        }
        return  playerPokemonRepository.findAllByPlayerId(playerId)
                .stream()
                .map(playerPokemonMapper::playerPokemonToPlayerPokemonDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<PlayerSkillDTO> getPlayerSkills(UUID playerId) throws NotFoundException {
        if (playerRepository.findById(playerId).isEmpty()) {
            throw new NotFoundException();
        }
        return  playerSkillRepository.findAllByPlayerIdAndStatus(playerId, SkillStatus.NEW)
                .stream()
                .map(playerSkillMapper::playerSkillToPlayerSkillDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<PlayerTopDTO> getPlayerTop(Integer limit, Integer offset) {;
        return playerRepository.findAll(buildPageRequest(limit, offset)).getContent()
                .stream()
                .map(playerMapper::playerToPlayerTopDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<PlayerPokemonDTO> changePlayerPokemon(PlayerPokemonDTO playerPokemonDTO) throws NotFoundException {
        PlayerPokemon playerPokemon = playerPokemonRepository.findById(playerPokemonDTO.getId()).orElseThrow(NotFoundException::new);
        playerPokemon.setName(playerPokemonDTO.getName());
        playerPokemonRepository.save(playerPokemon);
        return playerPokemonRepository.findAllByPlayerId(playerPokemon.getPlayer().getId())
                .stream()
                .map(playerPokemonMapper::playerPokemonToPlayerPokemonDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<GameDTO> getPlayerCurrentGames(UUID playerId) throws NotFoundException {
        Player player = playerRepository.findById(playerId).orElseThrow(NotFoundException::new);
        return gamePokemonRepository.findAllByGameStatusInAndPlayerPokemonPlayerId(CURRENT_GAME_STATUS, playerId)
                .stream()
                .map(gamePokemon -> gameMapper.gameToGameDTO(gamePokemon.getGame()))
                .collect(Collectors.toList());
    }

    public PageRequest buildPageRequest(Integer limit, Integer offset) {
        int queryLimit = DEFAULT_LIMIT;
        int queryOffset = DEFAULT_OFFSET;
        if (limit != null && limit > 0) {
            queryLimit = limit;
        }
        if (offset != null && offset > 0) {
            queryOffset = offset;
        }

        Sort sort = Sort.by(Sort.Order.desc("score"), Sort.Order.asc("nickname"));
        return PageRequest.of(queryOffset, queryLimit, sort);
    }
}

package ru.kovalenko.pokemon_fight.services;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import ru.kovalenko.pokemon_fight.entities.PlayerPokemon;
import ru.kovalenko.pokemon_fight.entities.StoryProgress;
import ru.kovalenko.pokemon_fight.exceptions.InvalidDataException;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.entities.Player;
import ru.kovalenko.pokemon_fight.exceptions.UnavailableItemException;
import ru.kovalenko.pokemon_fight.mappers.*;
import ru.kovalenko.pokemon_fight.model.*;
import ru.kovalenko.pokemon_fight.repositories.*;
import ru.kovalenko.pokemon_fight.utils.PlayerPokemonRepositoryUtil;
import ru.kovalenko.pokemon_fight.utils.PlayerRepositoryUtil;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service with business logic of the player.
 *
 * @author da.d.kovalenko
 */
@RequiredArgsConstructor
@Service
public class PlayerService {

    /**
     * Const for player start coin amount after registration.
     */
    public static final Integer START_COIN_AMT = 1000;
    /**
     * Const for player start score after registration.
     */
    public static final Integer START_SCORE = 0;
    /**
     * Const for player start level after registration.
     */
    public static final Integer START_PLAYER_LEVEL = 1;
    /**
     * Const for limit in returning player top.
     */
    public static final Integer DEFAULT_LIMIT = 10;
    /**
     * Const for offset in returning player top.
     */
    public static final Integer DEFAULT_OFFSET = 0;
    /**
     * Const for statuses in which game is active.
     */
    public static final List<GameStatus> CURRENT_GAME_STATUS = List.of(GameStatus.NEW, GameStatus.IN_PROGRESS);

    /**
     * Const for statuses in which story is active.
     */
    public static final List<StoryProgressStatus> CURRENT_STORY_STATUS = List.of(StoryProgressStatus.NEW, StoryProgressStatus.IN_PROGRESS);

    private final PlayerRepository playerRepository;
    private final PlayerRepositoryUtil playerRepositoryUtil;
    private final PlayerMapper playerMapper;
    private final PlayerLevelRepository playerLevelRepository;

    private final GamePlayerRepository gamePlayerRepository;

    private final PlayerPokemonRepository playerPokemonRepository;
    private final PlayerPokemonRepositoryUtil playerPokemonRepositoryUtil;
    private final PlayerPokemonMapper playerPokemonMapper;

    private final PlayerSkillRepository playerSkillRepository;
    private final GameMapper gameMapper;
    private final PlayerSkillMapper playerSkillMapper;

    private final StoryProgressRepository storyProgressRepository;
    private final StoryProgressMapper storyProgressMapper;

    private final ShopService shopService;

    /**
     * Handles entering account by nickname.
     *
     * @param playerDTO data including nickname of player
     */
    public Optional<PlayerDTO> getPlayerByNickname(PlayerDTO playerDTO) {
        return Optional.ofNullable(playerMapper.playerToPlayerDTO(playerRepository.findByNickname(playerDTO.getNickname())));
    }

    /**
     * Handles returning info about player.
     *
     * @param playerId identifier of the player
     */
    public Optional<PlayerDTO> getPlayerById(UUID playerId) {
        return Optional.ofNullable(playerMapper.playerToPlayerDTO(playerRepository.findById(playerId).orElse(null)));
    }

    /**
     * Handles registering account by nickname.
     *
     * @param playerDTO data including nickname of player
     */
    public PlayerDTO postPlayer(PlayerDTO playerDTO) throws InvalidDataException, NotFoundException, UnavailableItemException {
        if (playerRepository.findByNickname(playerDTO.getNickname()) != null) {
            throw new InvalidDataException();
        }
        Player player = Player.builder()
                .nickname(playerDTO.getNickname())
                .coinAmt(START_COIN_AMT)
                .score(START_SCORE)
                .playerLevel(playerLevelRepository.findByNumber(START_PLAYER_LEVEL))
                .build();
        Player savedPlayer = playerRepository.save(player);
        shopService.initPokemon(savedPlayer.getId());
        return playerMapper.playerToPlayerDTO(savedPlayer);
    }

    /**
     * Handles returning list of player pokemons.
     *
     * @param playerId identifier of the player
     */
    public List<PlayerPokemonDTO> getPlayerPokemons(UUID playerId) throws NotFoundException {
        if (playerRepository.findById(playerId).isEmpty()) {
            throw new NotFoundException();
        }
        return playerPokemonRepository.findAllByPlayerId(playerId)
                .stream()
                .map(playerPokemonMapper::playerPokemonToPlayerPokemonDTO)
                .toList();
    }

    /**
     * Handles returning list of player skills.
     *
     * @param playerId identifier of the player
     */
    public List<PlayerSkillDTO> getPlayerSkills(UUID playerId) throws NotFoundException {
        if (playerRepository.findById(playerId).isEmpty()) {
            throw new NotFoundException();
        }
        return playerSkillRepository.findAllByPlayerIdAndStatus(playerId, SkillStatus.NEW)
                .stream()
                .map(playerSkillMapper::playerSkillToPlayerSkillDTO)
                .toList();
    }

    /**
     * Handles returning list of top players.
     *
     * @param limit  amount of players in the list
     * @param offset amount of the players which are skipped
     */
    public List<PlayerTopDTO> getPlayerTop(Integer limit, Integer offset) {
        ;
        return playerRepository.findAll(buildPageRequest(limit, offset)).getContent()
                .stream()
                .map(playerMapper::playerToPlayerTopDTO)
                .collect(Collectors.toList());
    }

    /**
     * Handles changing name of player pokemon.
     *
     * @param playerPokemonDTO data including new name of player pokemon
     */
    public List<PlayerPokemonDTO> changePlayerPokemon(PlayerPokemonDTO playerPokemonDTO) throws NotFoundException {
        PlayerPokemon playerPokemon = playerPokemonRepositoryUtil.getPlayerPokemonByPlayerPokemonId(playerPokemonDTO.getId());
        playerPokemon.setName(playerPokemonDTO.getName());
        playerPokemonRepository.save(playerPokemon);
        return playerPokemonRepository.findAllByPlayerId(playerPokemon.getPlayer().getId())
                .stream()
                .map(playerPokemonMapper::playerPokemonToPlayerPokemonDTO)
                .collect(Collectors.toList());
    }

    /**
     * Handles returning list of player active games.
     *
     * @param playerId identifier of the player
     */
    public List<GameDTO> getPlayerCurrentGames(UUID playerId) throws NotFoundException {
        playerRepositoryUtil.getPlayerByPlayerId(playerId);
        return gamePlayerRepository.findAllByPlayerId(playerId)
                .stream()
                .filter(gamePlayer -> CURRENT_GAME_STATUS.contains(gamePlayer.getGame().getStatus()))
                .map(gamePlayer -> gameMapper.gameToGameDTO(gamePlayer.getGame()))
                .toList();
    }

    /**
     * Handles returning list of player active stories.
     *
     * @param playerId identifier of the player
     */
    public List<StoryProgressDTO> getPlayerCurrentStories(UUID playerId) throws NotFoundException {
        playerRepositoryUtil.getPlayerByPlayerId(playerId);
        return storyProgressRepository.findAllByPlayerId(playerId)
                .stream()
                .filter(storyProgress -> CURRENT_STORY_STATUS.contains(storyProgress.getStatus()))
                .map(storyProgressMapper::storyProgressToStoryProgressDTO)
                .toList();
    }

    /**
     * Helps to build request for pageable object.
     *
     * @param limit  amount of players in the list
     * @param offset amount of the players which are skipped
     */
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

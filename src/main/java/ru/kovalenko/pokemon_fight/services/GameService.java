package ru.kovalenko.pokemon_fight.services;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import ru.kovalenko.pokemon_fight.entities.*;
import ru.kovalenko.pokemon_fight.events.GameMoveEvent;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.exceptions.UnavailableItemException;
import ru.kovalenko.pokemon_fight.mappers.*;
import ru.kovalenko.pokemon_fight.model.*;
import ru.kovalenko.pokemon_fight.repositories.*;
import ru.kovalenko.pokemon_fight.utils.*;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.UUID;
/**
 * Service with business logic of the game.
 *
 * @author da.d.kovalenko
 */
@Service
@RequiredArgsConstructor
public class GameService {
    /**
     * Const for pokemon start hp in new game.
     */
    public static final Integer GAME_POKEMON_HP = 1000;
    /**
     * Const for score upgrade after victory.
     */
    public static final Integer SCORE_WIN = 100;
    /**
     * Const for coin upgrade after victory.
     */
    public static final Integer COIN_WIN = 1000;
    /**
     * Const for game start status.
     */
    public static final GameStatus NEW_GAME_STATUS=GameStatus.NEW;
    /**
     * Const for computer (bot) player nickname.
     */
    public static final String COMPUTER_NICKNAME = "computer";

    private final GameRepository gameRepository;
    private final GameRepositoryUtil gameRepositoryUtil;
    private final GamePokemonRepository gamePokemonRepository;
    private final GamePokemonRepositoryUtil gamePokemonRepositoryUtil;
    private final PlayerPokemonRepository playerPokemonRepository;
    private final PlayerPokemonRepositoryUtil playerPokemonRepositoryUtil;
    private final PlayerSkillRepository playerSkillRepository;
    private final PlayerRepository playerRepository;
    private final PlayerLevelRepository playerLevelRepository;
    private final PokemonLevelRepository pokemonLevelRepository;
    private final SkillRepository skillRepository;
    private final SkillRepositoryUtil skillRepositoryUtil;
    private final GameMapper gameMapper;
    private final GamePokemonMapper gamePokemonMapper;
    private final GameActionRepository gameActionRepository;
    private final GameActionUtil gameActionMapper;
    private final ApplicationEventPublisher publisher;
    private final ObjectMapper mapper;


    /**
     * Handles starting of the game.
     * @param startGameDTO data necessary to start new game
     */
    @Transactional
    public GameDTO startGame(StartGameDTO startGameDTO) throws NotFoundException {
        Game newGame = Game.builder()
                .type(startGameDTO.getGameType())
                .status(NEW_GAME_STATUS)
                .build();
        gameRepository.save(newGame);
        PlayerPokemon playerPokemon = playerPokemonRepositoryUtil.getPlayerPokemonByPlayerPokemonId(startGameDTO.getPlayerPokemonId());
        GamePokemon newGamePokemon = GamePokemon.builder()
                .game(newGame)
                .playerPokemon(playerPokemon)
                .hp(GAME_POKEMON_HP * playerPokemon.getPokemonLevel().getNumber())
                .build();
        gamePokemonRepository.save(newGamePokemon);
        if (startGameDTO.getGameType() == GameType.COMPUTER) {
            addComputerPokemon(newGame);
        }
        return gameMapper.gameToGameDTO(newGame);
    }

    /**
     * Handles returning info about the game.
     * @param gameId identifier of the game
     */
    public GameDataWSDTO getGameData(UUID gameId) throws NotFoundException {
        Game game = gameRepositoryUtil.getGameByGameId(gameId);
        List<GamePokemon> gamePokemons = gamePokemonRepository.findAllByGameIdWithSkills(gameId);
        return GameDataWSDTO.builder()
                .game(gameMapper.gameToGameDTO(game))
                .gamePokemons(gamePokemons.stream()
                        .map(gamePokemonMapper::gamePokemonToGamePokemonDTO)
                        .toList())
                .build();
    }

    /**
     * Handles creating move of computer in the game.
     * @param gameId identifier of the game
     */
    @Transactional
    public GameActionDTO createMoveComputer(UUID gameId) throws NotFoundException {
        UUID computerId = playerRepository.findByNickname(COMPUTER_NICKNAME).getId();
        GamePokemon computerGamePokemon = gamePokemonRepository.findByGameIdAndPlayerPokemonPlayerId(gameId, computerId);
        GamePokemon playerGamePokemon = gamePokemonRepository.findByGameIdAndPlayerPokemonPlayerIdNot(gameId, computerId);
        return GameActionDTO.builder()
                .gameId(gameId)
                .attackGamePokemonId(computerGamePokemon.getId())
                .attackSkillId(computerGamePokemon.getPlayerPokemon()
                        .getPokemon()
                        .getDefaultSkills()
                        .stream()
                        .findFirst()
                        .orElseThrow(NotFoundException::new)
                        .getId())
                .defenseGamePokemonId(playerGamePokemon.getId())
                .build();
    }

    /**
     * Handles registring move of player in the game.
     * @param playerGameActionDTO data describing move
     */
    @Transactional
    public GameDataWSDTO movePlayer(GameActionDTO playerGameActionDTO) throws NotFoundException, UnavailableItemException {
        useSkill(playerGameActionDTO);
        GameDataWSDTO gameDataWSDTO = getGameData(playerGameActionDTO.getGameId());
        publisher.publishEvent(new GameMoveEvent(gameDataWSDTO));
        return gameDataWSDTO;
    }

    /**
     * Handles registring move of computer in the game.
     * @param playerGameActionDTO data describing move
     */
    @Transactional
    public GameDataWSDTO moveComputer(GameActionDTO playerGameActionDTO) throws NotFoundException, UnavailableItemException {
        useSkill(playerGameActionDTO);
        GameDataWSDTO gameDataWSDTO = getGameData(playerGameActionDTO.getGameId());
        return gameDataWSDTO;
    }

    /**
     * Handles using of the skill in the game move.
     * @param playerGameActionDTO data describing move
     */
    void useSkill(GameActionDTO playerGameActionDTO) throws UnavailableItemException, NotFoundException {
        System.out.println(mapper.writeValueAsString(playerGameActionDTO));
        Skill attackSkill = skillRepositoryUtil.getSkillBySkillId(playerGameActionDTO.getAttackSkillId());
        GamePokemon attackGamePokemon = gamePokemonRepositoryUtil.getGamePokemonByGamePokemonId(playerGameActionDTO.getAttackGamePokemonId());
        PlayerPokemon playerPokemon = attackGamePokemon.getPlayerPokemon();
        Pokemon pokemon = playerPokemon.getPokemon();
        List<Skill> defaultSkills = pokemon.getDefaultSkills()
                .stream()
                .filter(skill -> skill.getId().equals(playerGameActionDTO.getAttackSkillId()))
                .toList();
        if (defaultSkills.isEmpty()) {
            UUID playerId = playerPokemon.getPlayer().getId();
            List<PlayerSkill> availableSkills = playerSkillRepository.findAllByPlayerIdAndSkillIdAndStatus(playerId, playerGameActionDTO.getAttackSkillId(), SkillStatus.NEW);
            if (availableSkills.isEmpty()) {
                throw new UnavailableItemException("Unavailable item chosen");
            }
            PlayerSkill playerSkill = availableSkills.get(0);
            playerSkill.setStatus(SkillStatus.USED);
            playerSkillRepository.save(playerSkill);
        }
        attackGamePokemon.setHp(attackGamePokemon.getHp() + attackSkill.getHeal());
        gamePokemonRepository.save(attackGamePokemon);
        GamePokemon defenseGamePokemon = gamePokemonRepositoryUtil.getGamePokemonByGamePokemonId(playerGameActionDTO.getDefenseGamePokemonId());
        defenseGamePokemon.setHp(Math.max(defenseGamePokemon.getHp() - attackSkill.getHarm(), 0));
        gamePokemonRepository.save(defenseGamePokemon);
        gameActionRepository.save(gameActionMapper.gameActionDTOToGameAction(playerGameActionDTO));
        updateGame(playerGameActionDTO.getGameId());
    }

    /**
     * Handles updating status of the game.
     * @param gameId identifier of the game
     */
    void updateGame(UUID gameId) throws NotFoundException {
        Game game = gameRepository.findById(gameId).orElseThrow(NotFoundException::new);
        List<GamePokemon> gamePokemons = gamePokemonRepository.findAllByGameId(gameId);
        game.setStatus(GameStatus.IN_PROGRESS);
        if (gamePokemons.stream()
                .anyMatch(gamePokemon -> gamePokemon.getHp() == 0)) {
            game.setStatus(GameStatus.FINISHED);
            Player winnerPlayer = gamePokemons.stream().
                    filter(gamePokemon -> gamePokemon.getHp() > 0)
                    .findFirst()
                    .orElseThrow(NotFoundException::new)
                    .getPlayerPokemon()
                    .getPlayer();
            PlayerPokemon playerPokemon = gamePokemons.stream()
                    .filter(gamePokemon -> gamePokemon.getHp() > 0)
                    .findFirst()
                    .orElseThrow(NotFoundException::new)
                    .getPlayerPokemon();
            game.setWinnerPlayer(winnerPlayer);
            if (!winnerPlayer.getNickname().equals(COMPUTER_NICKNAME)) {
                winnerPlayer.setCoinAmt(winnerPlayer.getCoinAmt() + COIN_WIN);
                winnerPlayer.setScore(winnerPlayer.getScore() +  SCORE_WIN);
                PlayerLevel playerLevel = playerLevelRepository.findFirstByStartScoreLessThanEqualOrderByNumberDesc(winnerPlayer.getScore());
                winnerPlayer.setPlayerLevel(playerLevel);
                playerRepository.save(winnerPlayer);
                playerPokemon.setWinAmt(playerPokemon.getWinAmt() + 1);
                PokemonLevel pokemonLevel = pokemonLevelRepository.findFirstByStartWinAmtLessThanEqualOrderByNumberDesc(playerPokemon.getWinAmt());
                playerPokemon.setPokemonLevel(pokemonLevel);
                playerPokemonRepository.save(playerPokemon);
            }
       }
        gameRepository.save(game);
    }

    /**
     * Handles addition of the computer pokemon.
     * @param game game entity
     */
    void addComputerPokemon(Game game) throws NotFoundException {
        UUID computerId = playerRepository.findByNickname(COMPUTER_NICKNAME).getId();
        List<PlayerPokemon> computerPokemons = playerPokemonRepository.findAllByPlayerId(computerId);
        int randomIndex = RandomUtil.getRandomInt(0, computerPokemons.size());
        PlayerPokemon playerPokemon = playerPokemonRepositoryUtil.getPlayerPokemonByPlayerPokemonId(computerPokemons.get(randomIndex).getId());
        GamePokemon computerGamePokemon = GamePokemon.builder()
                .game(game)
                .playerPokemon(playerPokemon)
                .hp(GAME_POKEMON_HP * playerPokemon.getPokemonLevel().getNumber())
                .build();
        gamePokemonRepository.save(computerGamePokemon);
    }
}

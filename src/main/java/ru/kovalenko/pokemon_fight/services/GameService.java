package ru.kovalenko.pokemon_fight.services;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import ru.kovalenko.pokemon_fight.entities.*;
import ru.kovalenko.pokemon_fight.events.GameMoveEvent;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.exceptions.UnavailableGameException;
import ru.kovalenko.pokemon_fight.exceptions.UnavailableItemException;
import ru.kovalenko.pokemon_fight.exceptions.WrongAmountPokemonException;
import ru.kovalenko.pokemon_fight.mappers.*;
import ru.kovalenko.pokemon_fight.model.*;
import ru.kovalenko.pokemon_fight.repositories.*;
import ru.kovalenko.pokemon_fight.utils.*;
import tools.jackson.databind.ObjectMapper;

import java.util.*;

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
    private final PlayerPokemonRepository playerPokemonRepository;
    private final PlayerPokemonRepositoryUtil playerPokemonRepositoryUtil;
    private final PlayerSkillRepository playerSkillRepository;
    private final PlayerRepository playerRepository;
    private final PlayerRepositoryUtil playerRepositoryUtil;
    private final PlayerLevelRepository playerLevelRepository;
    private final PokemonLevelRepository pokemonLevelRepository;
    private final SkillRepositoryUtil skillRepositoryUtil;
    private final GameMapper gameMapper;
    private final GameActionRepository gameActionRepository;
    private final GameActionUtil gameActionMapper;
    private final ApplicationEventPublisher publisher;
    private final ObjectMapper mapper;
    private final GamePlayerRepository gamePlayerRepository;
    private final GamePlayerRepositoryUtil gamePlayerRepositoryUtil;

    /**
     * Handles starting of the game.
     * @param startGameDTO data necessary to start new game
     */
    @Transactional
    public GameDTO startGame(StartGameDTO startGameDTO) throws NotFoundException, UnavailableGameException {
        Game newGame = gameRepository.save(Game.builder()
                .type(startGameDTO.getGameType())
                .status(NEW_GAME_STATUS)
                .size(startGameDTO.getSize())
                .build());
        if (newGame.getType() == GameType.COMPUTER) {
            return gameMapper.gameToGameDTO(addComputerPokemon(newGame));
        }
        return gameMapper.gameToGameDTO(newGame);
    }

    @Transactional
    public GameDataWSDTO addPlayerPokemon(PlayerEnterGameDTO playerEnterGameDTO) throws NotFoundException, WrongAmountPokemonException, UnavailableItemException {
        Game game = gameRepositoryUtil.getGameByGameId(playerEnterGameDTO.getGameId());
        Player player = playerRepositoryUtil.getPlayerByPlayerId(playerEnterGameDTO.getPlayerId());
        if (playerEnterGameDTO.getPlayerPokemonIds().size() != game.getSize()) {
            throw new WrongAmountPokemonException();
        }
        List<GamePokemon> gamePokemonList = game.getGamePokemonList();
        for (UUID playerPokemonId : playerEnterGameDTO.getPlayerPokemonIds()) {
            PlayerPokemon playerPokemon = playerPokemonRepositoryUtil.getPlayerPokemonByPlayerPokemonId(playerPokemonId);
            if (!playerPokemon.getPlayer().getId().equals(playerEnterGameDTO.getPlayerId())) {
                throw new UnavailableItemException();
            }
            gamePokemonList.add(GamePokemon.builder()
                    .game(game)
                    .playerPokemon(playerPokemon)
                    .hp(GAME_POKEMON_HP * playerPokemon.getPokemonLevel().getNumber())
                    .build());
        }
        gamePlayerRepository.save(GamePlayer.builder().game(game).player(player).ultimateAmt(0).build());
        return getGameData(playerEnterGameDTO.getGameId());
    }

    /**
     * Handles returning info about the game.
     * @param gameId identifier of the game
     */
    public GameDataWSDTO joinGame(UUID gameId, UUID playerId) throws NotFoundException {
        gamePlayerRepositoryUtil.getGamePlayerByGameIdAndPlayerId(gameId, playerId);
        return getGameData(gameId);
    }

    public GameDataWSDTO getGameData(UUID gameId) throws NotFoundException {
        Game game = gameRepositoryUtil.getGameByGameId(gameId);
        return GameDataWSDTO.builder()
                .game(gameMapper.gameToGameDTO(game))
                .build();
    }

    /**
     * Handles creating move of computer in the game.
     * @param gameId identifier of the game
     */
    @Transactional
    public GameActionDTO createMoveComputer(UUID gameId) throws NotFoundException {
        UUID computerId = playerRepository.findByNickname(COMPUTER_NICKNAME).getId();
        Game game = gameRepositoryUtil.getGameByGameId(gameId);
        List<GamePokemon> computerGamePokemons = game.getGamePokemonList()
                .stream()
                .filter(gamePokemon -> gamePokemon.getPlayerPokemon().getPlayer().getId().equals(computerId) && gamePokemon.getHp() > 0)
                .toList();
        List<GamePokemon> playerGamePokemons = game.getGamePokemonList()
                .stream()
                .filter(gamePokemon -> !gamePokemon.getPlayerPokemon().getPlayer().getId().equals(computerId) && gamePokemon.getHp() > 0)
                .toList();
        int computerGamePokemonIndex = RandomUtil.getRandomInt(0, computerGamePokemons.size());
        int playerGamePokemonIndex = RandomUtil.getRandomInt(0, playerGamePokemons.size());
        return GameActionDTO.builder()
                .gameId(gameId)
                .attackPlayerPokemonId(computerGamePokemons.get(computerGamePokemonIndex).getPlayerPokemon().getId())
                .attackSkillId(computerGamePokemons.get(computerGamePokemonIndex).getPlayerPokemon()
                        .getPokemon()
                        .getDefaultSkills()
                        .stream()
                        .findFirst()
                        .orElseThrow(NotFoundException::new)
                        .getId())
                .defensePlayerPokemonId(playerGamePokemons.get(playerGamePokemonIndex).getPlayerPokemon().getId())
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
        Skill attackSkill = skillRepositoryUtil.getSkillBySkillId(playerGameActionDTO.getAttackSkillId());
        Game game = gameRepositoryUtil.getGameByGameId(playerGameActionDTO.getGameId());
        List<GamePokemon> allGamePokemons = game.getGamePokemonList();
        int attackPlayerPokemonIndex = -1, defensePlayerPokemonIndex = -1;
        for (int i = 0; i < allGamePokemons.size(); i++) {
            if (allGamePokemons.get(i).getPlayerPokemon().getId().equals(playerGameActionDTO.getAttackPlayerPokemonId())) {
                attackPlayerPokemonIndex = i;
            }
            if (allGamePokemons.get(i).getPlayerPokemon().getId().equals(playerGameActionDTO.getDefensePlayerPokemonId())) {
                defensePlayerPokemonIndex = i;
            }
        }
        if (attackPlayerPokemonIndex == -1 || defensePlayerPokemonIndex == -1
                || allGamePokemons.get(attackPlayerPokemonIndex).getPlayerPokemon().getPlayer().getId()
                .equals(allGamePokemons.get(defensePlayerPokemonIndex).getPlayerPokemon().getPlayer().getId())) {
            throw new UnavailableItemException();
        }
        GamePokemon attackGamePokemon = allGamePokemons.get(attackPlayerPokemonIndex);
        GamePokemon defenseGamePokemon = allGamePokemons.get(defensePlayerPokemonIndex);
        Pokemon attackPokemon = attackGamePokemon.getPlayerPokemon().getPokemon();
        List<Skill> defaultSkills = attackPokemon.getDefaultSkills()
                .stream()
                .filter(skill -> skill.getId().equals(playerGameActionDTO.getAttackSkillId()))
                .toList();
        if (defaultSkills.isEmpty()) {
            List<PlayerSkill> availableSkills = playerSkillRepository.findAllByPlayerIdAndSkillIdAndStatus(attackGamePokemon.getPlayerPokemon().getPlayer().getId(), playerGameActionDTO.getAttackSkillId(), SkillStatus.NEW);
            if (availableSkills.isEmpty()) {
                throw new UnavailableItemException("Unavailable item chosen");
            }
            PlayerSkill playerSkill = availableSkills.getFirst();
            playerSkill.setStatus(SkillStatus.USED);
            playerSkillRepository.save(playerSkill);
        }
        attackGamePokemon.setHp(attackGamePokemon.getHp() + attackSkill.getHeal());
        defenseGamePokemon.setHp(Math.max(defenseGamePokemon.getHp() - attackSkill.getHarm(), 0));
        allGamePokemons.set(attackPlayerPokemonIndex, attackGamePokemon);
        allGamePokemons.set(defensePlayerPokemonIndex, defenseGamePokemon);
        game.setGamePokemonList(allGamePokemons);
        gameRepository.save(game);
        gameActionRepository.save(gameActionMapper.gameActionDTOToGameAction(playerGameActionDTO));
        updateGame(game);
    }

    /**
     * Handles updating status of the game.
     * @param game game entity
     */
    void updateGame(Game game) throws NotFoundException {
        game.setStatus(GameStatus.IN_PROGRESS);
        List<UUID> playerIds = game.getGamePokemonList().stream()
                .filter(gamePokemon -> gamePokemon.getHp() > 0)
                .map(gamePokemon -> gamePokemon.getPlayerPokemon().getPlayer().getId())
                .distinct()
                .toList();
        if (playerIds.size() <= 1){
            game.setStatus(GameStatus.FINISHED);
            Player winnerPlayer = playerRepositoryUtil.getPlayerByPlayerId(playerIds.getFirst());
            game.setWinnerPlayer(winnerPlayer);
            if (!winnerPlayer.getNickname().equals(COMPUTER_NICKNAME)) {
                winnerPlayer.setCoinAmt(winnerPlayer.getCoinAmt() + COIN_WIN);
                winnerPlayer.setScore(winnerPlayer.getScore() +  SCORE_WIN);
                PlayerLevel playerLevel = playerLevelRepository.findFirstByStartScoreLessThanEqualOrderByNumberDesc(winnerPlayer.getScore());
                winnerPlayer.setPlayerLevel(playerLevel);
                playerRepository.save(winnerPlayer);
                List<PlayerPokemon> winnerPlayerPokemons = game.getGamePokemonList()
                        .stream()
                        .filter(gamePokemon -> gamePokemon.getHp() > 0 && gamePokemon.getPlayerPokemon().getPlayer().getId().equals(winnerPlayer.getId()))
                        .map(GamePokemon::getPlayerPokemon)
                        .toList();
                for (PlayerPokemon playerPokemon : winnerPlayerPokemons) {
                    playerPokemon.setWinAmt(playerPokemon.getWinAmt() + 1);
                    PokemonLevel pokemonLevel = pokemonLevelRepository.findFirstByStartWinAmtLessThanEqualOrderByNumberDesc(playerPokemon.getWinAmt());
                    playerPokemon.setPokemonLevel(pokemonLevel);
                    playerPokemonRepository.save(playerPokemon);
                }
            }
       }
        gameRepository.save(game);
    }

    /**
     * Handles addition of the computer pokemon.
     * @param game game entity
     */
    private Game addComputerPokemon(Game game) throws UnavailableGameException {
        Player computer = playerRepository.findByNickname(COMPUTER_NICKNAME);
        List<PlayerPokemon> computerPokemons = new ArrayList<>(playerPokemonRepository.findAllByPlayerId(computer.getId())
                .stream()
                .filter(playerPokemon -> playerPokemon.getPokemon().getAvailable() == true)
                .toList());
        if (computerPokemons.size() < game.getSize()) {
            throw new UnavailableGameException();
        }
        Collections.shuffle(computerPokemons);
        List<GamePokemon> gamePokemons = game.getGamePokemonList();
        for (int i = 0; i < game.getSize(); i++) {
            gamePokemons.add(GamePokemon.builder()
                            .playerPokemon(computerPokemons.get(i))
                            .game(game)
                            .hp(GAME_POKEMON_HP * computerPokemons.get(i).getPokemonLevel().getNumber())
                    .build());
        }
        game.setGamePokemonList(gamePokemons);
        gamePlayerRepository.save(GamePlayer.builder()
                .game(game)
                .player(computer)
                .ultimateAmt(0)
                .build());
        return gameRepository.save(game);
    }
}

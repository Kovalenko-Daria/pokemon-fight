package ru.kovalenko.pokemon_fight.services;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import ru.kovalenko.pokemon_fight.entities.*;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.exceptions.UnavailableGameException;
import ru.kovalenko.pokemon_fight.exceptions.UnavailableItemException;
import ru.kovalenko.pokemon_fight.exceptions.WrongAmountPokemonException;
import ru.kovalenko.pokemon_fight.mappers.*;
import ru.kovalenko.pokemon_fight.model.*;
import ru.kovalenko.pokemon_fight.repositories.*;
import ru.kovalenko.pokemon_fight.utils.*;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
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
    public static final GameStatus NEW_GAME_STATUS = GameStatus.NEW;
    /**
     * Const for computer (bot) player nickname.
     */
    public static final String COMPUTER_NICKNAME = "computer";
    /**
     * Const for amount of actions needed to be done to use ultimate.
     */
    public static final Integer MIN_NORMAL_ACTIONS_BEFORE_ULTIMATE = 3;
    /**
     * Const for amount of actions in ultimate.
     */
    public static final Integer MAX_ULTIMATE_ACTIONS = 3;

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
    private final GamePlayerRepository gamePlayerRepository;
    private final GamePlayerRepositoryUtil gamePlayerRepositoryUtil;
    private final PlayerPokemonMapper playerPokemonMapper;

    /**
     * Handles starting of the game.
     *
     * @param startGameDTO data necessary to start new game
     */
    @Transactional
    public GameDTO startGame(StartGameDTO startGameDTO) throws NotFoundException, UnavailableGameException {
        Game newGame = gameRepository.save(Game.builder()
                .type(startGameDTO.getGameType())
                .status(NEW_GAME_STATUS)
                .size(startGameDTO.getSize())
                .gamePokemonList(new ArrayList<>())
                .build());
        if (newGame.getType() == GameType.COMPUTER) {
            return gameMapper.gameToGameDTO(addComputerPokemon(newGame));
        }
        return gameMapper.gameToGameDTO(newGame);
    }

    @Transactional
    public void addPlayerPokemon(UUID gameId, JoinGameDTO joinGameDTO) throws NotFoundException, WrongAmountPokemonException, UnavailableItemException {
        Game game = gameRepositoryUtil.getGameByGameId(gameId);
        Player player = playerRepositoryUtil.getPlayerByPlayerId(joinGameDTO.getPlayerId());
        if (joinGameDTO.getPlayerPokemonIdList().size() != game.getSize()) {
            throw new WrongAmountPokemonException();
        }
        List<GamePokemonDTO> gamePokemonList = game.getGamePokemonList();
        for (UUID playerPokemonId : joinGameDTO.getPlayerPokemonIdList()) {
            PlayerPokemon playerPokemon = playerPokemonRepositoryUtil.getPlayerPokemonByPlayerPokemonId(playerPokemonId);
            if (!playerPokemon.getPlayer().getId().equals(joinGameDTO.getPlayerId())) {
                throw new UnavailableItemException();
            }
            gamePokemonList.add(GamePokemonDTO.builder()
                    .playerPokemon(playerPokemonMapper.playerPokemonToPlayerPokemonDTO(playerPokemon))
                    .hp(GAME_POKEMON_HP * playerPokemon.getPokemonLevel().getNumber())
                    .ultimateAmt(0)
                    .normalAmt(0)
                    .build());
            game.setGamePokemonList(gamePokemonList);
            gameRepository.save(game);
        }
        gamePlayerRepository.save(GamePlayer.builder().game(game).player(player).build());
    }

    /**
     * Handles returning info about the game.
     *
     * @param gameId identifier of the game
     */
    public GameDataWSDTO joinGame(UUID gameId, JoinGameDTO joinGameDTO) throws NotFoundException, WrongAmountPokemonException, UnavailableItemException {
        List<GamePlayer> gamePlayers = gamePlayerRepository.findAllByGameId(gameId);
        if (gamePlayers.size() == 2) {
            gamePlayerRepositoryUtil.getGamePlayerByGameIdAndPlayerId(gameId, joinGameDTO.getPlayerId());
        } else {
            addPlayerPokemon(gameId, joinGameDTO);
        }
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
     *
     * @param gameId identifier of the game
     */
    @Transactional
    public GameActionDTO createMoveComputer(UUID gameId) throws NotFoundException {
        UUID computerId = playerRepository.findByNickname(COMPUTER_NICKNAME).getId();
        Game game = gameRepositoryUtil.getGameByGameId(gameId);
        List<GamePokemonDTO> computerGamePokemons = game.getGamePokemonList()
                .stream()
                .filter(gamePokemon -> gamePokemon.getPlayerPokemon().getPlayerId().equals(computerId) && gamePokemon.getHp() > 0)
                .toList();
        List<GamePokemonDTO> playerGamePokemons = game.getGamePokemonList()
                .stream()
                .filter(gamePokemon -> !gamePokemon.getPlayerPokemon().getPlayerId().equals(computerId) && gamePokemon.getHp() > 0)
                .toList();
        int computerGamePokemonIndex = RandomUtil.getRandomInt(0, computerGamePokemons.size());
        int playerGamePokemonIndex = RandomUtil.getRandomInt(0, playerGamePokemons.size());
        return GameActionDTO.builder()
                .gameId(gameId)
                .attackPlayerPokemonId(computerGamePokemons.get(computerGamePokemonIndex).getPlayerPokemon().getId())
                .attackSkillId(computerGamePokemons.get(computerGamePokemonIndex).getPlayerPokemon()
                        .getDefaultSkills()
                        .stream()
                        .findFirst()
                        .orElseThrow(NotFoundException::new)
                        .getId())
                .defensePlayerPokemonId(playerGamePokemons.get(playerGamePokemonIndex).getPlayerPokemon().getId())
                .actionMode(GameActionMode.NORMAL)
                .build();
    }

    /**
     * Handles registring move of player in the game.
     *
     * @param gameActionDTO data describing move
     */
    @Transactional
    public GameDataWSDTO movePlayer(GameActionDTO gameActionDTO) throws NotFoundException, UnavailableItemException {
        doGameAction(gameActionDTO);
        GameDataWSDTO gameDataWSDTO = getGameData(gameActionDTO.getGameId());
        return gameDataWSDTO;
    }

    /**
     * Handles registring move of computer in the game.
     *
     * @param gameActionDTO data describing move
     */
    @Transactional
    public GameDataWSDTO moveComputer(GameActionDTO gameActionDTO) throws NotFoundException, UnavailableItemException {
        doGameAction(gameActionDTO);
        GameDataWSDTO gameDataWSDTO = getGameData(gameActionDTO.getGameId());
        return gameDataWSDTO;
    }

    void doGameAction(GameActionDTO gameActionDTO) throws NotFoundException, UnavailableItemException {
        Skill attackSkill = skillRepositoryUtil.getSkillBySkillId(gameActionDTO.getAttackSkillId());
        Game game = gameRepositoryUtil.getGameByGameId(gameActionDTO.getGameId());
        List<GamePokemonDTO> allGamePokemons = game.getGamePokemonList();
        List<Integer> pokemonIndexes = getGamePokemonIndexes(allGamePokemons, gameActionDTO.getAttackPlayerPokemonId(), gameActionDTO.getDefensePlayerPokemonId());
        Integer attackPlayerPokemonIndex = pokemonIndexes.get(0), defensePlayerPokemonIndex = pokemonIndexes.get(1);
        GamePokemonDTO attackGamePokemon = allGamePokemons.get(attackPlayerPokemonIndex);
        GamePokemonDTO defenseGamePokemon = allGamePokemons.get(defensePlayerPokemonIndex);
        switch (gameActionDTO.getActionMode()) {
            case NORMAL -> checkNormalActionAvailability(gameActionDTO);
            case ULTIMATE -> checkUltimateActionAvailability(attackGamePokemon);
            default -> throw new UnavailableItemException();
        }
        useSkill(attackGamePokemon, attackSkill);
        attackGamePokemon.setHp(attackGamePokemon.getHp() + attackSkill.getHeal());
        switch (gameActionDTO.getActionMode()) {
            case NORMAL -> attackGamePokemon.setNormalAmt(attackGamePokemon.getNormalAmt() + 1);
            case ULTIMATE -> attackGamePokemon.setUltimateAmt(attackGamePokemon.getUltimateAmt() + 1);
            default -> throw new UnavailableItemException();
        }
        defenseGamePokemon.setHp(Math.max(defenseGamePokemon.getHp() - attackSkill.getHarm(), 0));
        allGamePokemons.set(attackPlayerPokemonIndex, attackGamePokemon);
        allGamePokemons.set(defensePlayerPokemonIndex, defenseGamePokemon);
        game.setGamePokemonList(allGamePokemons);
        gameRepository.save(game);
        gameActionRepository.save(gameActionMapper.gameActionDTOToGameAction(gameActionDTO));
        updateGame(game);
    }

    /**
     * Handles using of the skill in the game move.
     *
     * @param attackGamePokemon data describing move
     */
    
    void useSkill(GamePokemonDTO attackGamePokemon, Skill attackSkill) throws UnavailableItemException {
        List<SkillDTO> defaultSkills = attackGamePokemon.getPlayerPokemon().getDefaultSkills()
                .stream()
                .filter(skill -> skill.getId().equals(attackSkill.getId()))
                .toList();
        if (defaultSkills.isEmpty()) {
            List<PlayerSkill> availableSkills = playerSkillRepository.findAllByPlayerIdAndSkillIdAndStatus(attackGamePokemon.getPlayerPokemon().getPlayerId(), attackSkill.getId(), SkillStatus.NEW);
            if (availableSkills.isEmpty()) {
                throw new UnavailableItemException("Unavailable item chosen");
            }
            PlayerSkill playerSkill = availableSkills.getFirst();
            playerSkill.setStatus(SkillStatus.USED);
            playerSkillRepository.save(playerSkill);
        }
    }

    /**
     * Handles updating status of the game.
     *
     * @param game game entity
     */
    void updateGame(Game game) throws NotFoundException {
        game.setStatus(GameStatus.IN_PROGRESS);
        List<UUID> playerIds = game.getGamePokemonList().stream()
                .filter(gamePokemon -> gamePokemon.getHp() > 0)
                .map(gamePokemon -> gamePokemon.getPlayerPokemon().getPlayerId())
                .distinct()
                .toList();
        if (playerIds.size() == 1) {
            game.setStatus(GameStatus.FINISHED);
            Player winnerPlayer = playerRepositoryUtil.getPlayerByPlayerId(playerIds.getFirst());
            game.setWinnerPlayer(winnerPlayer);
            if (!winnerPlayer.getNickname().equals(COMPUTER_NICKNAME)) {
                winnerPlayer.setCoinAmt(winnerPlayer.getCoinAmt() + COIN_WIN);
                winnerPlayer.setScore(winnerPlayer.getScore() + SCORE_WIN);
                PlayerLevel playerLevel = playerLevelRepository.findFirstByStartScoreLessThanEqualOrderByNumberDesc(winnerPlayer.getScore());
                winnerPlayer.setPlayerLevel(playerLevel);
                playerRepository.save(winnerPlayer);
                List<PlayerPokemonDTO> winnerPlayerPokemons = game.getGamePokemonList()
                        .stream()
                        .filter(gamePokemon -> gamePokemon.getHp() > 0 && gamePokemon.getPlayerPokemon().getPlayerId().equals(winnerPlayer.getId()))
                        .map(GamePokemonDTO::getPlayerPokemon)
                        .toList();
                for (PlayerPokemonDTO playerPokemonDTO : winnerPlayerPokemons) {
                    PlayerPokemon playerPokemon = playerPokemonRepositoryUtil.getPlayerPokemonByPlayerPokemonId(playerPokemonDTO.getId());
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
     *
     * @param game game entity
     */
    private Game addComputerPokemon(Game game) throws UnavailableGameException {
        Player computer = playerRepository.findByNickname(COMPUTER_NICKNAME);
        List<PlayerPokemonDTO> computerPokemons = new ArrayList<>(playerPokemonRepository.findAllByPlayerId(computer.getId())
                .stream()
                .filter(playerPokemon -> playerPokemon.getPokemon().getAvailable() == true)
                .map(playerPokemonMapper::playerPokemonToPlayerPokemonDTO)
                .toList());
        if (computerPokemons.size() < game.getSize()) {
            throw new UnavailableGameException();
        }
        Collections.shuffle(computerPokemons);
        List<GamePokemonDTO> gamePokemons = game.getGamePokemonList();
        for (int i = 0; i < game.getSize(); i++) {
            gamePokemons.add(GamePokemonDTO.builder()
                    .playerPokemon(computerPokemons.get(i))
                    .hp(GAME_POKEMON_HP * computerPokemons.get(i).getPokemonLevel())
                    .ultimateAmt(0)
                    .normalAmt(0)
                    .build());
        }
        game.setGamePokemonList(gamePokemons);
        gamePlayerRepository.save(GamePlayer.builder()
                .game(game)
                .player(computer)
                .build());
        return gameRepository.save(game);
    }

    private void checkNormalActionAvailability(GameActionDTO gameActionDTO) throws UnavailableItemException {
        GameAction lastGameAction = gameActionRepository
                .findFirstByGameIdAndAttackPlayerPokemonIdOrderByTimeDesc
                        (gameActionDTO.getGameId(),
                        gameActionDTO.getAttackPlayerPokemonId());
        if (lastGameAction != null &&
                lastGameAction.getTime().plus(lastGameAction.getAttackSkill().getCooldown(), ChronoUnit.MILLIS).isAfter(LocalDateTime.now())) {
            throw new UnavailableItemException("Unavailable item chosen");
        }
    }

    private void checkUltimateActionAvailability(GamePokemonDTO gamePokemon) throws UnavailableItemException {
        if (gamePokemon.getNormalAmt() < MIN_NORMAL_ACTIONS_BEFORE_ULTIMATE || gamePokemon.getUltimateAmt() >= MAX_ULTIMATE_ACTIONS) {
            throw new UnavailableItemException("Unavailable item chosen");
        }
    }
    
    private List<Integer> getGamePokemonIndexes(List<GamePokemonDTO> allGamePokemons, UUID attackPlayerPokemonId, UUID defensePlayerPokemonId) throws NotFoundException, UnavailableItemException {
        Integer attackPlayerPokemonIndex = -1, defensePlayerPokemonIndex = -1;
        for (int i = 0; i < allGamePokemons.size(); i++) {
            if (allGamePokemons.get(i).getPlayerPokemon().getId().equals(attackPlayerPokemonId)) {
                attackPlayerPokemonIndex = i;
            }
            if (allGamePokemons.get(i).getPlayerPokemon().getId().equals(defensePlayerPokemonId)) {
                defensePlayerPokemonIndex = i;
            }
        }
        if (attackPlayerPokemonIndex == -1 || defensePlayerPokemonIndex == -1) {
            throw new NotFoundException();
        }
        if (allGamePokemons.get(attackPlayerPokemonIndex).getPlayerPokemon().getPlayerId()
                .equals(allGamePokemons.get(defensePlayerPokemonIndex).getPlayerPokemon().getPlayerId())
                || allGamePokemons.get(attackPlayerPokemonIndex).getHp() == 0
                || allGamePokemons.get(defensePlayerPokemonIndex).getHp() == 0) {
            throw new UnavailableItemException();
        }
        return List.of(attackPlayerPokemonIndex, defensePlayerPokemonIndex);
    }
    
}

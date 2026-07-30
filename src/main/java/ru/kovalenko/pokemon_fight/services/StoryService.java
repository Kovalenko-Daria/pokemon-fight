package ru.kovalenko.pokemon_fight.services;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.kovalenko.pokemon_fight.entities.*;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.exceptions.UnavailableItemException;
import ru.kovalenko.pokemon_fight.exceptions.UnavailableStoryException;
import ru.kovalenko.pokemon_fight.mappers.PlayerPokemonMapper;
import ru.kovalenko.pokemon_fight.mappers.StoryLevelProgressMapper;
import ru.kovalenko.pokemon_fight.mappers.StoryMapper;
import ru.kovalenko.pokemon_fight.mappers.StoryProgressMapper;
import ru.kovalenko.pokemon_fight.model.*;
import ru.kovalenko.pokemon_fight.repositories.PlayerSkillRepository;
import ru.kovalenko.pokemon_fight.repositories.StoryLevelProgressRepository;
import ru.kovalenko.pokemon_fight.repositories.StoryProgressRepository;
import ru.kovalenko.pokemon_fight.repositories.StoryRepository;
import ru.kovalenko.pokemon_fight.utils.*;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Service with business logic of the story mode.
 *
 * @author da.d.kovalenko
 */
@Service
@RequiredArgsConstructor
public class StoryService {

    public static final StoryProgressStatus NEW_STORY_PROGRESS_STATUS = StoryProgressStatus.NEW;
    public static final StoryProgressStatus GIVE_UP_STORY_PROGRESS_STATUS = StoryProgressStatus.LOOSE;
    public static final List<StoryProgressStatus> FINAL_STORY_PROGRESS_STATUS = List.of(StoryProgressStatus.LOOSE, StoryProgressStatus.WIN);

    public static final StoryLevelProgressStatus NEW_STORY_LEVEL_PROGRESS_STATUS = StoryLevelProgressStatus.NEW;

    /**
     * Const for amount of actions needed to be done to use ultimate.
     */
    public static final Integer MIN_NORMAL_ACTIONS_BEFORE_ULTIMATE = 3;
    /**
     * Const for amount of actions in ultimate.
     */
    public static final Integer MAX_ULTIMATE_ACTIONS = 3;

    private final PlayerRepositoryUtil playerRepositoryUtil;
    private final StoryRepository storyRepository;
    private final StoryProgressRepository storyProgressRepository;
    private final StoryLevelProgressRepository storyLevelProgressRepository;
    private final StoryRepositoryUtil storyRepositoryUtil;
    private final StoryProgressRepositoryUtil storyProgressRepositoryUtil;
    private final StoryLevelRepositoryUtil storyLevelRepositoryUtil;
    private final StoryMapper storyMapper;
    private final StoryProgressMapper storyProgressMapper;
    private final StoryLevelProgressMapper storyLevelProgressMapper;
    private final PlayerPokemonRepositoryUtil playerPokemonRepositoryUtil;
    private final PlayerPokemonMapper playerPokemonMapper;
    private final SkillRepositoryUtil skillRepositoryUtil;
    private final PlayerSkillRepository playerSkillRepository;

    public List<StoryDTO> getAvailableStories() {
        return storyRepository.findAllByAvailability(true)
                .stream()
                .map(storyMapper::storyToStoryDTO)
                .toList();
    }

    @Transactional
    public StoryProgressDTO startStory(StartStoryDTO startStoryDTO) throws NotFoundException {
        Player player = playerRepositoryUtil.getPlayerByPlayerId(startStoryDTO.getPlayerId());
        Story story = storyRepositoryUtil.getStoryByStoryIdAndAvailability(startStoryDTO.getStoryId(), true);
        return storyProgressMapper.storyProgressToStoryProgressDTO(
                storyProgressRepository.save(StoryProgress.builder()
                        .status(NEW_STORY_PROGRESS_STATUS)
                        .player(player)
                        .story(story)
                        .nextStoryLevel(storyLevelRepositoryUtil.getStoryLevelByStoryLevelId(story.getStoryLevelList().getFirst()))
                .build()));
    }

    public void giveUpStory(UUID storyProgressId) throws NotFoundException {
        StoryProgress storyProgress = storyProgressRepositoryUtil.getStoryProgressByStoryProgressId(storyProgressId);
        storyProgress.setStatus(GIVE_UP_STORY_PROGRESS_STATUS);
        storyProgressRepository.save(storyProgress);
    }

    public StoryLevelProgressDTO startNextStoryLevel(UUID storyProgressId) throws NotFoundException, UnavailableStoryException {
        StoryProgress storyProgress = validateStoryProgress(storyProgressId);
        List<StoryLevelPokemonDTO> storyLevelPokemonDTOList = new ArrayList<>();
        for (UUID playerPokemonId : storyProgress.getPlayerPokemonList()) {
            PlayerPokemon playerPokemon = playerPokemonRepositoryUtil.getPlayerPokemonByPlayerPokemonId(playerPokemonId);
            storyLevelPokemonDTOList.add(StoryLevelPokemonDTO.builder()
                    .playerPokemon(playerPokemonMapper.playerPokemonToPlayerPokemonDTO(playerPokemon))
                    .ultimateAmt(0)
                    .normalAmt(0)
                    .build());
        }
        for (UUID playerPokemonId : storyProgress.getNextStoryLevel().getStoryPokemonList()) {
            PlayerPokemon playerPokemon = playerPokemonRepositoryUtil.getPlayerPokemonByPlayerPokemonId(playerPokemonId);
            storyLevelPokemonDTOList.add(StoryLevelPokemonDTO.builder()
                    .playerPokemon(playerPokemonMapper.playerPokemonToPlayerPokemonDTO(playerPokemon))
                    .ultimateAmt(0)
                    .normalAmt(0)
                    .build());
        }
        return storyLevelProgressMapper.storyLevelProgressToStoryLevelProgressDTO(
                storyLevelProgressRepository.save(StoryLevelProgress.builder()
                                .storyLevel(storyProgress.getNextStoryLevel())
                                .storyProgress(storyProgress)
                                .status(NEW_STORY_LEVEL_PROGRESS_STATUS)
                                .storyLevelPokemonList(storyLevelPokemonDTOList)
                        .build())
        );
    }

    public StoryProgressDTO addPlayerPokemonsToStory(StartStoryPlayerPokemonDTO startStoryPlayerPokemonDTO) throws NotFoundException, UnavailableStoryException, UnavailableItemException {
        StoryProgress storyProgress = validateStoryProgress(startStoryPlayerPokemonDTO.getStoryProgressId());
        UUID playerId = storyProgress.getPlayer().getId();
        for (UUID playerPokemonId : startStoryPlayerPokemonDTO.getPlayerPokemonIdList()) {
            PlayerPokemon playerPokemon = playerPokemonRepositoryUtil.getPlayerPokemonByPlayerPokemonId(playerPokemonId);
            if (!playerPokemon.getPlayer().getId().equals(playerId)) {
                throw new UnavailableItemException();
            }
        }
        storyProgress.setPlayerPokemonList(startStoryPlayerPokemonDTO.getPlayerPokemonIdList());
        return storyProgressMapper.storyProgressToStoryProgressDTO(storyProgressRepository.save(storyProgress));
    }

    private StoryProgress validateStoryProgress(UUID storyProgressId) throws UnavailableStoryException, NotFoundException {
        StoryProgress storyProgress = storyProgressRepositoryUtil.getStoryProgressByStoryProgressId(storyProgressId);
        if (FINAL_STORY_PROGRESS_STATUS.contains(storyProgress.getStatus()) || storyProgress.getNextStoryLevel() == null) {
            throw new UnavailableStoryException();
        }
        return storyProgress;
    }

    /**
     * Handles registering move of player in the story level.
     *
     * @param storyLevelActionDTO data describing move
     */
    @Transactional
    public StoryLevelDataWSDTO movePlayer(StoryLevelActionDTO storyLevelActionDTO) throws NotFoundException, UnavailableItemException {
        doStoryAction(storyLevelActionDTO);
        return getStoryLevelData(storyLevelActionDTO.getStoryLevelProgressId());
    }

    /**
     * Handles registering move in the story level.
     *
     * @param storyLevelActionDTO data describing move
     */
    void doStoryAction(StoryLevelActionDTO storyLevelActionDTO) throws NotFoundException, UnavailableItemException {
        Skill attackSkill = skillRepositoryUtil.getSkillBySkillId(storyLevelActionDTO.getAttackSkillId());
        StoryLevelProgress storyLevelProgress = storyLevelProgressRepository.findById(storyLevelActionDTO.getStoryLevelProgressId())
                .orElseThrow(NotFoundException::new);
        List<StoryLevelPokemonDTO> allStoryLevelPokemons = storyLevelProgress.getStoryLevelPokemonList();
        List<Integer> pokemonIndexes = getStoryLevelPokemonIndexes(allStoryLevelPokemons, storyLevelActionDTO.getAttackPlayerPokemonId(), storyLevelActionDTO.getDefensePlayerPokemonId());
        Integer attackPlayerPokemonIndex = pokemonIndexes.get(0), defensePlayerPokemonIndex = pokemonIndexes.get(1);
        StoryLevelPokemonDTO attackStoryLevelPokemon = allStoryLevelPokemons.get(attackPlayerPokemonIndex);
        StoryLevelPokemonDTO defenseStoryLevelPokemon = allStoryLevelPokemons.get(defensePlayerPokemonIndex);
        switch (storyLevelActionDTO.getActionMode()) {
            case NORMAL -> checkNormalActionAvailability(storyLevelActionDTO, attackStoryLevelPokemon);
            case ULTIMATE -> checkUltimateActionAvailability(attackStoryLevelPokemon);
            default -> throw new UnavailableItemException();
        }
        useSkill(attackStoryLevelPokemon, attackSkill);
        attackStoryLevelPokemon.setHp(attackStoryLevelPokemon.getHp() + attackSkill.getHeal());
        switch (storyLevelActionDTO.getActionMode()) {
            case NORMAL -> attackStoryLevelPokemon.setNormalAmt(attackStoryLevelPokemon.getNormalAmt() + 1);
            case ULTIMATE -> attackStoryLevelPokemon.setUltimateAmt(attackStoryLevelPokemon.getUltimateAmt() + 1);
            default -> throw new UnavailableItemException();
        }
        defenseStoryLevelPokemon.setHp(Math.max(defenseStoryLevelPokemon.getHp() - attackSkill.getHarm(), 0));
        allStoryLevelPokemons.set(attackPlayerPokemonIndex, attackStoryLevelPokemon);
        allStoryLevelPokemons.set(defensePlayerPokemonIndex, defenseStoryLevelPokemon);
        storyLevelProgress.setStoryLevelPokemonList(allStoryLevelPokemons);
        storyLevelProgressRepository.save(storyLevelProgress);
        updateStoryLevel(storyLevelProgress);
    }

    /**
     * Handles using of the skill in the story level move.
     *
     * @param attackStoryLevelPokemon data describing move
     */
    void useSkill(StoryLevelPokemonDTO attackStoryLevelPokemon, Skill attackSkill) throws UnavailableItemException {
        List<SkillDTO> defaultSkills = attackStoryLevelPokemon.getPlayerPokemon().getDefaultSkills()
                .stream()
                .filter(skill -> skill.getId().equals(attackSkill.getId()))
                .toList();
        if (defaultSkills.isEmpty()) {
            List<PlayerSkill> availableSkills = playerSkillRepository.findAllByPlayerIdAndSkillIdAndStatus(attackStoryLevelPokemon.getPlayerPokemon().getPlayerId(), attackSkill.getId(), SkillStatus.NEW);
            if (availableSkills.isEmpty()) {
                throw new UnavailableItemException("Unavailable item chosen");
            }
            PlayerSkill playerSkill = availableSkills.getFirst();
            playerSkill.setStatus(SkillStatus.USED);
            playerSkillRepository.save(playerSkill);
        }
    }

    /**
     * Handles updating status of the story level.
     *
     * @param storyLevelProgress story level progress entity
     */
    void updateStoryLevel(StoryLevelProgress storyLevelProgress) throws NotFoundException {
        storyLevelProgress.setStatus(StoryLevelProgressStatus.IN_PROGRESS);
        List<UUID> playerIds = storyLevelProgress.getStoryLevelPokemonList().stream()
                .filter(storyLevelPokemon -> storyLevelPokemon.getHp() > 0)
                .map(storyLevelPokemon -> storyLevelPokemon.getPlayerPokemon().getId())
                .distinct()
                .toList();
        if (playerIds.isEmpty()) {
            storyLevelProgress.setStatus(StoryLevelProgressStatus.LOOSE);
            StoryProgress storyProgress = storyLevelProgress.getStoryProgress();
            storyProgress.setNextStoryLevel(null);
            storyProgress.setStatus(StoryProgressStatus.LOOSE);
            storyProgressRepository.save(storyProgress);
        } else {
            List<UUID> enemyPokemonIds = storyLevelProgress.getStoryLevel().getStoryPokemonList();
            long remainingEnemyPokemons = storyLevelProgress.getStoryLevelPokemonList().stream()
                    .filter(pokemon -> enemyPokemonIds.contains(pokemon.getPlayerPokemon().getId()) && pokemon.getHp() > 0)
                    .count();
            if (remainingEnemyPokemons == 0) {
                storyLevelProgress.setStatus(StoryLevelProgressStatus.WIN);
                StoryProgress storyProgress = storyLevelProgress.getStoryProgress();
                storyProgress.setNextStoryLevel(null);
                storyProgress.setStatus(StoryProgressStatus.WIN);
                storyProgressRepository.save(storyProgress);
            }
        }
        storyLevelProgressRepository.save(storyLevelProgress);
    }

    /**
     * Handles returning info about the story level.
     *
     * @param storyLevelProgressId identifier of the story level progress
     */
    public StoryLevelDataWSDTO getStoryLevelData(UUID storyLevelProgressId) throws NotFoundException {
        StoryLevelProgress storyLevelProgress = storyLevelProgressRepository.findById(storyLevelProgressId)
                .orElseThrow(NotFoundException::new);
        StoryLevelProgressDTO storyLevelProgressDTO = StoryLevelProgressDTO.builder()
                .storyProgressId(storyLevelProgress.getStoryProgress().getId())
                .storyLevelProgressId(storyLevelProgress.getId())
                .levelName(storyLevelProgress.getStoryLevel().getStoryLevelName())
                .status(storyLevelProgress.getStatus())
                .storyLevelPokemonList(storyLevelProgress.getStoryLevelPokemonList())
                .build();
        return StoryLevelDataWSDTO.builder()
                .storyLevelProgress(storyLevelProgressDTO)
                .build();
    }

    private void checkNormalActionAvailability(StoryLevelActionDTO storyLevelActionDTO, StoryLevelPokemonDTO storyLevelPokemon) throws UnavailableItemException, NotFoundException {
        if (storyLevelPokemon.getNormalAmt() > 0) {
            Skill lastSkill = skillRepositoryUtil.getSkillBySkillId(storyLevelActionDTO.getAttackSkillId());
            LocalDateTime lastActionTime = LocalDateTime.now().minus(lastSkill.getCooldown(), ChronoUnit.MILLIS);
            if (lastActionTime.isAfter(LocalDateTime.now())) {
                throw new UnavailableItemException("Unavailable item chosen");
            }
        }
    }

    private void checkUltimateActionAvailability(StoryLevelPokemonDTO storyLevelPokemon) throws UnavailableItemException {
        if (storyLevelPokemon.getNormalAmt() < MIN_NORMAL_ACTIONS_BEFORE_ULTIMATE || storyLevelPokemon.getUltimateAmt() >= MAX_ULTIMATE_ACTIONS) {
            throw new UnavailableItemException("Unavailable item chosen");
        }
    }

    private List<Integer> getStoryLevelPokemonIndexes(List<StoryLevelPokemonDTO> allStoryLevelPokemons, UUID attackPlayerPokemonId, UUID defensePlayerPokemonId) throws NotFoundException, UnavailableItemException {
        Integer attackPlayerPokemonIndex = -1, defensePlayerPokemonIndex = -1;
        for (int i = 0; i < allStoryLevelPokemons.size(); i++) {
            if (allStoryLevelPokemons.get(i).getPlayerPokemon().getId().equals(attackPlayerPokemonId)) {
                attackPlayerPokemonIndex = i;
            }
            if (allStoryLevelPokemons.get(i).getPlayerPokemon().getId().equals(defensePlayerPokemonId)) {
                defensePlayerPokemonIndex = i;
            }
        }
        if (attackPlayerPokemonIndex == -1 || defensePlayerPokemonIndex == -1) {
            throw new NotFoundException();
        }
        if (allStoryLevelPokemons.get(attackPlayerPokemonIndex).getPlayerPokemon().getPlayerId()
                .equals(allStoryLevelPokemons.get(defensePlayerPokemonIndex).getPlayerPokemon().getPlayerId())
                || allStoryLevelPokemons.get(attackPlayerPokemonIndex).getHp() == 0
                || allStoryLevelPokemons.get(defensePlayerPokemonIndex).getHp() == 0) {
            throw new UnavailableItemException();
        }
        return List.of(attackPlayerPokemonIndex, defensePlayerPokemonIndex);
    }
}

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
import ru.kovalenko.pokemon_fight.repositories.StoryLevelProgressRepository;
import ru.kovalenko.pokemon_fight.repositories.StoryProgressRepository;
import ru.kovalenko.pokemon_fight.repositories.StoryRepository;
import ru.kovalenko.pokemon_fight.utils.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StoryService {

    public static final StoryProgressStatus NEW_STORY_PROGRESS_STATUS = StoryProgressStatus.NEW;
    public static final StoryProgressStatus GIVE_UP_STORY_PROGRESS_STATUS = StoryProgressStatus.LOOSE;
    public static final List<StoryProgressStatus> FINAL_STORY_PROGRESS_STATUS = List.of(StoryProgressStatus.LOOSE, StoryProgressStatus.WIN);

    public static final StoryLevelProgressStatus NEW_STORY_LEVEL_PROGRESS_STATUS = StoryLevelProgressStatus.NEW;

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
}

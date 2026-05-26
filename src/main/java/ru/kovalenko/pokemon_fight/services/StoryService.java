package ru.kovalenko.pokemon_fight.services;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.kovalenko.pokemon_fight.entities.Player;
import ru.kovalenko.pokemon_fight.entities.Story;
import ru.kovalenko.pokemon_fight.entities.StoryProgress;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.mappers.StoryMapper;
import ru.kovalenko.pokemon_fight.mappers.StoryProgressMapper;
import ru.kovalenko.pokemon_fight.model.StartStoryDTO;
import ru.kovalenko.pokemon_fight.model.StoryDTO;
import ru.kovalenko.pokemon_fight.model.StoryProgressDTO;
import ru.kovalenko.pokemon_fight.model.StoryProgressStatus;
import ru.kovalenko.pokemon_fight.repositories.StoryProgressRepository;
import ru.kovalenko.pokemon_fight.repositories.StoryRepository;
import ru.kovalenko.pokemon_fight.utils.PlayerRepositoryUtil;
import ru.kovalenko.pokemon_fight.utils.StoryProgressRepositoryUtil;
import ru.kovalenko.pokemon_fight.utils.StoryRepositoryUtil;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StoryService {

    public static final StoryProgressStatus NEW_STORY_PROGRESS_STATUS = StoryProgressStatus.NEW;
    public static final StoryProgressStatus GIVE_UP_STORY_PROGRESS_STATUS = StoryProgressStatus.LOOSE;

    private final PlayerRepositoryUtil playerRepositoryUtil;
    private final StoryRepository storyRepository;
    private final StoryProgressRepository storyProgressRepository;
    private final StoryRepositoryUtil storyRepositoryUtil;
    private final StoryProgressRepositoryUtil storyProgressRepositoryUtil;
    private final StoryMapper storyMapper;
    private final StoryProgressMapper storyProgressMapper;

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
                .build()));
    }

    public void giveUpStory(UUID storyProgressId) throws NotFoundException {
        StoryProgress storyProgress = storyProgressRepositoryUtil.getStoryProgressByStoryProgressId(storyProgressId);
        storyProgress.setStatus(GIVE_UP_STORY_PROGRESS_STATUS);
        storyProgressRepository.save(storyProgress);
    }
}

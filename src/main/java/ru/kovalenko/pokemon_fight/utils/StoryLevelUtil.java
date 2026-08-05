package ru.kovalenko.pokemon_fight.utils;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.bootstrap.StoryDataProcess;
import ru.kovalenko.pokemon_fight.bootstrap.validator.LevelValidator;
import ru.kovalenko.pokemon_fight.entities.Player;
import ru.kovalenko.pokemon_fight.entities.PlayerPokemon;
import ru.kovalenko.pokemon_fight.entities.Pokemon;
import ru.kovalenko.pokemon_fight.mappers.PlayerPokemonMapper;
import ru.kovalenko.pokemon_fight.model.LevelCharacterDTO;
import ru.kovalenko.pokemon_fight.model.PokemonType;
import ru.kovalenko.pokemon_fight.repositories.PlayerPokemonRepository;
import ru.kovalenko.pokemon_fight.repositories.PlayerRepository;
import ru.kovalenko.pokemon_fight.repositories.PokemonRepository;
import ru.kovalenko.pokemon_fight.services.GameService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class StoryLevelUtil {

    private final StoryDataProcess storyDataProcess;
    private final PokemonRepository pokemonRepository;
    private final PlayerRepository playerRepository;
    private final PlayerPokemonRepository playerPokemonRepository;
    private final PlayerPokemonMapper playerPokemonMapper;

    public String getViewStoryLevelName(String storyLevelName) {
        return getStoryLevelProperty(storyLevelName, LevelValidator.LEVEL_NAME_PROPERTY);
    }

    public String getStoryLevelLocation(String storyLevelName) {
        return getStoryLevelProperty(storyLevelName, LevelValidator.LEVEL_LOCATION_PROPERTY);
    }

    public Integer getStoryLevelCoin(String storyLevelName) {
        return Integer.parseInt(getStoryLevelProperty(storyLevelName, LevelValidator.LEVEL_COIN_PROPERTY));
    }

    public Integer getStoryLevelScore(String storyLevelName) {
        return Integer.parseInt(getStoryLevelProperty(storyLevelName, LevelValidator.LEVEL_SCORE_PROPERTY));
    }

    public List<LevelCharacterDTO> getStoryLevelCharacters(String storyLevelName) {
        List<LevelCharacterDTO> characters = new ArrayList<>();
        String[] characterList = getStoryLevelProperty(storyLevelName, LevelValidator.LEVEL_CHARACTER_PROPERTY).split(",");
        Player computer = playerRepository.findByNickname(GameService.COMPUTER_NICKNAME);
        for (String character : characterList) {
            PokemonType pokemonType = PokemonType.valueOf(getStoryLevelProperty(storyLevelName,
                    "level." + character + "." + LevelValidator.LEVEL_CHARACTER_TYPE_PROPERTY));
            Pokemon pokemon = pokemonRepository.findByPokemonType(pokemonType);
            String pokemonName = getStoryLevelProperty(storyLevelName,
                    "level." + character + "." + LevelValidator.LEVEL_CHARACTER_NAME_PROPERTY);
            Optional<PlayerPokemon> existPokemon = playerPokemonRepository.findByNameAndPlayerAndPokemonAndStoryFlg(pokemonName, computer, pokemon, true);
            LevelCharacterDTO newCharacterDTO = new LevelCharacterDTO();
            newCharacterDTO.setPlayerPokemon(playerPokemonMapper.playerPokemonToPlayerPokemonDTO(existPokemon.get()));
            newCharacterDTO.setStartPhrase(getStoryLevelProperty(storyLevelName,
                    "level." + character + "." + LevelValidator.LEVEL_CHARACTER_START_PHRASE_PROPERTY));
            newCharacterDTO.setFinishWinPhrase(getStoryLevelProperty(storyLevelName,
                    "level." + character + "." + LevelValidator.LEVEL_CHARACTER_FINISH_WIN_PHRASE_PROPERTY));
            newCharacterDTO.setFinishFailPhrase(getStoryLevelProperty(storyLevelName,
                    "level." + character + "." + LevelValidator.LEVEL_CHARACTER_FINISH_FAIL_PHRASE_PROPERTY));
            characters.add(newCharacterDTO);
        }
        return characters;
    }

    private String getStoryLevelProperty(String storyLevelName, String property) {
        return storyDataProcess.getLevelPropertiesList().stream()
                .filter(story -> story.getProperty(StoryDataProcess.LEVEL_FILENAME_PROPERTY).equals(storyLevelName))
                .map(story -> story.getProperty(property))
                .findFirst()
                .orElseThrow();
    }
}

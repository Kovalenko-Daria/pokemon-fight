package ru.kovalenko.pokemon_fight.controllers;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import ru.kovalenko.pokemon_fight.entities.Player;
import ru.kovalenko.pokemon_fight.model.PlayerDTO;
import ru.kovalenko.pokemon_fight.repositories.PlayerRepository;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class PlayerControllerIntegrationTest {

    @Autowired
    PlayerController playerController;

    @Autowired
    PlayerRepository playerRepository;

    @Test
    void testGetPlayerById() {
        Player player = playerRepository.findAll().getFirst();
        PlayerDTO playerDTO = playerController.getPlayerById(player.getId());
        assertNotNull(playerDTO);
    }

    @Test
    void testGetPlayerByNickname() {
        Player player = playerRepository.findAll().getFirst();
        PlayerDTO nickNamePlayerDTO = PlayerDTO.builder().nickname(player.getNickname()).build();
        PlayerDTO playerDTO = playerController.getPlayerByNickname(nickNamePlayerDTO);
        assertNotNull(playerDTO);
        assertEquals(nickNamePlayerDTO.getNickname(), playerDTO.getNickname());
    }

    @Rollback
    @Transactional
    @Test
    void testRegisterPlayer() {
        PlayerDTO playerDTO = PlayerDTO.builder().nickname("testUser").build();
        ResponseEntity<PlayerDTO> createdPlayer = playerController.postPlayer(playerDTO);
        assertTrue(createdPlayer.hasBody());
        assertEquals(playerDTO.getNickname(), createdPlayer.getBody().getNickname());
        assertEquals("http://localhost:8080" + PlayerController.PLAYER_PATH + "/" + createdPlayer.getBody().getId(), createdPlayer.getHeaders().getLocation().toString());
        assertNotNull(playerController.getPlayerById(createdPlayer.getBody().getId()));
    }

}
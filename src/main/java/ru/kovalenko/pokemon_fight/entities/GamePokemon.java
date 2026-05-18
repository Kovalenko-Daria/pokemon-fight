package ru.kovalenko.pokemon_fight.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.model.PokemonType;

import java.util.UUID;

@Data
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GamePokemon {
    @ManyToOne
    @JoinColumn(name = "id")
    private Game game;

    @ManyToOne
    @JoinColumn(name = "player_pokemon_id")
    private PlayerPokemon playerPokemon;

    private Integer hp;
}

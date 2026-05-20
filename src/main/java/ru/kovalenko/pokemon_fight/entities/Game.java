package ru.kovalenko.pokemon_fight.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcType;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;
import org.hibernate.type.SqlTypes;
import ru.kovalenko.pokemon_fight.model.GamePokemonDTO;
import ru.kovalenko.pokemon_fight.model.GameStatus;
import ru.kovalenko.pokemon_fight.model.GameType;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Entity
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Game {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "status", columnDefinition = "gamestatus")
    private GameStatus status;

    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "type", columnDefinition = "gametype")
    private GameType type;

    @ManyToOne
    @JoinColumn(name = "winner_player_id")
    private Player winnerPlayer;

    private Integer size;

    @JdbcTypeCode(SqlTypes.JSON)
    private List<GamePokemonDTO> gamePokemonList = new ArrayList<>();
    ;
}

package ru.kovalenko.pokemon_fight.entities;

import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;
import ru.kovalenko.pokemon_fight.model.StoryProgressStatus;

import java.util.UUID;

@Entity
@Getter
public class Story {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private String storyName;
    private Integer version;
    private Boolean availability;
    private String hashSum;
}

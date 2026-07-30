package ru.kovalenko.pokemon_fight.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcType;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;
import org.hibernate.type.SqlTypes;
import ru.kovalenko.pokemon_fight.model.StoryProgressStatus;

import java.util.List;
import java.util.UUID;

@Entity
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Story {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private String storyName;
    private Integer version;
    private Boolean availability;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(columnDefinition = "UUID[]")
    private List<UUID> storyLevelList;
    
    private String hashSum;
}

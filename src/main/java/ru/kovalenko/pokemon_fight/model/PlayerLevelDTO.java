package ru.kovalenko.pokemon_fight.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Data
@Builder
public class PlayerLevelDTO {
    private UUID id;
    private Integer number;
    private Integer startScore;
}

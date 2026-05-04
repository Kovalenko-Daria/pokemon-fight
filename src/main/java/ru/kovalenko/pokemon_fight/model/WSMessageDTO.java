package ru.kovalenko.pokemon_fight.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WSMessageDTO {
    private WSMessageType type;
    private WSDTO data;
}

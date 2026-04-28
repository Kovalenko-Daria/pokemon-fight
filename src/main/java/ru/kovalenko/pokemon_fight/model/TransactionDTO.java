package ru.kovalenko.pokemon_fight.model;

import lombok.Data;

import java.util.UUID;

@Data
public class TransactionDTO {
    private UUID id;

    private Integer payAmt;

    private TransactionType type;
}

package ru.kovalenko.pokemon_fight.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;

import java.util.UUID;

@Data
@Getter
@Setter
public class BuyTransactionDTO {
    private UUID id;

    private Integer payAmt;

    private TransactionType type;
}

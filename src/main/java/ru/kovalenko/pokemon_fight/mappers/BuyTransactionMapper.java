package ru.kovalenko.pokemon_fight.mappers;

import ru.kovalenko.pokemon_fight.entities.BuyTransaction;
import ru.kovalenko.pokemon_fight.model.BuyTransactionDTO;

public interface BuyTransactionMapper {

    BuyTransaction buyTransactionDTOToBuyTransaction (BuyTransactionDTO buyTransactionDTO);

    BuyTransactionDTO buyTransactionToBuyTransactionDTO (BuyTransaction buyTransaction);
}

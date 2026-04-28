package ru.kovalenko.pokemon_fight.mappers;

import ru.kovalenko.pokemon_fight.entities.Transaction;
import ru.kovalenko.pokemon_fight.model.TransactionDTO;

public interface TransactionMapper {

    Transaction transactionDTOToTransaction (TransactionDTO transactionDTO);

    TransactionDTO transactionToTransactionDTO (Transaction transaction);
}

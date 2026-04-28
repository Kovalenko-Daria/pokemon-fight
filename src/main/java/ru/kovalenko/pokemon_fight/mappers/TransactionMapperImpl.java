package ru.kovalenko.pokemon_fight.mappers;

import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.Transaction;
import ru.kovalenko.pokemon_fight.model.TransactionDTO;

@Component
public class TransactionMapperImpl implements TransactionMapper {

    @Override
    public Transaction transactionDTOToTransaction(TransactionDTO transactionDTO) {
        if (transactionDTO == null) {
            return null;
        }
        Transaction transaction = new Transaction();
        transaction.setId(transactionDTO.getId());
        transaction.setPayAmt(transactionDTO.getPayAmt());
        transaction.setType(transactionDTO.getType());
        return transaction;
    }

    @Override
    public TransactionDTO transactionToTransactionDTO(Transaction transaction) {
        if (transaction == null) {
            return null;
        }
        TransactionDTO transactionDTO = new TransactionDTO();
        transactionDTO.setId(transaction.getId());
        transactionDTO.setPayAmt(transaction.getPayAmt());
        transactionDTO.setType(transaction.getType());
        return transactionDTO;
    }
}

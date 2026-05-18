package ru.kovalenko.pokemon_fight.utils;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.Transaction;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.repositories.TransactionRepository;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TransactionRepositoryUtil {
    private final TransactionRepository transactionRepository;

    public Transaction getTransactionByTransactionId(UUID transactionId) throws NotFoundException {
        return transactionRepository.findById(transactionId)
                .orElseThrow(NotFoundException::new);
    }
}

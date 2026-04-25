package ru.kovalenko.pokemon_fight.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kovalenko.pokemon_fight.entities.BuyTransaction;

import java.util.UUID;

public interface BuyTransactionRepository extends JpaRepository<BuyTransaction, UUID> {
}

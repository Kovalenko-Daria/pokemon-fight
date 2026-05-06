package ru.kovalenko.pokemon_fight.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import ru.kovalenko.pokemon_fight.services.PlayerServiceImpl;
import ru.kovalenko.pokemon_fight.services.ShopServiceImpl;

/**
 * Exception to handle situation when player does not have enough money to pay for item in shop.
 * @author da.d.kovalenko
 * @see ShopServiceImpl
 */
@ResponseStatus(value = HttpStatus.PAYMENT_REQUIRED, reason = "Not enough money")
public class NotEnoughMoneyException extends RuntimeException {
    public NotEnoughMoneyException() {
    }
}

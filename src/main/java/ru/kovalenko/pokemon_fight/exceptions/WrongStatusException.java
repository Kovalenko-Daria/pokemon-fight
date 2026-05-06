package ru.kovalenko.pokemon_fight.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import ru.kovalenko.pokemon_fight.services.PlayerServiceImpl;
import ru.kovalenko.pokemon_fight.services.ShopServiceImpl;

/**
 * Exception to handle returning back used item
 * @author da.d.kovalenko
 * @see ShopServiceImpl
 */

@ResponseStatus(value = HttpStatus.CONFLICT, reason = "Wrong status")
public class WrongStatusException extends RuntimeException {
    public WrongStatusException() {
    }
}

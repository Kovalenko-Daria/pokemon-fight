package ru.kovalenko.pokemon_fight.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import ru.kovalenko.pokemon_fight.services.GameService;

/**
 * Exception to handle invalid item chosen in game
 *
 * @author da.d.kovalenko
 * @see GameService
 */
@ResponseStatus(value = HttpStatus.FORBIDDEN)
public class UnavailableItemException extends LogicException {

    public UnavailableItemException() {
    }

    public UnavailableItemException(String message) {
        super(message);
    }
}

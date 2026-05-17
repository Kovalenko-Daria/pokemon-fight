package ru.kovalenko.pokemon_fight.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import ru.kovalenko.pokemon_fight.services.GameServiceImpl;
import ru.kovalenko.pokemon_fight.services.PlayerServiceImpl;

/**
 * Exception to handle invalid item chosen in game
 * @author da.d.kovalenko
 * @see GameServiceImpl
 */
public class UnavailableItemException extends LogicException {

    public UnavailableItemException(String message) {
        super(message);
    }
}

package ru.kovalenko.pokemon_fight.exceptions;

import ru.kovalenko.pokemon_fight.services.GameService;

/**
 * Exception to handle invalid item chosen in game
 * @author da.d.kovalenko
 * @see GameService
 */
public class UnavailableItemException extends LogicException {

    public UnavailableItemException(String message) {
        super(message);
    }
}

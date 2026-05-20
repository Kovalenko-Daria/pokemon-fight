package ru.kovalenko.pokemon_fight.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import ru.kovalenko.pokemon_fight.services.ShopService;

/**
 * Exception to handle returning back used item
 *
 * @author da.d.kovalenko
 * @see ShopService
 */

@ResponseStatus(value = HttpStatus.CONFLICT, reason = "Wrong status")
public class WrongAmountPokemonException extends LogicException {
}

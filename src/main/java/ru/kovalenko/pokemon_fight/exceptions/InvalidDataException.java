package ru.kovalenko.pokemon_fight.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import ru.kovalenko.pokemon_fight.services.PlayerService;

/**
 * Exception to handle invalid data by business logic
 *
 * @author da.d.kovalenko
 * @see PlayerService
 */
@ResponseStatus(value = HttpStatus.BAD_REQUEST, reason = "Bad data")
public class InvalidDataException extends LogicException {
}

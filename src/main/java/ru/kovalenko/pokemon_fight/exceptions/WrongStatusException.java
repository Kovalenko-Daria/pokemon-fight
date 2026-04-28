package ru.kovalenko.pokemon_fight.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.CONFLICT, reason = "Wrong status")
public class WrongStatusException extends RuntimeException {
    public WrongStatusException() {
    }

    public WrongStatusException(String message) {
        super(message);
    }
}

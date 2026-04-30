package ru.kovalenko.pokemon_fight.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

public class UnavailableItemException extends RuntimeException {

    public UnavailableItemException(String message) {
        super(message);
    }
}

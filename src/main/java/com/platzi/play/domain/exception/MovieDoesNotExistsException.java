package com.platzi.play.domain.exception;

public class MovieDoesNotExistsException extends RuntimeException {
    public MovieDoesNotExistsException(Long movieId) {
        super("La película con ID '" + movieId + "' no existe.");
    }
}

package com.platzi.play.web.exception;


import java.util.ArrayList;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.platzi.play.domain.exception.MovieAlreadyExistsException;
import com.platzi.play.domain.exception.MovieDoesNotExistsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
@RestControllerAdvice //le indicara a spring de que esta clase sera la encargada de capturar las excepciones ocurridas en la app
public class RestExceptionHadler {

    @ExceptionHandler(MovieAlreadyExistsException.class) //le indicara a spring que este metodo sera el encargado de capturar las excepciones de tipo MovieAlreadyExistsException
    public ResponseEntity<Error> handleException(MovieAlreadyExistsException ex) {
        Error error = new Error("Movie_Already_Exists", ex.getMessage());
        return ResponseEntity.badRequest( ).body(error);
    }

    @ExceptionHandler(MovieDoesNotExistsException.class) //le indicara a spring que este metodo sera el encargado de capturar las excepciones de tipo MovieDoesNotExistsException
    public ResponseEntity<Error> handleException(MovieDoesNotExistsException ex) {
        Error error = new Error("Movie_Does_Not_Exist", ex.getMessage());
        return ResponseEntity.status(404).body(error);
    }

    //manejador para excepciones de validacion
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<List<Error>> handleValidationException(MethodArgumentNotValidException ex) {
        List<Error> errors = new ArrayList<>();

        // Iterar sobre los errores de validación y agregarlos a la lista de errores
        ex.getBindingResult().getFieldErrors().forEach(fieldError -> {
            String fieldName = fieldError.getField();
            String errorMessage = fieldError.getDefaultMessage();
            errors.add(new Error(fieldName, errorMessage));
        });

        return ResponseEntity.badRequest().body(errors);
    }

    //manejar excepciones deconocidas
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Error> handleException(Exception ex) {
        Error error = new Error("Internal_Server_Error", "Ocurrió un error inesperado");
        return ResponseEntity.status(500).body(error);
    }
}

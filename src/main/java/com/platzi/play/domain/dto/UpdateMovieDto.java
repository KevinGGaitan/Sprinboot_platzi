package com.platzi.play.domain.dto;
import java.time.LocalDate;
import jakarta.validation.constraints.*;

// DTO (Data Transfer Object) para  actualizar la información de una película
public record UpdateMovieDto(
    @NotBlank(message = "El titulo es obligatorio")
    String title,

    @PastOrPresent(message = "La fecha de estreno debe ser una fecha pasada o presente")
    LocalDate releaseDate,

    @Min(value = 0, message = "El rating debe ser mayor o igual a 0")
    @Max (value = 5, message = "El rating debe ser menor o igual a 5")
    Double rating,
    
    Boolean state
) {

}

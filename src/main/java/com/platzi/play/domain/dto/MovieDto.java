package com.platzi.play.domain.dto;
import java.time.LocalDate;
import com.platzi.play.domain.Genre;
import jakarta.validation.constraints.*;

// DTO (Data Transfer Object) para representar la información de una película
public record MovieDto(
    Long id,
    @NotBlank(message = "El titulo es obligatorio")
    String title,

    @Min(value = 1, message = "La duración debe ser mayor a 0")
    Integer duration,

    @NotNull(message = "El género es obligatorio")
    Genre genre,

    @PastOrPresent(message = "La fecha de estreno debe ser una fecha pasada o presente")
    LocalDate releaseDate,

    @Min (value = 0, message = "El rating debe ser mayor o igual a 0")
    @Max (value = 5, message = "El rating debe ser menor o igual a 5")
    Double rating,
    Boolean state
) {

}

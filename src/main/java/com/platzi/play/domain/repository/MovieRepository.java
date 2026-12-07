package com.platzi.play.domain.repository;

import java.util.List;
import com.platzi.play.domain.dto.MovieDto;
import com.platzi.play.domain.dto.UpdateMovieDto;

// Repositorio para gestionar operaciones relacionadas con películas
public interface MovieRepository {
    //Metodos

    //Metodo para obtener todas las peliculas
    List<MovieDto> getAll();

    //Metodo para obtener una pelicula por id
    MovieDto getMovieById(Long id);

    //Metodo para crear una pelicula
    MovieDto createMovie(MovieDto movieDto);

    //Metodo para actualizar una pelicula
    MovieDto updateMovie(Long id, UpdateMovieDto updateMovieDto);

    //Metodo para eliminar una pelicula
    void deleteMovie(Long id);
}

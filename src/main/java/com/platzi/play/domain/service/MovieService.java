package com.platzi.play.domain.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.platzi.play.domain.dto.MovieDto;
import com.platzi.play.domain.dto.UpdateMovieDto;
import com.platzi.play.domain.repository.MovieRepository;

import dev.langchain4j.agent.tool.Tool;

// Servicio para gestionar operaciones relacionadas con películas
@Service
public class MovieService {
    //Inyección de dependencias del repositorio de películas
    private final MovieRepository movieRepository;
    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    //Metodos

    //Metodo para obtener todas las peliculas
    @Tool("Consulta todas las películas del catálogo para generar recomendaciones sin inventar títulos")
    public List<MovieDto> getAll() {
        return movieRepository.getAll();
    }

    //Metodo para obtener una pelicula por id
   
    public MovieDto getMovieById(Long id) {
        return movieRepository.getMovieById(id);
    }

    //Metodo para crear una pelicula
    public MovieDto createMovie(MovieDto movieDto) {
        // Lógica para crear una nueva película en la base de datos
        return movieRepository.createMovie(movieDto);
    }

    //Metodo para actualizar una pelicula
    public MovieDto updateMovie(Long id, UpdateMovieDto updateMovieDto) {
        return movieRepository.updateMovie(id, updateMovieDto);
    }

    //Metodo para eliminar una pelicula
    public void deleteMovie(Long id) {
        movieRepository.deleteMovie(id);
    }

}

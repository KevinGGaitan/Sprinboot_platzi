package com.platzi.play.web.controller;
import java.util.List;
import com.platzi.play.domain.dto.MovieDto;
import com.platzi.play.domain.dto.SuggestRequestDto;
import com.platzi.play.domain.dto.UpdateMovieDto;
import com.platzi.play.domain.service.MovieService;
import com.platzi.play.domain.service.PlatziPlayAiService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PutMapping;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

@RestController  //indica que se llamaran los endpoind de mmovie
@RequestMapping("/movies")  //indica que se llamaran los endpoind de mmovie
@Tag(name = "Movies", description = "Operaciones about movies of PlatziPlay")
public class MovieController {
  
    //inyección de dependencias del servicio de películas
    private final MovieService movieService;
    private final PlatziPlayAiService aiService;
    //constructor
    public MovieController(MovieService movieService, PlatziPlayAiService platziPlayAiService) {
        this.movieService = movieService;
        this.aiService = platziPlayAiService;
    }

    @GetMapping
    @Operation(summary = "Obtener todas las películas", description = "Retorna una lista con la información de todas las películas")
    //Metodo para retornar lista de movie dto para consultar todas laspeliculas
    public ResponseEntity<List<MovieDto>> getAll() {
        // Lógica para obtener todas las películas de la base de datos
        List<MovieDto> movieDtos = this.movieService.getAll();
        //si no se encontro peliculas
        if(movieDtos.isEmpty()){
            return ResponseEntity.noContent().build();
        }
        //si se encontro peliculas
        return ResponseEntity.ok(movieDtos);
    }

    
    @GetMapping("/{id}")
    @Operation(
        summary = "Obtener película por ID", 
        description = "Retorna la información de una película específica por su ID",
        responses = {
            @ApiResponse(
                responseCode = "200", 
                description = "Película encontrada", 
                content = @Content(
                    mediaType = "application/json", 
                    schema = @Schema(implementation = MovieDto.class)
                )
            ),
            @ApiResponse(
                responseCode = "404", 
                description = "Película no encontrada",
                content = @Content( //sin contenido
                    mediaType = "application/json"
                )
            )
        }
    )  
    //Metodo para retornar una pelicula por id
    public ResponseEntity<MovieDto> getMovieById(@Parameter(description = "ID de la película a recuperar", example = "1") @PathVariable("id") Long id) {
        // Lógica para obtener una película por su ID de la base de datos
        MovieDto movieDto = this.movieService.getMovieById(id);
        
        //si no se encontro la pelicula
        if(movieDto == null){
            return ResponseEntity.notFound().build();
        }
        //si se encontro la pelicula
        return ResponseEntity.ok(movieDto);
    }

    //Metodo para publicar sugerencia de la AI
    @PostMapping("/suggest")
    public ResponseEntity<String> generateMoviesSuggestion(@RequestBody SuggestRequestDto suggestRequestDto) {
        // Lógica para generar sugerencias de películas según el mensaje del usuario
        String suggestion = this.aiService.generateMoviesSuggestion(suggestRequestDto.userPreferences());
        return ResponseEntity.ok(suggestion);
    }

    @PostMapping
    //Metodo para crear una pelicula
    public ResponseEntity<MovieDto> createMovie(@RequestBody @Valid MovieDto movieDto) {
        // Lógica para crear una nueva película en la base de datos
        MovieDto createdMovie = this.movieService.createMovie(movieDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdMovie);
    }
     
    //metodo para actualizar infomacion de la peliucula
    @PutMapping("/{id}")
    public ResponseEntity<MovieDto> updateMovie(@Parameter(description = "ID de la película a actualizar", example = "1") @PathVariable("id") Long id, @RequestBody @Valid UpdateMovieDto updateMovieDto) {
        // Lógica para actualizar la información de una película en la base de datos
        MovieDto updatedMovie = this.movieService.updateMovie(id, updateMovieDto);
        return ResponseEntity.ok(updatedMovie);
    }

    //metodo para eleiminar pelicula
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMovie(@Parameter(description = "ID de la película a eliminar", example = "1") @PathVariable("id") Long id) {
        // Lógica para eliminar una película de la base de datos
        this.movieService.deleteMovie(id);
        return ResponseEntity.ok().build();
    }
}

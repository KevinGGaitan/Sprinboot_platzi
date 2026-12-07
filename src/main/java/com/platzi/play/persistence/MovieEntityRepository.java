package com.platzi.play.persistence;

import java.util.List;

import org.springframework.stereotype.Repository;
import com.platzi.play.domain.dto.MovieDto;
import com.platzi.play.domain.dto.UpdateMovieDto;
import com.platzi.play.domain.exception.MovieAlreadyExistsException;
import com.platzi.play.domain.exception.MovieDoesNotExistsException;
import com.platzi.play.domain.repository.MovieRepository;
import com.platzi.play.persistence.crud.CrudMovieEntity;
import com.platzi.play.persistence.entity.MovieEntity;
import com.platzi.play.persistence.mapper.MovieMapper;

// Implementación del repositorio de películas utilizando JPA y MapStruct
@Repository
public class MovieEntityRepository implements MovieRepository {

    //Inyección de dependencias del repositorio de películas y del mapper
    private final CrudMovieEntity crudMovieEntity;
    private final MovieMapper movieMapper;
    public MovieEntityRepository(CrudMovieEntity crudMovieEntity, MovieMapper movieMapper) {
        this.crudMovieEntity = crudMovieEntity;
        this.movieMapper = movieMapper;
    }
    //Metodos

    //metodo para obtener todas las peliculas
    @Override
    public List<MovieDto> getAll() {
        // Lógica para obtener todas las películas de la base de datos
        return this.movieMapper.toDto(this.crudMovieEntity.findAll());
    }
    
    //metodo para obtener una pelicula por id
    @Override
    public MovieDto getMovieById(Long id) {
        // Lógica para obtener una película por su ID de la base de datos
        MovieEntity movieEntity = this.crudMovieEntity.findById(id).orElse(null);
        return this.movieMapper.toDto(movieEntity);
    }


//metodo para crear una pelicula
    @Override
    public MovieDto createMovie(MovieDto movieDto) {
        //verificar quie el titulo no exista en la BD
        if(this.crudMovieEntity.findFirstByTitulo(movieDto.title()) != null){
            throw new MovieAlreadyExistsException(movieDto.title());
        }
        // Lógica para crear una nueva película en la base de datos
        MovieEntity movieEntity = this.movieMapper.toEntity(movieDto);
        MovieEntity savedMovieEntity = this.crudMovieEntity.save(movieEntity);
        return this.movieMapper.toDto(savedMovieEntity);
    }

    //Metodo para actualizar una pelicula
  @Override
    public MovieDto updateMovie(Long id, UpdateMovieDto updateMovieDto) {
        //verificar que no intenten eliminar uan peliucula que no exista
        if (this.crudMovieEntity.findById(id).orElse(null) == null) {
            throw new MovieDoesNotExistsException(id);
        }
        MovieEntity movieEntity = this.crudMovieEntity.findById(id).orElse(null);

        if (movieEntity == null) {
            return null;
        }

        this.movieMapper.updateEntity(updateMovieDto, movieEntity);

        MovieEntity updatedMovieEntity = this.crudMovieEntity.save(movieEntity);
        return this.movieMapper.toDto(updatedMovieEntity);
    }

    //metodo para eliminar una pelicula
  @Override
  public void deleteMovie(Long id) {
    //verificar que no intenten eliminar uan peliucula que no exista
    if (this.crudMovieEntity.findById(id).orElse(null) == null) {
        throw new MovieDoesNotExistsException(id);
    }
       // Lógica para eliminar una película de la base de datos
        this.crudMovieEntity.deleteById(id);
    }
}



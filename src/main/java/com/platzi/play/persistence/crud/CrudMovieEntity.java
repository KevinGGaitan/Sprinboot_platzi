package com.platzi.play.persistence.crud;

import org.springframework.data.repository.CrudRepository;

import com.platzi.play.persistence.entity.MovieEntity;

public interface CrudMovieEntity extends CrudRepository<MovieEntity, Long> {
        //Recibe el nombre de la entidad y el tipo de dato de su clave primaria

        //Podemos hacer operaciones como:
        //
        //Guardar, guardar lista, busar por clave primaria, buscar todos, buscar por lista de claves primarias,
        //  eliminar por clave primaria, eliminar por entidad, eliminar lista de entidades, eliminar todas las entidades
        //

        MovieEntity findFirstByTitulo(String titulo); //Metodo para buscar una pelicula por su titulo
}

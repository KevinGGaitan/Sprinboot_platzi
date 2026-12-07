package com.platzi.play.persistence.mapper;

import java.util.List;

import org.mapstruct.BeanMapping;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.platzi.play.domain.dto.MovieDto;
import com.platzi.play.domain.dto.UpdateMovieDto;
import com.platzi.play.persistence.entity.MovieEntity;

// Mapper de MapStruct para mapear entre MovieEntity y MovieDto
@Mapper(componentModel = "spring", uses = {GenreMapper.class, StateMapper.class}) 
public interface MovieMapper {

    @Mapping (source = "titulo", target = "title")
    @Mapping (source = "duracion", target = "duration")
    @Mapping (source = "genero", target = "genre", qualifiedByName = "stringToGenre")
    @Mapping (source = "fechaEstreno", target = "releaseDate")
    @Mapping (source = "clasificacion", target = "rating")
    @Mapping (source = "estado", target = "state", qualifiedByName = "stringToBoolean")
    MovieDto toDto(MovieEntity entity);

    //metodo para retrnar listas de DTOs
    List<MovieDto> toDto(Iterable<MovieEntity> entities);

    //metodo para mapear de DTO a Entity
    @InheritInverseConfiguration 
    @Mapping (source = "genre", target = "genero", qualifiedByName = "genreToString")
    @Mapping (source = "state", target = "estado", qualifiedByName = "booleanToString")
    MovieEntity toEntity(MovieDto dto);

    @BeanMapping(ignoreByDefault = true, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(source = "title", target = "titulo")
    @Mapping(source = "releaseDate", target = "fechaEstreno")
    @Mapping(source = "rating", target = "clasificacion")
    @Mapping(source = "state", target = "estado", qualifiedByName = "booleanToString")
    void updateEntity(UpdateMovieDto dto, @MappingTarget MovieEntity entity);
}

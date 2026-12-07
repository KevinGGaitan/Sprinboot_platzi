package com.platzi.play.persistence.mapper;

import org.mapstruct.Named;

import com.platzi.play.domain.Genre;

// Clase para mapear entre el tipo de dato String y el enum Genre
public class GenreMapper {
   
   //Metodo para convertir un String a un objeto Genre

   @Named("stringToGenre") // Anotación para indicar que este método es un mapeador de String a Genre
    public static Genre stringToGenre(String genre) {
        if (genre == null) {
            return null;
        }
        return switch (genre.toUpperCase()) {
            case "ACCION" -> Genre.ACTION;
            case "COMEDIA" -> Genre.COMEDY;
            case "DRAMA" -> Genre.DRAMA;
            case "ANIMADA" -> Genre.ANIMATED;
            case "TERROR" -> Genre.HORROR;
            case "CIENCIA_FICCION" -> Genre.SCI_FI;
            default -> throw new IllegalArgumentException("Unknown genre: " + genre);
        };
    }

    //Metodo para convertir un Genre a un objeto string
    @Named("genreToString")
    public static String genreToString(Genre genre) {
        if (genre == null) {
            return null;
        }
        return switch (genre) {
            case ACTION -> "ACCION";
            case COMEDY -> "COMEDIA";
            case DRAMA -> "DRAMA";
            case ANIMATED -> "ANIMADA";
            case HORROR -> "TERROR";
            case SCI_FI -> "CIENCIA_FICCION";
            default -> throw new IllegalArgumentException("Unknown genre: " + genre);
        };
    }
}

package com.platzi.play.persistence.mapper;
import org.mapstruct.Named;

// Clase para mapear entre el tipo de dato String y el objeto Boolean
public class StateMapper{
    private StateMapper() {
        /* This utility class should not be instantiated */
    }


    //metodo para convertir de String a objeto Booleans
    @Named("stringToBoolean")
    public static Boolean stringToBoolean(String estado){
        if (estado == null) {
            throw new IllegalArgumentException("State cannot be null");
        }
        
        return switch (estado.toUpperCase()) {
            case "D" -> true;
            case "N" -> false;
            default -> throw new IllegalArgumentException("Unknown state: " + estado);
        };
    } 
    
    @Named("booleanToString")
    public static String booleanToString(Boolean state) {
        if (state == null) {
         return null;
        }
        return state ? "D" : "N";
    }
}

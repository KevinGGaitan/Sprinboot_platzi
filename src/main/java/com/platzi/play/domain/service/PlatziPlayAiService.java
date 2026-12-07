package com.platzi.play.domain.service;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;

import org.springframework.beans.factory.annotation.Value;

@AiService
public interface PlatziPlayAiService {

    @UserMessage("""
            Genera un saludo de bienvenida a la plataforma de Gestion de Peliculas {plattform}.
            Usa menos de 120 caracteres y hazlo con el estilo de Platzi.
            """)
    String generateResponse(@Value("${plattform}") String plattform);

    //Metodo para generar sugerencias de peliculas segun los gustos del usuario
    @SystemMessage("""
            Eres un experto en cine y entretenimiento. Tu tarea es generar sugerencias personalizada segun los gustos del ususario.
            Debes remoendar maximo 3 peliculas.
            No incluir peliculas que no esten en la base de datos.
            """)
    String generateMoviesSuggestion(@UserMessage String userMessage);
}

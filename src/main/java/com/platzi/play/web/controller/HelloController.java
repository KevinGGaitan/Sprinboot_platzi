package com.platzi.play.web.controller;

import org.springframework.web.bind.annotation.RestController;

import com.platzi.play.domain.service.PlatziPlayAiService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.beans.factory.annotation.Value;

@RestController // Esta anotación indica que esta clase es un controlador peticiones HTTP
public class HelloController {

    private final PlatziPlayAiService aiService;
    private final String plattform;

    public HelloController(PlatziPlayAiService aiService, @Value("${spring.application.name}") String plattform) {
        this.aiService = aiService;
        this.plattform = plattform;
    }

    @GetMapping("/hello") // Esta anotación indica que este método es un endpoint de Spring
    public String hello() {
        return this.aiService.generateResponse(this.plattform);
    }

}

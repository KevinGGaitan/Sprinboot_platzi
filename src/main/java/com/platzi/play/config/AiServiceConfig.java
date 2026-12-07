package com.platzi.play.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import dev.langchain4j.service.tool.ToolArgumentsErrorHandler;
import dev.langchain4j.service.tool.ToolExecutionErrorHandler;

@Configuration
public class AiServiceConfig {

    @Bean
    public ToolArgumentsErrorHandler toolArgumentsErrorHandler() {
        // Permite que la IA corrija los argumentos de una herramienta.
        return ToolArgumentsErrorHandler.sendExceptionMessageToLlm();
    }

    @Bean
    public ToolExecutionErrorHandler toolExecutionErrorHandler() {
        // Solo los errores marcados como seguros pueden enviarse a la IA.
        return ToolExecutionErrorHandler.failInvocationUnlessVisibleToLlm();
    }
}

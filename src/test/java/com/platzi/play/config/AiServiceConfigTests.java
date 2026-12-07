package com.platzi.play.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Test;

import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.exception.ToolErrorVisibleToLlm;
import dev.langchain4j.invocation.InvocationContext;
import dev.langchain4j.service.tool.ToolErrorContext;

class AiServiceConfigTests {

    private final AiServiceConfig config = new AiServiceConfig();
    private final ToolErrorContext context = ToolErrorContext.builder()
            .toolExecutionRequest(ToolExecutionRequest.builder().name("getAll").arguments("{}").build())
            .invocationContext(mock(InvocationContext.class))
            .build();

    @Test
    void argumentsErrorsAreSentToTheLlmForCorrection() {
        var error = new IllegalArgumentException("El ID debe ser un número.");

        var result = config.toolArgumentsErrorHandler().handle(error, context);

        assertEquals(error.getMessage(), result.text());
    }

    @Test
    void internalExecutionErrorsFailTheInvocation() {
        var error = new IllegalStateException("Detalle interno de la base de datos");

        assertThrows(IllegalStateException.class,
                () -> config.toolExecutionErrorHandler().handle(error, context));
    }

    @Test
    void explicitlySafeExecutionErrorsAreSentToTheLlm() {
        var message = "No existe una película con ese ID.";
        var error = ToolErrorVisibleToLlm.from(message);

        var result = config.toolExecutionErrorHandler().handle(error, context);

        assertEquals(message, result.text());
    }
}

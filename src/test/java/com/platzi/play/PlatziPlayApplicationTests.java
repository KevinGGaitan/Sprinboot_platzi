package com.platzi.play;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;

import dev.langchain4j.service.tool.ToolArgumentsErrorHandler;
import dev.langchain4j.service.tool.ToolExecutionErrorHandler;

@SpringBootTest
@ActiveProfiles("test")
class PlatziPlayApplicationTests {

	@Autowired
	private ToolArgumentsErrorHandler toolArgumentsErrorHandler;

	@Autowired
	private ToolExecutionErrorHandler toolExecutionErrorHandler;

	@Autowired
	private Environment environment;

	@Test
	void contextLoads() {
		assertNotNull(toolArgumentsErrorHandler);
		assertNotNull(toolExecutionErrorHandler);
		assertFalse(environment.getRequiredProperty("spring.jpa.open-in-view", Boolean.class));
	}

}

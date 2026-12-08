package com.uargflow;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DotenvStartupTest {

    @Test
    void cargaDotenvAntesDeInicializarLogging(@TempDir Path directorio) throws IOException {
        Files.writeString(directorio.resolve(".env"), "UARGFLOW_TEST_LOG_LEVEL=DEBUG\n");
        String anterior = System.getProperty("springdotenv.directory");
        System.setProperty("springdotenv.directory", directorio.toString());

        try (var contexto = new SpringApplicationBuilder(ConfiguracionMinima.class)
                .web(WebApplicationType.NONE)
                .properties("spring.config.location=classpath:/dotenv-test.yml")
                .run()) {
            assertEquals("DEBUG", contexto.getEnvironment().getProperty("UARGFLOW_TEST_LOG_LEVEL"));
        } finally {
            if (anterior == null) {
                System.clearProperty("springdotenv.directory");
            } else {
                System.setProperty("springdotenv.directory", anterior);
            }
        }
    }

    @Configuration(proxyBeanMethods = false)
    static class ConfiguracionMinima {
    }
}

package br.com.alura.challenge_LiterAlura.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Documentação interativa em /api/docs. */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI documentacao() {
        return new OpenAPI().info(new Info().title("LiterAlura").version("1.0").description("Catálogo de livros em domínio público, com dados da Gutendex e da Open Library."));
    }
}

package br.com.alura.challenge_LiterAlura.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import java.io.IOException;

/**
 * Entrega o frontend já compilado (pasta static).
 * Uma rota do React, como /sobre, não é um arquivo: nesse caso devolve o index.html.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .resourceChain(true)
                .addResolver(new PathResourceResolver() {
                    @Override
                    protected Resource getResource(String caminho, Resource pasta) throws IOException {
                        Resource arquivo = super.getResource(caminho, pasta);
                        boolean rotaDoFront = !caminho.startsWith("api") && !caminho.contains(".");
                        if (arquivo != null || !rotaDoFront) return arquivo;
                        Resource index = new ClassPathResource("/static/index.html");
                        return index.exists() ? index : null;
                    }
                });
    }
}

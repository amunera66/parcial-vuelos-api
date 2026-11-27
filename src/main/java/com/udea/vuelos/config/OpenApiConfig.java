package com.udea.vuelos.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI vuelosOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Vuelos API - Aeropuerto José María Córdova (MDE)")
                .version("1.0.0")
                .description("""
                        API REST para consultar y programar vuelos del Aeropuerto Internacional José María Córdova \
                        (Rionegro, Antioquia). Todas las operaciones exigen el header X-API-VERSION (1 o 2). \
                        La versión 2 de los vuelos agrega duracionMinutos y la aerolínea anidada. \
                        Las respuestas usan HAL (HATEOAS) y las consultas se cachean en Redis por 60 segundos.""")
                .license(new License().name("Uso académico - Arquitectura de Software UdeA")));
    }
}

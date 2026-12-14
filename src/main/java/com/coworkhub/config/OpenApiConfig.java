package com.coworkhub.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.models.GroupedOpenApi;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

/**
 * Modulo 06: Swagger UI con grupos, descripciones, respuestas de error y boton Authorize.
 * La UI se publica en /doc/swagger-ui.html y la especificacion en /v3/api-docs.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI coworkHubOpenApi() {
        Schema<?> errorSchema = new Schema<>()
                .description("Cuerpo de error unico de la API: {error, codigo, timestamp}")
                .addProperty("error", new Schema<>().type("string").example("La sala ya esta reservada en ese horario"))
                .addProperty("codigo", new Schema<>().type("string").example("RN-01"))
                .addProperty("timestamp", new Schema<>().type("string").format("date-time")
                        .example("2030-06-03T13:00:00Z"));

        return new OpenAPI()
                .info(new Info()
                        .title("CoWorkHub API")
                        .version("1.0.0")
                        .description("Gestion de una red de coworking: sedes, salas, planes de membresia, "
                                + "miembros y reservas. Autenticacion con JWT (60 minutos) "
                                + "obtenido en POST /auth/login."))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Token JWT devuelto por POST /auth/login"))
                        .addSchemas("ErrorResponse", errorSchema))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }

    @Bean
    public OpenApiCustomizer respuestasDeError() {
        return openApi -> {
            if (openApi.getPaths() == null) {
                return;
            }
            Map<String, String> descripciones = Map.of(
                    "400", "Datos faltantes o con formato invalido",
                    "401", "Sin token, o con un token alterado o vencido",
                    "403", "El usuario no tiene permiso para esta operacion",
                    "404", "El recurso no existe",
                    "409", "Se viola una regla de negocio (RN-xx) o hay un duplicado");
            for (var pathItem : openApi.getPaths().values()) {
                pathItem.readOperations().forEach(operation -> agregarRespuestas(operation, descripciones));
            }
        };
    }

    private void agregarRespuestas(Operation operation, Map<String, String> descripciones) {
        descripciones.forEach((codigo, descripcion) -> operation.getResponses().addApiResponse(codigo,
                new ApiResponse()
                        .description(descripcion)
                        .content(new Content().addMediaType("application/json",
                                new MediaType().schema(new Schema<>()
                                        .$ref("#/components/schemas/ErrorResponse"))))));
    }

    @Bean
    public GroupedOpenApi grupCatalogos() {
        return GroupedOpenApi.builder()
                .group("catalogos")
                .displayName("Catalogos")
                .pathsToMatch("/api/sedes/**", "/api/salas/**", "/api/equipamientos/**",
                        "/api/servicios-adicionales/**", "/api/planes/**")
                .build();
    }

    @Bean
    public GroupedOpenApi grupoMiembros() {
        return GroupedOpenApi.builder()
                .group("miembros")
                .displayName("Miembros")
                .pathsToMatch("/api/miembros/**")
                .build();
    }

    @Bean
    public GroupedOpenApi grupoReservas() {
        return GroupedOpenApi.builder()
                .group("reservas")
                .displayName("Reservas y disponibilidad")
                .pathsToMatch("/api/reservas/**", "/api/disponibilidad")
                .build();
    }

    @Bean
    public GroupedOpenApi grupoAutenticacion() {
        return GroupedOpenApi.builder()
                .group("autenticacion")
                .displayName("Autenticacion y plataforma")
                .pathsToMatch("/auth/**", "/actuator/health")
                .build();
    }
}

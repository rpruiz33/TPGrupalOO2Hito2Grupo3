package com.example.hito2grupo3.configuration;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springdoc.core.customizers.OperationCustomizer;
import org.springdoc.core.properties.SwaggerUiConfigProperties;
import org.springdoc.core.properties.SwaggerUiOAuthProperties;
import org.springdoc.core.providers.ObjectMapperProvider;
import org.springdoc.webmvc.ui.SwaggerIndexPageTransformer;
import org.springdoc.webmvc.ui.SwaggerIndexTransformer;
import org.springdoc.webmvc.ui.SwaggerWelcomeCommon;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.resource.ResourceTransformerChain;
import org.springframework.web.servlet.resource.TransformedResource;

import com.example.hito2grupo3.controllers.api.FestivalRestController;
import com.example.hito2grupo3.entities.Festival;
import com.example.hito2grupo3.services.IFestivalService;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.examples.Example;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Configuración central de Swagger / OpenAPI 3 para la API REST del Hito 3.
 * Interfaz gráfica disponible en: /swagger-ui.html
 */
@Configuration
public class OpenApiConfig {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    @Bean
    public OpenAPI epicentroGourmetOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Epicentro Gourmet - API REST")
                        .description("Grupo 3 - Hito 3 - Orientación a Objetos II. "
                                + "Endpoints REST del sistema de gestión de festivales.")
                        .version("v1"));
    }

    /**
     * Personaliza el ejemplo del body de POST /api/v1/rentabilidad/calcular
     * usando fechas relativas al día de ejecución (siempre dentro del festival 1).
     * El festival 1 va de CURDATE()-10 a CURDATE()+15, así que tomamos ±5 días.
     */
    @Bean
    public OperationCustomizer rentabilidadEjemploCustomizer() {
        return (operation, handlerMethod) -> {
            String nombre = handlerMethod.getMethod().getName();
            if (!"calcularRentabilidad".equals(nombre)) {
                return operation;
            }

            LocalDate hoy = LocalDate.now();
            String desde = hoy.minusDays(5).format(FMT);
            String hasta = hoy.plusDays(5).format(FMT);

            String json = String.format("""
                    {
                      "festivalId": 1,
                      "unidadVentaId": 1,
                      "fechaDesde": "%s",
                      "fechaHasta": "%s"
                    }""", desde, hasta);

            if (operation.getRequestBody() != null) {
                Content content = operation.getRequestBody().getContent();
                if (content != null) {
                    MediaType mt = content.get("application/json");
                    if (mt == null) {
                        mt = new MediaType();
                        content.addMediaType("application/json", mt);
                    }
                    mt.getExamples().clear();
                    mt.addExamples("Cálculo de rentabilidad", new Example().value(json));
                }
            }
            return operation;
        };
    }

    /**
     * Convierte el parámetro "nombre" de GET /api/v1/festivales en un selector (enum)
     * con los nombres de los festivales disponibles en la base de datos.
     */
    @Bean
    public OperationCustomizer festivalNombreSelectCustomizer(
            ObjectProvider<IFestivalService> festivalServiceProvider) {
        return (operation, handlerMethod) -> {
            if (!FestivalRestController.class.equals(handlerMethod.getBeanType())
                    || !"listarFestivales".equals(handlerMethod.getMethod().getName())) {
                return operation;
            }

            IFestivalService festivalService = festivalServiceProvider.getIfAvailable();
            if (festivalService == null || operation.getParameters() == null) {
                return operation;
            }

            List<String> nombres = festivalService.listarTodos().stream()
                    .map(Festival::getNombre)
                    .filter(nombre -> nombre != null && !nombre.isBlank())
                    .map(String::trim)
                    .distinct()
                    .toList();

            if (nombres.isEmpty()) {
                return operation;
            }

            operation.getParameters().stream()
                    .filter(param -> "nombre".equals(param.getName()))
                    .findFirst()
                    .ifPresent(param -> {
                        @SuppressWarnings("unchecked")
                        Schema<String> schema = param.getSchema() != null
                                ? (Schema<String>) param.getSchema()
                                : new StringSchema();
                        schema.setEnum(nombres);
                        if (schema.getExample() != null) {
                            schema.setExample(null);
                            schema.setExampleSetFlag(false);
                        }
                        param.setSchema(schema);
                        if (param.getExample() != null) {
                            param.setExample(null);
                        }
                    });

            return operation;
        };
    }

    /**
     * Inyecta la hoja de estilos institucional de la UNLa en el index.html de Swagger UI.
     */
    @Bean
    public SwaggerIndexTransformer swaggerIndexTransformer(
            SwaggerUiConfigProperties swaggerUiConfig,
            SwaggerUiOAuthProperties swaggerUiOAuthConfig,
            SwaggerWelcomeCommon swaggerWelcomeCommon,
            ObjectMapperProvider objectMapperProvider) {
        return new SwaggerIndexPageTransformer(
                swaggerUiConfig, swaggerUiOAuthConfig, swaggerWelcomeCommon, objectMapperProvider) {
            @Override
            public Resource transform(
                    HttpServletRequest request,
                    Resource resource,
                    ResourceTransformerChain transformerChain) throws IOException {
                Resource transformed = super.transform(request, resource, transformerChain);
                if (resource.getFilename() != null && resource.getFilename().equals("index.html")) {
                    String html = new String(transformed.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
                    String link = "<link rel=\"stylesheet\" type=\"text/css\" href=\"/css/swagger-unla.css\" />";
                    if (!html.contains("/css/swagger-unla.css")) {
                        html = html.replace("</head>", link + "\n</head>");
                    }
                    return new TransformedResource(resource, html.getBytes(StandardCharsets.UTF_8));
                }
                return transformed;
            }
        };
    }
}

package com.example.hito2grupo3.configuration;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springdoc.core.customizers.OperationCustomizer;
import org.springdoc.core.customizers.OpenApiCustomizer;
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
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Configuración central de Swagger / OpenAPI 3 para la API REST del Hito 3.
 * Interfaz gráfica disponible en: /swagger-ui.html
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI epicentroGourmetOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Epicentro Gourmet - API REST")
                        .description("Grupo 3 - Hito 3 - Orientación a Objetos II. "
                                + "Endpoints REST del sistema de gestión de festivales.")
                        .version("v1"));
    }

    /** Presenta las reglas de validación del festival como descripciones legibles, no como regex. */
    @Bean
    public OpenApiCustomizer descripcionesAmigablesFestivalCustomizer() {
        return openApi -> {
            if (openApi.getComponents() != null && openApi.getComponents().getSchemas() != null) {
                Schema<?> festivalSchema = openApi.getComponents().getSchemas().get("FestivalDTO");
                describirCampoFestival(festivalSchema, "nombre",
                        "Ingresá un nombre de 3 a 100 caracteres. Se permiten letras, números, espacios y signos de puntuación habituales.");
                Schema<?> nombreSchema = obtenerPropiedad(festivalSchema, "nombre");
                if (nombreSchema != null) {
                    nombreSchema.setPattern(null);
                    nombreSchema.setMinLength(3);
                    nombreSchema.setMaxLength(100);
                }

                Schema<?> temporadaSchema = obtenerPropiedad(festivalSchema, "temporada");
                if (temporadaSchema != null) {
                    temporadaSchema.setPattern(null);
                    temporadaSchema.setMinLength(1);
                    temporadaSchema.setDescription(
                            "Seleccioná una estación: Invierno, Primavera, Verano u Otoño.");
                }

                Schema<?> unidadesSchema = obtenerPropiedad(festivalSchema, "unidadesVentaIds");
                if (unidadesSchema != null && unidadesSchema.getItems() != null) {
                    unidadesSchema.getItems().setMinimum(BigDecimal.ONE);
                    unidadesSchema.getItems().setDescription("ID entero positivo de una unidad existente y activa.");
                }

                Schema<?> liquidacionSchema = openApi.getComponents().getSchemas().get("LiquidacionRequestDTO");
                establecerMinimoPositivo(obtenerPropiedad(liquidacionSchema, "festivalId"));
                establecerMinimoPositivo(obtenerPropiedad(liquidacionSchema, "unidadVentaId"));
            }

            personalizarParametrosGet(openApi, "/api/v1/festivales", List.of("temporada", "estado"));
            personalizarParametrosGet(openApi, "/api/v1/liquidaciones", List.of("rol"));
        };
    }

    private Schema<?> obtenerPropiedad(Schema<?> esquema, String nombre) {
        if (esquema == null || esquema.getProperties() == null) {
            return null;
        }
        Object propiedad = esquema.getProperties().get(nombre);
        return propiedad instanceof Schema<?> schema ? schema : null;
    }

    private void describirCampoFestival(Schema<?> festivalSchema, String campo, String descripcion) {
        Schema<?> schema = obtenerPropiedad(festivalSchema, campo);
        if (schema != null) {
            schema.setDescription(descripcion);
        }
    }

    private void establecerMinimoPositivo(Schema<?> schema) {
        if (schema != null) {
            schema.setMinimum(BigDecimal.ONE);
            schema.setExclusiveMinimum(null);
        }
    }

    private void personalizarParametrosGet(OpenAPI openApi, String ruta, List<String> camposEnum) {
        if (openApi.getPaths() == null || openApi.getPaths().get(ruta) == null) {
            return;
        }
        Operation get = openApi.getPaths().get(ruta).getGet();
        if (get == null || get.getParameters() == null) {
            return;
        }

        get.getParameters().forEach(parametro -> {
            String nombre = parametro.getName();
            Schema<?> schema = parametro.getSchema();
            if (schema == null) {
                return;
            }
            if ("fechaDesde".equals(nombre) || "fechaHasta".equals(nombre)) {
                schema.setType("string");
                schema.setFormat(null);
                schema.setPattern("^\\d{2}-\\d{2}-\\d{4}$");
                schema.setMinLength(10);
                schema.setMaxLength(10);
                parametro.setDescription(parametro.getDescription()
                        + ". Formato obligatorio: dd-MM-yyyy (por ejemplo, 01-11-2026)."
                        + " Las fechas deben formar un rango válido.");
                parametro.setExample("01-11-2026");
            } else if (camposEnum.contains(nombre)) {
                // El enum ya limita los valores; no exponer una expresión regular interna.
                schema.setPattern(null);
            }
        });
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

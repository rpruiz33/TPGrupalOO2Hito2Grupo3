package com.example.hito2grupo3.configuration;

import java.io.IOException;
import java.math.BigDecimal;
<<<<<<< Updated upstream
=======
import java.math.RoundingMode;
>>>>>>> Stashed changes
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springdoc.core.customizers.OpenApiCustomizer;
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
import com.example.hito2grupo3.controllers.api.LiquidacionRestController;
import com.example.hito2grupo3.dto.FestivalDTO;
import com.example.hito2grupo3.dto.LiquidacionDTO;
import com.example.hito2grupo3.entities.Festival;
import com.example.hito2grupo3.services.IFestivalService;
import com.example.hito2grupo3.services.ILiquidacionService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.examples.Example;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.responses.ApiResponse;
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
     * Alinea el ejemplo de respuesta 201 de POST /api/v1/festivales con el siguiente ID real
     * y el mismo orden alfabético de propiedades que devuelve Jackson en tiempo de ejecución.
     */
    @Bean
    public OperationCustomizer festivalRespuestaEjemploCustomizer(
            ObjectProvider<IFestivalService> festivalServiceProvider,
            ObjectProvider<ObjectMapperProvider> objectMapperProvider) {
        return (operation, handlerMethod) -> {
            if (!FestivalRestController.class.equals(handlerMethod.getBeanType())
                    || !"crearFestival".equals(handlerMethod.getMethod().getName())
                    || operation.getResponses() == null) {
                return operation;
            }

            IFestivalService festivalService = festivalServiceProvider.getIfAvailable();
            long siguienteId = festivalService != null
                    ? festivalService.listarTodos().stream()
                            .map(Festival::getId)
                            .filter(id -> id != null)
                            .mapToLong(Long::longValue)
                            .max()
                            .orElse(0L) + 1L
                    : 4L;

            LocalDate inicio = LocalDate.of(2027, 1, 1);
            LocalDate fin = LocalDate.of(2027, 1, 15);
            Set<Long> unidades = new LinkedHashSet<>(List.of(1L, 2L));

            FestivalDTO ejemplo = new FestivalDTO(
                    siguienteId, "Epicentro Gourmet Verano 2027", "Verano", inicio, fin);
            ejemplo.setUnidadesVentaIds(unidades);
            ejemplo.setCantidadUnidades(unidades.size());
            ejemplo.setActivo(true);
            ejemplo.calcularEstadoYDuracion();

            actualizarEjemploRespuesta(operation, "201", ejemplo, objectMapperProvider.getIfAvailable(), true);
            return operation;
        };
    }

    /**
     * Precarga los parámetros de consulta de GET /api/v1/festivales con un festival real
     * de la base de datos (priorizando el festival "En curso") y alinea el ejemplo 200
     * con la respuesta exacta que devuelve esa consulta en formato Jackson.
     */
    @Bean
    public OperationCustomizer festivalConsultaEjemploCustomizer(
            ObjectProvider<IFestivalService> festivalServiceProvider,
            ObjectProvider<ObjectMapperProvider> objectMapperProvider) {
        return (operation, handlerMethod) -> {
            if (!FestivalRestController.class.equals(handlerMethod.getBeanType())
                    || !"listarFestivales".equals(handlerMethod.getMethod().getName())
                    || operation.getParameters() == null) {
                return operation;
            }

            IFestivalService festivalService = festivalServiceProvider.getIfAvailable();
            if (festivalService == null) {
                return operation;
            }

            List<FestivalDTO> festivales = festivalService.listarTodosDTO();
            if (festivales == null || festivales.isEmpty()) {
                return operation;
            }

            FestivalDTO ejemplo = festivales.stream()
                    .filter(f -> f != null && f.getNombre() != null)
                    .max(Comparator
                            .comparing((FestivalDTO f) -> "En curso".equalsIgnoreCase(f.getEstado()))
                            .thenComparing(FestivalDTO::isActivo)
                            .thenComparing(f -> f.getUnidadesVentaIds() != null && !f.getUnidadesVentaIds().isEmpty()))
                    .orElse(null);

            if (ejemplo == null) {
                return operation;
            }

            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy");

            actualizarEjemploParametro(operation, "nombre", ejemplo.getNombre());
            actualizarEjemploParametro(operation, "temporada", ejemplo.getTemporada());
            actualizarEjemploParametro(operation, "activo", Boolean.toString(ejemplo.isActivo()));
            actualizarEjemploParametro(operation, "estado", ejemplo.getEstado());
            actualizarEjemploParametro(operation, "fechaDesde",
                    ejemplo.getFechaInicio() != null ? ejemplo.getFechaInicio().format(fmt) : null);
            actualizarEjemploParametro(operation, "fechaHasta",
                    ejemplo.getFechaFin() != null ? ejemplo.getFechaFin().format(fmt) : null);

            if (operation.getResponses() != null) {
                List<FestivalDTO> respuestaEsperada = festivalService.buscarFiltrados(
                        ejemplo.getNombre(),
                        ejemplo.getTemporada(),
                        ejemplo.isActivo(),
                        ejemplo.getEstado(),
                        ejemplo.getFechaInicio(),
                        ejemplo.getFechaFin(),
                        null);
                if (respuestaEsperada == null || respuestaEsperada.isEmpty()) {
                    respuestaEsperada = List.of(ejemplo);
                }
                actualizarEjemploRespuesta(operation, "200", respuestaEsperada, objectMapperProvider.getIfAvailable(), true);
            }

            return operation;
        };
    }

    private void actualizarEjemploParametro(
            io.swagger.v3.oas.models.Operation operation,
            String nombreParam,
            String valorEjemplo) {
        operation.getParameters().stream()
                .filter(param -> nombreParam.equals(param.getName()))
                .findFirst()
                .ifPresent(param -> {
                    param.setExample(valorEjemplo);
                    if (valorEjemplo == null && param.getSchema() != null && param.getSchema().getExample() != null) {
                        param.getSchema().setExample(null);
                        param.getSchema().setExampleSetFlag(false);
                    }
                });
    }

    /**
     * Alinea el ejemplo de respuesta 201 de POST /api/v1/liquidaciones con el resultado real
     * devuelto para festivalId=1 y unidadVentaId=1 sin alterar el request body generado del DTO.
     */
    @Bean
    public OperationCustomizer liquidacionRespuestaEjemploCustomizer(
            ObjectProvider<ILiquidacionService> liquidacionServiceProvider,
            ObjectProvider<ObjectMapperProvider> objectMapperProvider) {
        return (operation, handlerMethod) -> {
            if (!LiquidacionRestController.class.equals(handlerMethod.getBeanType())
                    || !"registrarLiquidaciones".equals(handlerMethod.getMethod().getName())
                    || operation.getResponses() == null) {
                return operation;
            }

            ILiquidacionService liquidacionService = liquidacionServiceProvider.getIfAvailable();
            if (liquidacionService == null) {
                return operation;
            }

            try {
                ILiquidacionService.ResultadoLiquidacion resultado =
                        liquidacionService.liquidarSegunRol(null, 1L, 1L, null, true, false);
<<<<<<< Updated upstream
                actualizarEjemploRespuesta201(operation, resultado, objectMapperProvider.getIfAvailable());
=======
                actualizarEjemploRespuesta(operation, "201", resultado, objectMapperProvider.getIfAvailable(), false);
>>>>>>> Stashed changes
            } catch (RuntimeException ignored) {
                // Si aún no hay datos cargados, conservamos el ejemplo del esquema.
            }
            return operation;
        };
    }

<<<<<<< Updated upstream
    private void actualizarEjemploRespuesta201(
            Operation operation,
=======
    /**
     * Precarga los parámetros de consulta de GET /api/v1/liquidaciones con una liquidación real
     * persistida en la base de datos (o con el festival activo si aún no hay registros) y alinea
     * el ejemplo 200 con la respuesta real en formato Jackson.
     */
    @Bean
    public OperationCustomizer liquidacionConsultaEjemploCustomizer(
            ObjectProvider<ILiquidacionService> liquidacionServiceProvider,
            ObjectProvider<IFestivalService> festivalServiceProvider,
            ObjectProvider<ObjectMapperProvider> objectMapperProvider) {
        return (operation, handlerMethod) -> {
            if (!LiquidacionRestController.class.equals(handlerMethod.getBeanType())
                    || !"buscarHistorial".equals(handlerMethod.getMethod().getName())
                    || operation.getParameters() == null) {
                return operation;
            }

            ILiquidacionService liquidacionService = liquidacionServiceProvider.getIfAvailable();
            if (liquidacionService == null) {
                return operation;
            }

            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy");
            List<LiquidacionDTO> todas = liquidacionService.buscarHistorialFiltrado(
                    null, null, null, null, null, null, null, null);

            if (todas != null && !todas.isEmpty()) {
                LiquidacionDTO primera = todas.stream()
                        .filter(l -> "ignacio.paz@epicentro.com".equalsIgnoreCase(l.email()))
                        .findFirst()
                        .orElse(todas.get(0));
                Long festivalId = resolverFestivalIdParaLiquidacion(
                        primera, liquidacionService, festivalServiceProvider.getIfAvailable());

                BigDecimal montoMin = primera.total() != null
                        ? primera.total().setScale(0, RoundingMode.FLOOR)
                        : BigDecimal.ZERO;
                BigDecimal montoMax = primera.total() != null
                        ? primera.total().add(BigDecimal.valueOf(100000)).setScale(0, RoundingMode.CEILING)
                        : BigDecimal.valueOf(500000);

                actualizarEjemploParametro(operation, "festivalId",
                        festivalId != null ? String.valueOf(festivalId) : null);
                actualizarEjemploParametro(operation, "unidadVentaId",
                        primera.unidadId() != null ? String.valueOf(primera.unidadId()) : null);
                actualizarEjemploParametro(operation, "email", primera.email());
                actualizarEjemploParametro(operation, "rol", primera.rol());
                actualizarEjemploParametro(operation, "fechaDesde",
                        primera.periodoInicio() != null ? primera.periodoInicio().format(fmt) : null);
                actualizarEjemploParametro(operation, "fechaHasta",
                        primera.periodoFin() != null ? primera.periodoFin().format(fmt) : null);
                actualizarEjemploParametro(operation, "montoMinimo", montoMin.toPlainString());
                actualizarEjemploParametro(operation, "montoMaximo", montoMax.toPlainString());

                if (operation.getResponses() != null) {
                    List<LiquidacionDTO> respuestaEsperada = liquidacionService.buscarHistorialFiltrado(
                            festivalId,
                            primera.unidadId(),
                            primera.email(),
                            primera.rol(),
                            primera.periodoInicio(),
                            primera.periodoFin(),
                            montoMin,
                            montoMax);
                    if (respuestaEsperada == null || respuestaEsperada.isEmpty()) {
                        respuestaEsperada = List.of(primera);
                    }
                    actualizarEjemploRespuesta(operation, "200", respuestaEsperada,
                            objectMapperProvider.getIfAvailable(), false);
                }
                return operation;
            }

            IFestivalService festivalService = festivalServiceProvider.getIfAvailable();
            FestivalDTO festival = festivalService != null ? seleccionarFestivalEjemplo(festivalService) : null;
            if (festival != null) {
                Long unidadId = festival.getUnidadesVentaIds() != null && !festival.getUnidadesVentaIds().isEmpty()
                        ? festival.getUnidadesVentaIds().stream().sorted().findFirst().orElse(null)
                        : null;
                actualizarEjemploParametro(operation, "festivalId", String.valueOf(festival.getId()));
                actualizarEjemploParametro(operation, "unidadVentaId",
                        unidadId != null ? String.valueOf(unidadId) : null);
                actualizarEjemploParametro(operation, "fechaDesde",
                        festival.getFechaInicio() != null ? festival.getFechaInicio().format(fmt) : null);
                actualizarEjemploParametro(operation, "fechaHasta",
                        festival.getFechaFin() != null ? festival.getFechaFin().format(fmt) : null);
                actualizarEjemploParametro(operation, "montoMinimo", "0");
            }
            return operation;
        };
    }

    private Long resolverFestivalIdParaLiquidacion(
            LiquidacionDTO liquidacion,
            ILiquidacionService liquidacionService,
            IFestivalService festivalService) {
        if (festivalService == null) {
            return null;
        }
        for (FestivalDTO festival : festivalService.listarTodosDTO()) {
            if (festival == null || festival.getId() == null) {
                continue;
            }
            List<LiquidacionDTO> coincidencia = liquidacionService.buscarHistorialFiltrado(
                    festival.getId(),
                    liquidacion.unidadId(),
                    liquidacion.email(),
                    liquidacion.rol(),
                    liquidacion.periodoInicio(),
                    liquidacion.periodoFin(),
                    null,
                    null);
            if (coincidencia != null && !coincidencia.isEmpty()) {
                return festival.getId();
            }
        }
        return null;
    }

    private FestivalDTO seleccionarFestivalEjemplo(IFestivalService festivalService) {
        List<FestivalDTO> festivales = festivalService.listarTodosDTO();
        if (festivales == null || festivales.isEmpty()) {
            return null;
        }
        return festivales.stream()
                .filter(f -> f != null && f.getNombre() != null)
                .max(Comparator
                        .comparing((FestivalDTO f) -> "En curso".equalsIgnoreCase(f.getEstado()))
                        .thenComparing(FestivalDTO::isActivo)
                        .thenComparing(f -> f.getUnidadesVentaIds() != null && !f.getUnidadesVentaIds().isEmpty()))
                .orElse(null);
    }

    private void actualizarEjemploRespuesta(
            io.swagger.v3.oas.models.Operation operation,
            String statusCode,
>>>>>>> Stashed changes
            Object payload,
            ObjectMapperProvider provider,
            boolean ordenarAlfabeticamente) {
        ApiResponse response = operation.getResponses().get(statusCode);
        if (response == null || response.getContent() == null) {
            return;
        }
        MediaType mt = response.getContent().get("application/json");
        if (mt == null) {
            mt = response.getContent().get("*/*");
        }
        if (mt == null) {
            return;
        }
        try {
            ObjectMapper base = provider != null ? provider.jsonMapper() : new ObjectMapper();
            ObjectMapper mapper = base.copy();
            if (ordenarAlfabeticamente) {
                mapper.configure(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY, true);
            }
            if (provider == null) {
                mapper.registerModule(new JavaTimeModule());
                mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
            }
            String json = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(payload);
            if (mt.getExamples() != null) {
                mt.getExamples().clear();
            }
            mt.addExamples("default", new Example().value(json));
        } catch (JsonProcessingException ignored) {
            // Conservamos el ejemplo por defecto del esquema si falla la serialización.
        }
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

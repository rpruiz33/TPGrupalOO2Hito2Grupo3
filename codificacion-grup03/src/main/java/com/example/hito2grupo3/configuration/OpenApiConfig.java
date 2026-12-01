package com.example.hito2grupo3.configuration;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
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
import com.example.hito2grupo3.controllers.api.RentabilidadRestController;
import com.example.hito2grupo3.dto.FestivalDTO;
import com.example.hito2grupo3.dto.ReporteRentabilidadNetaDTO;
import com.example.hito2grupo3.entities.Festival;
import com.example.hito2grupo3.entities.UnidadVenta;
import com.example.hito2grupo3.repositories.UnidadVentaRepository;
import com.example.hito2grupo3.services.IFestivalService;
import com.example.hito2grupo3.services.api.IRentabilidadApiService;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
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
     * Ajusta los valores por defecto/ejemplo de GET /api/v1/rentabilidad con un festival,
     * una unidad de venta y un rango de fechas reales de la base de datos que arrojen
     * una respuesta HTTP 200 con resultados al ejecutar desde Swagger UI.
     */
    @Bean
    public OperationCustomizer rentabilidadConsultaEjemploCustomizer(
            ObjectProvider<IFestivalService> festivalServiceProvider,
            ObjectProvider<UnidadVentaRepository> unidadVentaRepositoryProvider,
            ObjectProvider<IRentabilidadApiService> rentabilidadApiServiceProvider) {
        return (operation, handlerMethod) -> {
            if (!RentabilidadRestController.class.equals(handlerMethod.getBeanType())
                    || !"consultarRentabilidad".equals(handlerMethod.getMethod().getName())
                    || operation.getParameters() == null) {
                return operation;
            }

            IFestivalService festivalService = festivalServiceProvider.getIfAvailable();
            UnidadVentaRepository unidadRepo = unidadVentaRepositoryProvider.getIfAvailable();
            IRentabilidadApiService rentabilidadApiService = rentabilidadApiServiceProvider.getIfAvailable();

            List<FestivalDTO> festivalesOrdenados = festivalService != null
                    ? ordenarFestivalesParaEjemplo(festivalService.listarTodosDTO())
                    : List.of();

            EjemploRentabilidadConsulta ejemplo = resolverEjemploRentabilidad(
                    festivalesOrdenados, unidadRepo, rentabilidadApiService);

            actualizarEjemploParametro(operation, "festivalId", ejemplo.festivalId());
            actualizarEjemploParametro(operation, "unidadVentaId", ejemplo.unidadVentaId());
            actualizarEjemploParametro(operation, "fechaDesde", ejemplo.fechaDesde());
            actualizarEjemploParametro(operation, "fechaHasta", ejemplo.fechaHasta());
            actualizarEjemploParametro(operation, "rentabilidadMinima", ejemplo.rentabilidadMinima());

            return operation;
        };
    }

    private record EjemploRentabilidadConsulta(
            String festivalId,
            String unidadVentaId,
            String fechaDesde,
            String fechaHasta,
            String rentabilidadMinima) {
    }

    private record ParFestivalReporte(FestivalDTO festival, ReporteRentabilidadNetaDTO reporte) {
    }

    private List<FestivalDTO> ordenarFestivalesParaEjemplo(List<FestivalDTO> festivales) {
        Comparator<FestivalDTO> criterio = Comparator
                .comparing((FestivalDTO f) -> "En curso".equalsIgnoreCase(f.getEstado())).reversed()
                .thenComparing(Comparator.comparing(FestivalDTO::isActivo).reversed())
                .thenComparing(Comparator.comparing(
                        (FestivalDTO f) -> f.getUnidadesVentaIds() != null && !f.getUnidadesVentaIds().isEmpty())
                        .reversed())
                .thenComparing(FestivalDTO::getFechaInicio, Comparator.reverseOrder());

        return festivales.stream()
                .filter(f -> f != null
                        && f.getId() != null
                        && f.getFechaInicio() != null
                        && f.getFechaFin() != null
                        && !f.getFechaFin().isBefore(f.getFechaInicio()))
                .sorted(criterio)
                .toList();
    }

    private EjemploRentabilidadConsulta resolverEjemploRentabilidad(
            List<FestivalDTO> festivalesOrdenados,
            UnidadVentaRepository unidadRepo,
            IRentabilidadApiService rentabilidadApiService) {
        if (festivalesOrdenados.isEmpty()) {
            return new EjemploRentabilidadConsulta(null, null, null, null, null);
        }

        if (rentabilidadApiService != null) {
            ParFestivalReporte conGanancia = buscarPrimerReporte(
                    festivalesOrdenados, rentabilidadApiService, BigDecimal.ZERO);
            if (conGanancia != null) {
                return construirEjemplo(
                        conGanancia.festival(), conGanancia.reporte().getUnidadVentaId(), "0");
            }

            ParFestivalReporte cualquiera = buscarPrimerReporte(
                    festivalesOrdenados, rentabilidadApiService, null);
            if (cualquiera != null) {
                return construirEjemplo(
                        cualquiera.festival(), cualquiera.reporte().getUnidadVentaId(), null);
            }
        }

        FestivalDTO festival = festivalesOrdenados.get(0);
        Long unidadId = seleccionarUnidadIdParaEjemplo(festival, unidadRepo);
        return construirEjemplo(festival, unidadId, "0");
    }

    private ParFestivalReporte buscarPrimerReporte(
            List<FestivalDTO> festivalesOrdenados,
            IRentabilidadApiService rentabilidadApiService,
            BigDecimal rentabilidadMinima) {
        for (FestivalDTO festival : festivalesOrdenados) {
            try {
                List<ReporteRentabilidadNetaDTO> resultados = rentabilidadApiService.buscarRentabilidadFiltrada(
                        festival.getId(), null, null, null,
                        festival.getFechaInicio(), festival.getFechaFin(), rentabilidadMinima);
                if (resultados != null && !resultados.isEmpty()) {
                    return new ParFestivalReporte(festival, resultados.get(0));
                }
            } catch (RuntimeException ignored) {
                // Si un festival histórico o incompleto falla al calcularse, continuamos con el siguiente.
            }
        }
        return null;
    }

    private EjemploRentabilidadConsulta construirEjemplo(
            FestivalDTO festival, Long unidadId, String rentabilidadMinima) {
        return new EjemploRentabilidadConsulta(
                String.valueOf(festival.getId()),
                unidadId != null ? String.valueOf(unidadId) : null,
                festival.getFechaInicio().format(FMT),
                festival.getFechaFin().format(FMT),
                rentabilidadMinima);
    }

    private Long seleccionarUnidadIdParaEjemplo(FestivalDTO festival, UnidadVentaRepository unidadRepo) {
        if (festival.getUnidadesVentaIds() != null && !festival.getUnidadesVentaIds().isEmpty()) {
            return festival.getUnidadesVentaIds().stream().sorted().findFirst().orElse(null);
        }
        if (unidadRepo == null) {
            return null;
        }
        return unidadRepo.findByActivoTrue().stream()
                .map(UnidadVenta::getId)
                .findFirst()
                .or(() -> unidadRepo.findAll().stream().map(UnidadVenta::getId).findFirst())
                .orElse(null);
    }

    private void actualizarEjemploParametro(Operation operation, String nombreParam, String valorEjemplo) {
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

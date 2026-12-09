package com.example.hito2grupo3.configuration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springdoc.core.providers.ObjectMapperProvider;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import org.springframework.web.method.HandlerMethod;

import com.example.hito2grupo3.controllers.api.FestivalRestController;
import com.example.hito2grupo3.controllers.api.LiquidacionRestController;
import com.example.hito2grupo3.dto.FestivalDTO;
import com.example.hito2grupo3.dto.LiquidacionDTO;
import com.example.hito2grupo3.dto.api.LiquidacionRequestDTO;
import com.example.hito2grupo3.entities.Festival;
import com.example.hito2grupo3.services.IFestivalService;
import com.example.hito2grupo3.services.ILiquidacionService;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
<<<<<<< Updated upstream
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.Schema;
=======
>>>>>>> Stashed changes
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;

@ExtendWith(MockitoExtension.class)
class OpenApiConfigTest {

    @Mock
    private IFestivalService festivalService;

    private OperationCustomizer festivalNombreCustomizer;
    private HandlerMethod listarFestivalesMethod;
    private HandlerMethod crearFestivalMethod;

    @BeforeEach
    void setUp() throws NoSuchMethodException {
        StaticListableBeanFactory beanFactory = new StaticListableBeanFactory();
        beanFactory.addBean("festivalService", festivalService);

        OpenApiConfig config = new OpenApiConfig();
        festivalNombreCustomizer = config.festivalNombreSelectCustomizer(
                beanFactory.getBeanProvider(IFestivalService.class));

        FestivalRestController festivalController = new FestivalRestController(festivalService);
        Method listar = FestivalRestController.class.getMethod(
                "listarFestivales",
                String.class, String.class, Boolean.class, String.class,
                LocalDate.class, LocalDate.class, Long.class);
        Method crear = FestivalRestController.class.getMethod("crearFestival", FestivalDTO.class);

        listarFestivalesMethod = new HandlerMethod(festivalController, listar);
        crearFestivalMethod = new HandlerMethod(festivalController, crear);
    }

    @Test
    void openApiBean_contieneTituloYVersionEsperados() {
        OpenAPI openApi = new OpenApiConfig().epicentroGourmetOpenAPI();

        assertNotNull(openApi.getInfo());
        assertEquals("Epicentro Gourmet - API REST", openApi.getInfo().getTitle());
        assertEquals("v1", openApi.getInfo().getVersion());
    }

    @Test
    void listarFestivales_cargaSelectConFestivalesDisponibles() {
        Festival f1 = new Festival();
        f1.setNombre("Epicentro Gourmet Otoño");
        Festival f2 = new Festival();
        f2.setNombre("Feria Sabores del Sur");
        when(festivalService.listarTodos()).thenReturn(List.of(f1, f2));

        Parameter nombreParam = new Parameter().name("nombre").schema(new StringSchema());
        Parameter temporadaParam = new Parameter().name("temporada").schema(new StringSchema());
        Operation operation = new Operation()
                .addParametersItem(nombreParam)
                .addParametersItem(temporadaParam);

        festivalNombreCustomizer.customize(operation, listarFestivalesMethod);

        assertEquals(List.of("Epicentro Gourmet Otoño", "Feria Sabores del Sur"),
                nombreParam.getSchema().getEnum());
        assertNull(temporadaParam.getSchema().getEnum());
    }

    @Test
    void listarFestivales_sinFestivales_noFuerzaEnumVacio() {
        when(festivalService.listarTodos()).thenReturn(List.of());

        Parameter nombreParam = new Parameter().name("nombre").schema(new StringSchema());
        Operation operation = new Operation().addParametersItem(nombreParam);

        festivalNombreCustomizer.customize(operation, listarFestivalesMethod);

        assertNull(nombreParam.getSchema().getEnum());
    }

    @Test
    void otraOperacion_noSeModifica() {
        Parameter nombreParam = new Parameter().name("nombre").schema(new StringSchema());
        Operation operation = new Operation().addParametersItem(nombreParam);

        festivalNombreCustomizer.customize(operation, crearFestivalMethod);

        assertNull(nombreParam.getSchema().getEnum());
    }

    @Test
    void esquemaFestival_muestraValidacionesComoTextoLegible() {
        Schema<String> nombre = new StringSchema();
        nombre.setPattern("^[a-zA-Z]+$");
        nombre.setMinLength(3);
        nombre.setMaxLength(100);
        Schema<String> temporada = new StringSchema();
        temporada.setPattern("Invierno|Primavera|Verano|Otoño");
        temporada.setMinLength(1);
        ObjectSchema festival = new ObjectSchema();
        festival.addProperty("nombre", nombre);
        festival.addProperty("temporada", temporada);
        OpenAPI openApi = new OpenAPI().components(
                new Components().addSchemas("FestivalDTO", festival));

        OpenApiCustomizer customizer = new OpenApiConfig().descripcionesAmigablesFestivalCustomizer();
        customizer.customise(openApi);

        Schema<?> nombreResultante = (Schema<?>) festival.getProperties().get("nombre");
        Schema<?> temporadaResultante = (Schema<?>) festival.getProperties().get("temporada");
        assertNull(nombreResultante.getPattern());
        assertEquals(3, nombreResultante.getMinLength());
        assertEquals(100, nombreResultante.getMaxLength());
        assertEquals(
                "Ingresá un nombre de 3 a 100 caracteres. Se permiten letras, números, espacios y signos de puntuación habituales.",
                nombreResultante.getDescription());
        assertNull(temporadaResultante.getPattern());
        assertEquals(1, temporadaResultante.getMinLength());
        assertEquals(
                "Seleccioná una estación: Invierno, Primavera, Verano u Otoño.",
                temporadaResultante.getDescription());
    }

    @Test
    void parametrosGet_muestranFormatoYValidacionesEsperadas() {
        Parameter fechaDesde = new Parameter().name("fechaDesde")
                .schema(new StringSchema().format("date"));
        Parameter fechaHasta = new Parameter().name("fechaHasta")
                .schema(new StringSchema().format("date"));
        Parameter temporada = new Parameter().name("temporada")
                .schema(new StringSchema().pattern("(?i)^(Invierno|Primavera)$"));
        Operation getFestivales = new Operation()
                .addParametersItem(fechaDesde)
                .addParametersItem(fechaHasta)
                .addParametersItem(temporada);
        OpenAPI openApi = new OpenAPI().path("/api/v1/festivales", new PathItem().get(getFestivales));

        new OpenApiConfig().descripcionesAmigablesFestivalCustomizer().customise(openApi);

        assertNull(fechaDesde.getSchema().getFormat());
        assertEquals("^\\d{2}-\\d{2}-\\d{4}$", fechaDesde.getSchema().getPattern());
        assertEquals(10, fechaDesde.getSchema().getMinLength());
        assertEquals("01-11-2026", fechaDesde.getExample());
        assertNull(temporada.getSchema().getPattern());
    }

    @Test
    void schemasPost_publicanLimitesDeNombreEIdsPositivos() {
        Schema<String> nombre = new StringSchema();
        nombre.setPattern("^[a-zA-Z]+$");
        nombre.setMinLength(3);
        nombre.setMaxLength(100);

        Schema<Object> idUnidad = new Schema<>();
        idUnidad.setType("integer");
        Schema<Object> unidades = new Schema<>();
        unidades.setType("array");
        unidades.setItems(idUnidad);

        ObjectSchema festival = new ObjectSchema();
        festival.addProperty("nombre", nombre);
        festival.addProperty("unidadesVentaIds", unidades);

        Schema<Object> festivalId = new Schema<>();
        festivalId.setType("integer");
        ObjectSchema liquidacion = new ObjectSchema();
        liquidacion.addProperty("festivalId", festivalId);

        OpenAPI openApi = new OpenAPI().components(new Components()
                .addSchemas("FestivalDTO", festival)
                .addSchemas("LiquidacionRequestDTO", liquidacion));

        new OpenApiConfig().descripcionesAmigablesFestivalCustomizer().customise(openApi);

        assertEquals(3, nombre.getMinLength());
        assertEquals(100, nombre.getMaxLength());
        assertEquals(BigDecimal.ONE, idUnidad.getMinimum());
        assertEquals(BigDecimal.ONE, festivalId.getMinimum());
    }

    @Test
    void liquidacionRespuestaEjemplo_alinea201ConResultadoReal() throws NoSuchMethodException {
        LiquidacionDTO liq = new LiquidacionDTO(
                4L, "Alejandro Ramirez", "cajero@epicentro.com", "43987651", "Cajero",
                3L, new BigDecimal("100000.00"), new BigDecimal("15000.00"), BigDecimal.ZERO,
                new BigDecimal("115000.00"), 1L, "La Trinchera Gourmet",
                LocalDate.now(), LocalDate.now().plusDays(14), 15L, new BigDecimal("0.5000"), null);
        ILiquidacionService.ResultadoLiquidacion resultado = new ILiquidacionService.ResultadoLiquidacion(
                "La Trinchera Gourmet", 15L, Set.of(liq), new BigDecimal("115000.00"));

        ILiquidacionService liquidacionService = mock(ILiquidacionService.class);
        when(liquidacionService.liquidarSegunRol(
                isNull(), eq(1L), eq(1L), isNull(), anyBoolean(), anyBoolean()))
                .thenReturn(resultado);

        StaticListableBeanFactory bf = new StaticListableBeanFactory();
        bf.addBean("liquidacionService", liquidacionService);

        LiquidacionRestController controller = new LiquidacionRestController(liquidacionService);
        HandlerMethod method = new HandlerMethod(controller,
                LiquidacionRestController.class.getMethod("registrarLiquidaciones", LiquidacionRequestDTO.class));

        Operation operation = new Operation().responses(new ApiResponses().addApiResponse("201",
                new ApiResponse().content(new Content().addMediaType("application/json", new MediaType()))));

        new OpenApiConfig().liquidacionRespuestaEjemploCustomizer(
                        bf.getBeanProvider(ILiquidacionService.class),
                        bf.getBeanProvider(ObjectMapperProvider.class))
                .customize(operation, method);

        String resJson = (String) operation.getResponses().get("201").getContent().get("application/json")
                .getExamples().get("default").getValue();

        assertTrue(resJson.contains("La Trinchera Gourmet"));
        assertTrue(resJson.contains("Alejandro Ramirez"));
    }

    @Test
    void festivalRespuestaEjemplo_alinea201ConSiguienteIdYOrdenAlfabetico() throws NoSuchMethodException {
        Festival f = new Festival();
        f.setId(5L);
        when(festivalService.listarTodos()).thenReturn(List.of(f));

        StaticListableBeanFactory bf = new StaticListableBeanFactory();
        bf.addBean("festivalService", festivalService);

        FestivalRestController controller = new FestivalRestController(festivalService);
        HandlerMethod method = new HandlerMethod(controller,
                FestivalRestController.class.getMethod("crearFestival", FestivalDTO.class));

        Operation operation = new Operation().responses(new ApiResponses().addApiResponse("201",
                new ApiResponse().content(new Content().addMediaType("application/json", new MediaType()))));

        new OpenApiConfig().festivalRespuestaEjemploCustomizer(
                        bf.getBeanProvider(IFestivalService.class),
                        bf.getBeanProvider(ObjectMapperProvider.class))
                .customize(operation, method);

        String resJson = (String) operation.getResponses().get("201").getContent().get("application/json")
                .getExamples().get("default").getValue();

        assertTrue(resJson.contains("\"id\" : 6") || resJson.contains("\"id\": 6"));
        assertTrue(resJson.indexOf("\"activo\"") < resJson.indexOf("\"id\""));
        assertTrue(resJson.indexOf("\"id\"") < resJson.indexOf("\"unidadesVentaIds\""));
    }

    @Test
    void festivalConsultaEjemplo_precargaFiltrosConFestivalEnCurso() throws NoSuchMethodException {
        FestivalDTO actual = new FestivalDTO(
                1L, "Epicentro Gourmet UNLa (Edicion Actual)", "Primavera",
                LocalDate.of(2026, 11, 29), LocalDate.of(2026, 12, 24));
        actual.setActivo(true);
        actual.setEstado("En curso");
        actual.setUnidadesVentaIds(Set.of(3L, 1L));

        FestivalDTO anterior = new FestivalDTO(
                2L, "Epicentro Gourmet UNLa (Edicion Anterior)", "Primavera",
                LocalDate.of(2026, 10, 10), LocalDate.of(2026, 10, 30));
        anterior.setActivo(true);
        anterior.setEstado("Finalizado");

        IFestivalService festivalService = mock(IFestivalService.class);
        when(festivalService.listarTodosDTO()).thenReturn(List.of(anterior, actual));
        when(festivalService.buscarFiltrados(
                "Epicentro Gourmet UNLa (Edicion Actual)", "Primavera", true, "En curso",
                LocalDate.of(2026, 11, 29), LocalDate.of(2026, 12, 24), null))
                .thenReturn(List.of(actual));

        StaticListableBeanFactory bf = new StaticListableBeanFactory();
        bf.addBean("festivalService", festivalService);

        FestivalRestController controller = new FestivalRestController(festivalService);
        HandlerMethod method = new HandlerMethod(controller,
                FestivalRestController.class.getMethod(
                        "listarFestivales",
                        String.class, String.class, Boolean.class, String.class,
                        LocalDate.class, LocalDate.class));

        Operation operation = new Operation()
                .addParametersItem(new Parameter().name("nombre").schema(new StringSchema()))
                .addParametersItem(new Parameter().name("temporada").schema(new StringSchema()))
                .addParametersItem(new Parameter().name("activo").schema(new StringSchema()))
                .addParametersItem(new Parameter().name("estado").schema(new StringSchema()))
                .addParametersItem(new Parameter().name("fechaDesde").schema(new StringSchema()))
                .addParametersItem(new Parameter().name("fechaHasta").schema(new StringSchema()))
                .responses(new ApiResponses().addApiResponse("200",
                        new ApiResponse().content(new Content().addMediaType("application/json", new MediaType()))));

        new OpenApiConfig().festivalConsultaEjemploCustomizer(
                        bf.getBeanProvider(IFestivalService.class),
                        bf.getBeanProvider(ObjectMapperProvider.class))
                .customize(operation, method);

        assertEquals("Epicentro Gourmet UNLa (Edicion Actual)", operation.getParameters().get(0).getExample());
        assertEquals("Primavera", operation.getParameters().get(1).getExample());
        assertEquals("true", operation.getParameters().get(2).getExample());
        assertEquals("En curso", operation.getParameters().get(3).getExample());
        assertEquals("29-11-2026", operation.getParameters().get(4).getExample());
        assertEquals("24-12-2026", operation.getParameters().get(5).getExample());

        String resJson = (String) operation.getResponses().get("200").getContent().get("application/json")
                .getExamples().get("default").getValue();
        assertTrue(resJson.contains("Epicentro Gourmet UNLa (Edicion Actual)"));
        assertTrue(resJson.indexOf("\"activo\"") < resJson.indexOf("\"id\""));
        assertTrue(resJson.indexOf("\"id\"") < resJson.indexOf("\"unidadesVentaIds\""));
    }

    @Test
    void liquidacionConsultaEjemplo_precargaFiltrosYAlinea200ConLiquidacionReal() throws NoSuchMethodException {
        LiquidacionDTO liq = new LiquidacionDTO(
                4L, "Alejandro Ramirez", "cajero@epicentro.com", "43987651", "Cajero",
                3L, new BigDecimal("100000.00"), new BigDecimal("15000.00"), BigDecimal.ZERO,
                new BigDecimal("115000.00"), 1L, "La Trinchera Gourmet",
                LocalDate.of(2026, 11, 29), LocalDate.of(2026, 12, 13),
                15L, new BigDecimal("0.5000"), 10L);

        FestivalDTO festival = new FestivalDTO(
                1L, "Epicentro Gourmet UNLa (Edicion Actual)", "Primavera",
                LocalDate.of(2026, 11, 29), LocalDate.of(2026, 12, 24));

        IFestivalService festivalService = mock(IFestivalService.class);
        when(festivalService.listarTodosDTO()).thenReturn(List.of(festival));

        ILiquidacionService liquidacionService = mock(ILiquidacionService.class);
        when(liquidacionService.buscarHistorialFiltrado(
                isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), isNull()))
                .thenReturn(List.of(liq));
        when(liquidacionService.buscarHistorialFiltrado(
                eq(1L), eq(1L), eq("cajero@epicentro.com"), eq("Cajero"),
                eq(LocalDate.of(2026, 11, 29)), eq(LocalDate.of(2026, 12, 13)),
                isNull(), isNull()))
                .thenReturn(List.of(liq));
        when(liquidacionService.buscarHistorialFiltrado(
                eq(1L), eq(1L), eq("cajero@epicentro.com"), eq("Cajero"),
                eq(LocalDate.of(2026, 11, 29)), eq(LocalDate.of(2026, 12, 13)),
                eq(new BigDecimal("115000")), eq(new BigDecimal("215000"))))
                .thenReturn(List.of(liq));

        StaticListableBeanFactory bf = new StaticListableBeanFactory();
        bf.addBean("liquidacionService", liquidacionService);
        bf.addBean("festivalService", festivalService);

        LiquidacionRestController controller = new LiquidacionRestController(liquidacionService);
        HandlerMethod method = new HandlerMethod(controller,
                LiquidacionRestController.class.getMethod(
                        "buscarHistorial",
                        Long.class, Long.class, String.class, String.class,
                        LocalDate.class, LocalDate.class, BigDecimal.class, BigDecimal.class));

        Operation operation = new Operation()
                .addParametersItem(new Parameter().name("festivalId").schema(new StringSchema()))
                .addParametersItem(new Parameter().name("unidadVentaId").schema(new StringSchema()))
                .addParametersItem(new Parameter().name("email").schema(new StringSchema()))
                .addParametersItem(new Parameter().name("rol").schema(new StringSchema()))
                .addParametersItem(new Parameter().name("fechaDesde").schema(new StringSchema()))
                .addParametersItem(new Parameter().name("fechaHasta").schema(new StringSchema()))
                .addParametersItem(new Parameter().name("montoMinimo").schema(new StringSchema()))
                .addParametersItem(new Parameter().name("montoMaximo").schema(new StringSchema()))
                .responses(new ApiResponses().addApiResponse("200",
                        new ApiResponse().content(new Content().addMediaType("application/json", new MediaType()))));

        new OpenApiConfig().liquidacionConsultaEjemploCustomizer(
                        bf.getBeanProvider(ILiquidacionService.class),
                        bf.getBeanProvider(IFestivalService.class),
                        bf.getBeanProvider(ObjectMapperProvider.class))
                .customize(operation, method);

        assertEquals("1", operation.getParameters().get(0).getExample());
        assertEquals("1", operation.getParameters().get(1).getExample());
        assertEquals("cajero@epicentro.com", operation.getParameters().get(2).getExample());
        assertEquals("Cajero", operation.getParameters().get(3).getExample());
        assertEquals("29-11-2026", operation.getParameters().get(4).getExample());
        assertEquals("13-12-2026", operation.getParameters().get(5).getExample());
        assertEquals("115000", operation.getParameters().get(6).getExample());
        assertEquals("215000", operation.getParameters().get(7).getExample());

        String resJson = (String) operation.getResponses().get("200").getContent().get("application/json")
                .getExamples().get("default").getValue();
        assertTrue(resJson.contains("Alejandro Ramirez"));
        assertTrue(resJson.indexOf("\"empleadoId\"") < resJson.indexOf("\"nombreCompleto\""));
        assertTrue(resJson.indexOf("\"nombreCompleto\"") < resJson.indexOf("\"liquidacionId\""));
    }
}

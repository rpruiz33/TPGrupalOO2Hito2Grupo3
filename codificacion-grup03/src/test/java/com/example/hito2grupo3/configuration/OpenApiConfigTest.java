package com.example.hito2grupo3.configuration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import org.springframework.web.method.HandlerMethod;

import com.example.hito2grupo3.controllers.api.FestivalRestController;
import com.example.hito2grupo3.dto.FestivalDTO;
import com.example.hito2grupo3.entities.Festival;
import com.example.hito2grupo3.services.IFestivalService;

import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.Parameter;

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
    void listarFestivales_cargaSelectConFestivalesDisponibles() {
        Festival f1 = new Festival();
        f1.setNombre("Epicentro Gourmet UNLa (Edicion Actual)");
        Festival f2 = new Festival();
        f2.setNombre("  Epicentro Gourmet UNLa (Edicion Anterior)  ");
        Festival f3 = new Festival();
        f3.setNombre("Epicentro Gourmet UNLa (Edicion Actual)");
        Festival f4 = new Festival();
        f4.setNombre("   ");

        when(festivalService.listarTodos()).thenReturn(List.of(f1, f2, f3, f4));

        Parameter nombreParam = new Parameter().name("nombre").schema(new StringSchema());
        Parameter temporadaParam = new Parameter().name("temporada").schema(new StringSchema());
        Operation operation = new Operation()
                .addParametersItem(nombreParam)
                .addParametersItem(temporadaParam);

        festivalNombreCustomizer.customize(operation, listarFestivalesMethod);

        assertEquals(
                List.of(
                        "Epicentro Gourmet UNLa (Edicion Actual)",
                        "Epicentro Gourmet UNLa (Edicion Anterior)"),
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
}

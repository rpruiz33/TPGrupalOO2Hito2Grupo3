package com.example.hito2grupo3.configuration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

import java.lang.reflect.Method;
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
        Schema<String> nombre = new StringSchema()
            .pattern("^[a-zA-Z]+$")
            .minLength(3)
            .maxLength(100);
        Schema<String> temporada = new StringSchema()
            .pattern("Invierno|Primavera|Verano|Otoño")
            .minLength(1);
        ObjectSchema festival = new ObjectSchema()
            .addProperty("nombre", nombre)
            .addProperty("temporada", temporada);
        OpenAPI openApi = new OpenAPI().components(
            new Components().addSchemas("FestivalDTO", festival));

        OpenApiCustomizer customizer = new OpenApiConfig().descripcionesAmigablesFestivalCustomizer();
        customizer.customise(openApi);

        Schema<?> nombreResultante = (Schema<?>) festival.getProperties().get("nombre");
        Schema<?> temporadaResultante = (Schema<?>) festival.getProperties().get("temporada");
        assertNull(nombreResultante.getPattern());
        assertNull(nombreResultante.getMinLength());
        assertNull(nombreResultante.getMaxLength());
        assertEquals(
            "Ingresá un nombre de 3 a 100 caracteres. Se permiten letras, números, espacios y signos de puntuación habituales.",
            nombreResultante.getDescription());
        assertNull(temporadaResultante.getPattern());
        assertNull(temporadaResultante.getMinLength());
        assertEquals(
            "Seleccioná una estación: Invierno, Primavera, Verano u Otoño.",
            temporadaResultante.getDescription());
        }
}

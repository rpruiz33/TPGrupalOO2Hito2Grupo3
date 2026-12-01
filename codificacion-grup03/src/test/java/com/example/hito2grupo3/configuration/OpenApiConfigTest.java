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
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import org.springframework.web.method.HandlerMethod;

import com.example.hito2grupo3.controllers.api.FestivalRestController;
import com.example.hito2grupo3.entities.Festival;
import com.example.hito2grupo3.services.IFestivalService;
import com.example.hito2grupo3.services.api.IFestivalApiService;

import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.Parameter;

@ExtendWith(MockitoExtension.class)
class OpenApiConfigTest {

    @Mock
    private IFestivalService festivalService;

    @Mock
    private IFestivalApiService festivalApiService;

    private OperationCustomizer customizer;
    private HandlerMethod listarFestivalesMethod;
    private HandlerMethod crearFestivalMethod;

    @BeforeEach
    void setUp() throws NoSuchMethodException {
        StaticListableBeanFactory beanFactory = new StaticListableBeanFactory();
        beanFactory.addBean("festivalService", festivalService);

        OpenApiConfig config = new OpenApiConfig();
        customizer = config.festivalNombreSelectCustomizer(beanFactory.getBeanProvider(IFestivalService.class));

        FestivalRestController controller = new FestivalRestController(festivalApiService);
        Method listar = FestivalRestController.class.getMethod(
                "listarFestivales",
                String.class, String.class, Boolean.class, String.class,
                LocalDate.class, LocalDate.class, Long.class);
        Method crear = FestivalRestController.class.getMethod(
                "crearFestival",
                com.example.hito2grupo3.dto.FestivalDTO.class);

        listarFestivalesMethod = new HandlerMethod(controller, listar);
        crearFestivalMethod = new HandlerMethod(controller, crear);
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

        Parameter nombreParam = new Parameter()
                .name("nombre")
                .schema(new StringSchema());
        Parameter temporadaParam = new Parameter()
                .name("temporada")
                .schema(new StringSchema());
        Operation operation = new Operation()
                .addParametersItem(nombreParam)
                .addParametersItem(temporadaParam);

        customizer.customize(operation, listarFestivalesMethod);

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

        Parameter nombreParam = new Parameter()
                .name("nombre")
                .schema(new StringSchema());
        Operation operation = new Operation().addParametersItem(nombreParam);

        customizer.customize(operation, listarFestivalesMethod);

        assertNull(nombreParam.getSchema().getEnum());
    }

    @Test
    void otraOperacion_noSeModifica() {
        Parameter nombreParam = new Parameter()
                .name("nombre")
                .schema(new StringSchema());
        Operation operation = new Operation().addParametersItem(nombreParam);

        customizer.customize(operation, crearFestivalMethod);

        assertNull(nombreParam.getSchema().getEnum());
    }
}


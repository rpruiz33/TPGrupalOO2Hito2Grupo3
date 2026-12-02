package com.example.hito2grupo3.configuration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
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
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import org.springframework.web.method.HandlerMethod;

import com.example.hito2grupo3.controllers.api.FestivalRestController;
import com.example.hito2grupo3.controllers.api.RentabilidadRestController;
import com.example.hito2grupo3.dto.FestivalDTO;
import com.example.hito2grupo3.dto.ReporteRentabilidadNetaDTO;
import com.example.hito2grupo3.entities.Festival;
import com.example.hito2grupo3.entities.FoodTruck;
import com.example.hito2grupo3.repositories.UnidadVentaRepository;
import com.example.hito2grupo3.services.IFestivalService;
import com.example.hito2grupo3.services.api.IFestivalApiService;
import com.example.hito2grupo3.services.api.IRentabilidadApiService;

import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.Parameter;

@ExtendWith(MockitoExtension.class)
class OpenApiConfigTest {

    @Mock
    private IFestivalService festivalService;

    @Mock
    private IFestivalApiService festivalApiService;

    @Mock
    private IRentabilidadApiService rentabilidadApiService;

    @Mock
    private UnidadVentaRepository unidadVentaRepository;

    private OperationCustomizer festivalNombreCustomizer;
    private OperationCustomizer rentabilidadConsultaCustomizer;
    private HandlerMethod listarFestivalesMethod;
    private HandlerMethod crearFestivalMethod;
    private HandlerMethod consultarRentabilidadMethod;

    @BeforeEach
    void setUp() throws NoSuchMethodException {
        StaticListableBeanFactory beanFactory = new StaticListableBeanFactory();
        beanFactory.addBean("festivalService", festivalService);
        beanFactory.addBean("unidadVentaRepository", unidadVentaRepository);
        beanFactory.addBean("rentabilidadApiService", rentabilidadApiService);

        OpenApiConfig config = new OpenApiConfig();
        festivalNombreCustomizer = config.festivalNombreSelectCustomizer(
                beanFactory.getBeanProvider(IFestivalService.class));
        rentabilidadConsultaCustomizer = config.rentabilidadConsultaEjemploCustomizer(
                beanFactory.getBeanProvider(IFestivalService.class),
                beanFactory.getBeanProvider(UnidadVentaRepository.class),
                beanFactory.getBeanProvider(IRentabilidadApiService.class));

        FestivalRestController festivalController = new FestivalRestController(festivalApiService);
        Method listar = FestivalRestController.class.getMethod(
                "listarFestivales",
                String.class, String.class, Boolean.class, String.class,
                LocalDate.class, LocalDate.class, Long.class);
        Method crear = FestivalRestController.class.getMethod(
                "crearFestival",
                FestivalDTO.class);

        RentabilidadRestController rentabilidadController = new RentabilidadRestController(rentabilidadApiService);
        Method consultarRentabilidad = RentabilidadRestController.class.getMethod(
                "consultarRentabilidad",
                Long.class, Long.class, String.class, String.class,
                LocalDate.class, LocalDate.class, BigDecimal.class);

        listarFestivalesMethod = new HandlerMethod(festivalController, listar);
        crearFestivalMethod = new HandlerMethod(festivalController, crear);
        consultarRentabilidadMethod = new HandlerMethod(rentabilidadController, consultarRentabilidad);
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

        Parameter nombreParam = new Parameter()
                .name("nombre")
                .schema(new StringSchema());
        Operation operation = new Operation().addParametersItem(nombreParam);

        festivalNombreCustomizer.customize(operation, listarFestivalesMethod);

        assertNull(nombreParam.getSchema().getEnum());
    }

    @Test
    void otraOperacion_noSeModifica() {
        Parameter nombreParam = new Parameter()
                .name("nombre")
                .schema(new StringSchema());
        Operation operation = new Operation().addParametersItem(nombreParam);

        festivalNombreCustomizer.customize(operation, crearFestivalMethod);

        assertNull(nombreParam.getSchema().getEnum());
    }

    @Test
    void consultarRentabilidad_priorizaFestivalEnCursoYUnidadConRentabilidadPositiva() {
        FestivalDTO festivalViejo = new FestivalDTO(
                3L,
                "Edicion Anual",
                "Primavera",
                LocalDate.of(2025, 11, 1),
                LocalDate.of(2025, 11, 20));
        festivalViejo.setUnidadesVentaIds(Set.of(1L));

        FestivalDTO festivalActual = new FestivalDTO(
                1L,
                "Edicion Actual",
                "Primavera",
                LocalDate.now().minusDays(10),
                LocalDate.now().plusDays(15));
        festivalActual.setUnidadesVentaIds(Set.of(4L));

        ReporteRentabilidadNetaDTO reportePositivo = new ReporteRentabilidadNetaDTO(
                1L, "Edicion Actual", 4L, "Unit 4", "FT-4", "FoodTruck",
                new BigDecimal("500000"), new BigDecimal("100000"),
                new BigDecimal("50000"), new BigDecimal("5000"),
                new BigDecimal("155000"), new BigDecimal("345000"), 20L, "periodo");

        when(festivalService.listarTodosDTO()).thenReturn(List.of(festivalViejo, festivalActual));
        when(rentabilidadApiService.buscarRentabilidadFiltrada(
                eq(1L), isNull(), isNull(), isNull(),
                eq(festivalActual.getFechaInicio()), eq(festivalActual.getFechaFin()), eq(BigDecimal.ZERO)))
                .thenReturn(List.of(reportePositivo));

        Operation operation = crearOperacionRentabilidad();
        rentabilidadConsultaCustomizer.customize(operation, consultarRentabilidadMethod);

        assertEquals("1", obtenerEjemplo(operation, "festivalId"));
        assertEquals("4", obtenerEjemplo(operation, "unidadVentaId"));
        assertEquals("0", obtenerEjemplo(operation, "rentabilidadMinima"));
    }

    @Test
    void consultarRentabilidad_siTodasTienenPerdida_limpiaRentabilidadMinimaParaRetornarDatos() {
        FestivalDTO fest = new FestivalDTO(
                2L,
                "Festival Con Perdida",
                "Verano",
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 10));
        fest.setUnidadesVentaIds(Set.of(5L));

        ReporteRentabilidadNetaDTO reporteNegativo = new ReporteRentabilidadNetaDTO(
                2L, "Festival Con Perdida", 5L, "Unit 5", "FT-5", "FoodTruck",
                new BigDecimal("10000"), new BigDecimal("5000"),
                new BigDecimal("50000"), new BigDecimal("5000"),
                new BigDecimal("60000"), new BigDecimal("-50000"), 1L, "periodo");

        when(festivalService.listarTodosDTO()).thenReturn(List.of(fest));
        when(rentabilidadApiService.buscarRentabilidadFiltrada(
                eq(2L), isNull(), isNull(), isNull(),
                eq(fest.getFechaInicio()), eq(fest.getFechaFin()), eq(BigDecimal.ZERO)))
                .thenReturn(List.of());
        when(rentabilidadApiService.buscarRentabilidadFiltrada(
                eq(2L), isNull(), isNull(), isNull(),
                eq(fest.getFechaInicio()), eq(fest.getFechaFin()), isNull()))
                .thenReturn(List.of(reporteNegativo));

        Operation operation = crearOperacionRentabilidad();
        rentabilidadConsultaCustomizer.customize(operation, consultarRentabilidadMethod);

        assertEquals("2", obtenerEjemplo(operation, "festivalId"));
        assertEquals("5", obtenerEjemplo(operation, "unidadVentaId"));
        assertEquals("01-12-2026", obtenerEjemplo(operation, "fechaDesde"));
        assertEquals("10-12-2026", obtenerEjemplo(operation, "fechaHasta"));
        assertNull(obtenerEjemplo(operation, "rentabilidadMinima"));
    }

    @Test
    void consultarRentabilidad_festivalSinUnidadesHabilitadas_usaUnidadActivaFallback() {
        FestivalDTO fest = new FestivalDTO(
                2L,
                "Festival Sin Unidades",
                "Verano",
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 10));

        FoodTruck ft = new FoodTruck();
        ft.setId(5L);

        when(festivalService.listarTodosDTO()).thenReturn(List.of(fest));
        when(unidadVentaRepository.findByActivoTrue()).thenReturn(List.of(ft));

        Operation operation = crearOperacionRentabilidad();
        rentabilidadConsultaCustomizer.customize(operation, consultarRentabilidadMethod);

        assertEquals("2", obtenerEjemplo(operation, "festivalId"));
        assertEquals("5", obtenerEjemplo(operation, "unidadVentaId"));
        assertEquals("01-12-2026", obtenerEjemplo(operation, "fechaDesde"));
        assertEquals("10-12-2026", obtenerEjemplo(operation, "fechaHasta"));
    }

    @Test
    void consultarRentabilidad_sinFestivales_limpiaEjemplosParaEvitar404() {
        when(festivalService.listarTodosDTO()).thenReturn(List.of());

        Operation operation = crearOperacionRentabilidad();
        rentabilidadConsultaCustomizer.customize(operation, consultarRentabilidadMethod);

        assertNull(obtenerEjemplo(operation, "festivalId"));
        assertNull(obtenerEjemplo(operation, "unidadVentaId"));
        assertNull(obtenerEjemplo(operation, "fechaDesde"));
        assertNull(obtenerEjemplo(operation, "fechaHasta"));
        assertNull(obtenerEjemplo(operation, "rentabilidadMinima"));
    }

    private Operation crearOperacionRentabilidad() {
        return new Operation()
                .addParametersItem(new Parameter().name("festivalId").example("1").schema(new IntegerSchema()))
                .addParametersItem(new Parameter().name("unidadVentaId").example("1").schema(new IntegerSchema()))
                .addParametersItem(new Parameter().name("fechaDesde").example("01-01-2026").schema(new StringSchema()))
                .addParametersItem(new Parameter().name("fechaHasta").example("31-12-2026").schema(new StringSchema()))
                .addParametersItem(new Parameter().name("rentabilidadMinima").example("0").schema(new IntegerSchema()));
    }

    private Object obtenerEjemplo(Operation operation, String name) {
        return operation.getParameters().stream()
                .filter(p -> name.equals(p.getName()))
                .findFirst()
                .map(Parameter::getExample)
                .orElse(null);
    }
}

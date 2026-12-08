package com.example.hito2grupo3.configuration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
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

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;

class OpenApiConfigTest {

    @Test
    void openApiBean_contieneTituloYVersionEsperados() {
        OpenAPI openApi = new OpenApiConfig().epicentroGourmetOpenAPI();

        assertNotNull(openApi.getInfo());
        assertEquals("Epicentro Gourmet - API REST", openApi.getInfo().getTitle());
        assertEquals("v1", openApi.getInfo().getVersion());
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
                isNull(), eq(1L), eq(1L), eq("FT-0000101"), anyBoolean(), anyBoolean()))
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
        IFestivalService festivalService = mock(IFestivalService.class);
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
}

package com.example.hito2grupo3.services;

import com.example.hito2grupo3.dto.LiquidacionDTO;
import com.example.hito2grupo3.dto.api.LiquidacionRequestDTO;
import com.example.hito2grupo3.entities.Festival;
import com.example.hito2grupo3.entities.UnidadVenta;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface ILiquidacionService {

    ResultadoLiquidacion liquidar(
            String emailResponsable,
            Long festivalId);

    ResultadoLiquidacion liquidarPorUnidad(
            Long unidadId,
            Long festivalId);

    ResultadoLiquidacion liquidarPorUnidadEntreFechas(Long unidadId, Long festivalId,
                                                       LocalDate fechaDesde, LocalDate fechaHasta);

    ResultadoLiquidacion liquidarTodos(Long festivalId);

    ResultadoLiquidacion liquidarEmpleado(
            String emailEmpleado,
            Long festivalId);

    long diasDelFestival(LocalDate inicio, LocalDate fin);

    long aniosAntiguedad(
            LocalDate fechaIngreso,
            LocalDate referencia);

    Festival resolverFestivalPorDefecto(Long festivalId);

    List<Festival> listarFestivales();

    List<UnidadVenta> listarTodasLasUnidades();

    ResultadoLiquidacion liquidarSegunRol(
            String email,
            Long festivalId,
            Long unidadId,
            String codigo,
            boolean esAdmin,
            boolean esResponsable);

    ResultadoLiquidacion consultarLiquidacionesRegistradasSegunRol(
            String email,
            Long festivalId,
            Long unidadId,
            String codigo,
            boolean esAdmin,
            boolean esResponsable);

    ResultadoLiquidacion registrarLiquidacionesSegunRol(
            String email,
            Long festivalId,
            Long unidadId,
            String codigo,
            boolean esAdmin,
            boolean esResponsable);

        ResultadoLiquidacion registrarLiquidacionesApi(LiquidacionRequestDTO request);

        List<LiquidacionDTO> buscarHistorialFiltrado(
                        Long festivalId,
                        Long unidadVentaId,
                        String email,
                        String rol,
                        LocalDate fechaDesde,
                        LocalDate fechaHasta,
                        BigDecimal montoMinimo,
                        BigDecimal montoMaximo);

    Map<String, Object> obtenerModeloRecibo(
            Long liquidacionId,
            String email,
            boolean esAdmin,
            boolean esResponsable);

    @Schema(description = "Resumen de liquidación de haberes calculada")
    record ResultadoLiquidacion(
            @Schema(description = "Unidad de venta o alcance liquidado", example = "La Burguesa") String unidad,
            @Schema(description = "Cantidad de días del festival", example = "15") long diasFestival,
            @Schema(description = "Detalle de liquidaciones por empleado") Set<LiquidacionDTO> liquidaciones,
            @Schema(description = "Monto total general liquidado", example = "198000.00") BigDecimal totalGeneral) {
    }
}
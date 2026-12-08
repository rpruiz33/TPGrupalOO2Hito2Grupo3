package com.example.hito2grupo3.controllers.api;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.validation.annotation.Validated;

import com.example.hito2grupo3.dto.LiquidacionDTO;
import com.example.hito2grupo3.dto.api.LiquidacionRequestDTO;
import com.example.hito2grupo3.services.ILiquidacionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Hito 3 - API REST de Liquidación de Haberes (rpruiz33).
 */
@RestController
@Validated
@RequestMapping(value = "/api/v1/liquidaciones", produces = "application/json")
@Tag(name = "Liquidaciones", description = "Cálculo, registro y consulta filtrada de liquidaciones de haberes")
public class LiquidacionRestController {

    private final ILiquidacionService liquidacionService;

    public LiquidacionRestController(ILiquidacionService liquidacionService) {
        this.liquidacionService = liquidacionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Calcular y registrar liquidaciones de haberes",
            description = "Calcula y registra las liquidaciones del personal para un festival. "
                    + "Podés indicar una unidad de venta específica o dejarlo sin unidad para liquidar todo el festival.")
    public ResponseEntity<ILiquidacionService.ResultadoLiquidacion> registrarLiquidaciones(
            @Valid @RequestBody LiquidacionRequestDTO request) {
        ILiquidacionService.ResultadoLiquidacion resumen = liquidacionService.registrarLiquidacionesApi(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(resumen);
    }

    @GetMapping
    @Operation(
            summary = "Consultar historial de liquidaciones filtrado",
            description = "Permite filtrar las liquidaciones persistidas combinando hasta 8 parámetros: "
                    + "festival, unidad de venta, email, rol, rango de fechas y rango de montos.")
    public ResponseEntity<List<LiquidacionDTO>> buscarHistorial(
            @Parameter(description = "ID entero positivo del festival", example = "1")
            @Positive(message = "El ID del festival debe ser un entero positivo")
            @RequestParam(required = false) Long festivalId,

            @Parameter(description = "ID entero positivo de la unidad de venta", example = "1")
            @Positive(message = "El ID de la unidad de venta debe ser un entero positivo")
            @RequestParam(required = false) Long unidadVentaId,

            @Parameter(description = "Búsqueda parcial por email del empleado (máximo 254 caracteres)", example = "cajero@epicentro.com")
            @Size(max = 254, message = "El email no puede superar los 254 caracteres")
            @RequestParam(required = false) String email,

            @Parameter(description = "Rol operativo", schema = @Schema(allowableValues = { "Cocinero", "Cajero", "Responsable", "Empleado" }))
            @Pattern(regexp = "(?i)^(Cocinero|Cajero|Responsable|Empleado)$", message = "El rol debe ser Cocinero, Cajero, Responsable o Empleado")
            @RequestParam(required = false) String rol,

            @Parameter(description = "Fecha mínima del período liquidado (dd-MM-yyyy)", example = "01-01-2026")
            @RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate fechaDesde,

            @Parameter(description = "Fecha máxima del período liquidado (dd-MM-yyyy)", example = "31-12-2026")
            @RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate fechaHasta,

            @Parameter(description = "Monto neto mínimo (debe ser igual o mayor que cero)", example = "50000")
            @DecimalMin(value = "0.00", message = "El monto mínimo no puede ser negativo")
            @RequestParam(required = false) BigDecimal montoMinimo,

            @Parameter(description = "Monto neto máximo (debe ser igual o mayor que cero)", example = "500000")
            @DecimalMin(value = "0.00", message = "El monto máximo no puede ser negativo")
            @RequestParam(required = false) BigDecimal montoMaximo) {

        return ResponseEntity.ok(liquidacionService.buscarHistorialFiltrado(
                festivalId, unidadVentaId, email, rol, fechaDesde, fechaHasta, montoMinimo, montoMaximo));
    }
}

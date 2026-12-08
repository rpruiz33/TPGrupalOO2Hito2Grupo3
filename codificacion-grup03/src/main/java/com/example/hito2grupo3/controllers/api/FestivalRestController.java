package com.example.hito2grupo3.controllers.api;

import java.net.URI;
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

import com.example.hito2grupo3.dto.FestivalDTO;
import com.example.hito2grupo3.services.IFestivalService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * Hito 3 - API REST de Festivales Gastronómicos (rpruiz33).
 */
@RestController
@RequestMapping(value = "/api/v1/festivales", produces = "application/json")
@Tag(name = "Festivales", description = "Alta y consulta filtrada de festivales y temporadas")
public class FestivalRestController {

    private final IFestivalService festivalService;

    public FestivalRestController(IFestivalService festivalService) {
        this.festivalService = festivalService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Crear un nuevo festival gastronómico",
            description = "Registra un festival validando nombre, rango de fechas (fin al menos 1 día posterior al inicio) "
                    + "y temporada (Invierno, Primavera, Verano, Otoño).")
    public ResponseEntity<FestivalDTO> crearFestival(
            @Valid @RequestBody FestivalDTO request) {
        FestivalDTO creado = festivalService.crearFestivalApi(request);
        return ResponseEntity
                .created(URI.create("/api/v1/festivales/" + creado.getId()))
                .body(creado);
    }

    @GetMapping
    @Operation(
            summary = "Listar y filtrar festivales",
            description = "Permite buscar festivales combinando hasta 7 parámetros: nombre parcial, temporada, estado lógico (activo), "
                    + "estado operativo, rango de fechas y unidad de venta participante.")
    public ResponseEntity<List<FestivalDTO>> listarFestivales(
            @Parameter(description = "Nombre del festival (búsqueda parcial)", example = "Epicentro")
            @RequestParam(required = false) String nombre,

            @Parameter(description = "Temporada: Invierno, Primavera, Verano u Otoño", example = "Primavera", schema = @Schema(allowableValues = { "Invierno", "Primavera", "Verano", "Otoño" }))
            @RequestParam(required = false) String temporada,

            @Parameter(description = "Estado lógico: true activo, false dado de baja", example = "true")
            @RequestParam(required = false) Boolean activo,

            @Parameter(description = "Estado operativo: En curso, Próximo, Finalizado o Dado de baja", example = "En curso", schema = @Schema(allowableValues = { "En curso", "Próximo", "Finalizado", "Dado de baja" }))
            @RequestParam(required = false) String estado,

            @Parameter(description = "Fecha mínima de vigencia (dd-MM-yyyy)", example = "01-01-2026")
            @RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate fechaDesde,

            @Parameter(description = "Fecha máxima de vigencia (dd-MM-yyyy)", example = "31-12-2026")
            @RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate fechaHasta,

            @Parameter(description = "ID de una unidad de venta habilitada en el festival", example = "1")
            @RequestParam(required = false) Long unidadVentaId) {

        return ResponseEntity.ok(festivalService.buscarFiltrados(
                nombre, temporada, activo, estado, fechaDesde, fechaHasta, unidadVentaId));
    }
}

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
import org.springframework.validation.annotation.Validated;

import com.example.hito2grupo3.dto.ApiErrorDTO;
import com.example.hito2grupo3.dto.FestivalDTO;
import com.example.hito2grupo3.services.IFestivalService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Hito 3 - API REST de Festivales Gastronómicos (rpruiz33).
 */
@RestController
@Validated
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
            description = "Registra un festival validando nombre y rango de fechas (fin al menos 1 día posterior al inicio). "
                    + "La temporada se calcula automáticamente desde la fecha de inicio.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Festival creado correctamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = FestivalDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "activo": true,
                                      "cantidadUnidades": 2,
                                      "diasDuracion": 15,
                                      "estado": "Próximo",
                                      "fechaFin": "2027-01-15",
                                      "fechaInicio": "2027-01-01",
                                      "id": 4,
                                      "nombre": "Epicentro Gourmet Verano 2027",
                                      "unidadesVentaIds": [1, 2]
                                    }"""))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o rango de fechas incorrecto",
                    content = @Content(schema = @Schema(implementation = ApiErrorDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "timestamp": "26-11-2026 11:00",
                                      "status": 400,
                                      "error": "Bad Request",
                                      "mensaje": "Error de validación",
                                      "detalles": ["La fecha de inicio debe ser anterior o igual a la fecha de finalización"]
                                    }"""))),
            @ApiResponse(responseCode = "404", description = "Una o más unidades de venta indicadas no existen",
                    content = @Content(schema = @Schema(implementation = ApiErrorDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "timestamp": "26-11-2026 11:00",
                                      "status": 404,
                                      "error": "Not Found",
                                      "mensaje": "Todas las unidades indicadas deben existir.",
                                      "detalles": null
                                    }""")))
    })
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
            description = "Permite buscar festivales combinando hasta 5 parámetros: nombre parcial, estado lógico (activo), "
                    + "estado operativo y rango de fechas.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado de festivales que coinciden con los filtros",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = FestivalDTO.class)),
                            examples = @ExampleObject(value = """
                                    [
                                      {
                                        "activo": true,
                                        "cantidadUnidades": 2,
                                        "diasDuracion": 15,
                                        "estado": "Próximo",
                                        "fechaFin": "2027-01-15",
                                        "fechaInicio": "2027-01-01",
                                        "id": 4,
                                        "nombre": "Epicentro Gourmet Verano 2027",
                                        "temporada": "Verano",
                                        "unidadesVentaIds": [1, 2]
                                      }
                                    ]"""))),
            @ApiResponse(responseCode = "400", description = "Rango de fechas inválido",
                    content = @Content(schema = @Schema(implementation = ApiErrorDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "timestamp": "26-11-2026 11:00",
                                      "status": 400,
                                      "error": "Bad Request",
                                      "mensaje": "La fecha desde no puede ser posterior a la fecha hasta.",
                                      "detalles": null
                                    }"""))),
            @ApiResponse(responseCode = "404", description = "No se encontraron festivales que coincidan con los filtros",
                    content = @Content(schema = @Schema(implementation = ApiErrorDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "timestamp": "26-11-2026 11:00",
                                      "status": 404,
                                      "error": "Not Found",
                                      "mensaje": "No se encontraron festivales que coincidan con los filtros aplicados.",
                                      "detalles": null
                                    }""")))
    })
    public ResponseEntity<List<FestivalDTO>> listarFestivales(
            @Parameter(description = "Búsqueda parcial por nombre (máximo 100 caracteres)", example = "Epicentro")
            @Size(max = 100, message = "El nombre del festival no puede superar los 100 caracteres")
            @RequestParam(required = false) String nombre,

            @Parameter(description = "Estado lógico: true activo, false dado de baja", example = "true")
            @RequestParam(required = false) Boolean activo,

            @Parameter(description = "Estado operativo calculado", schema = @Schema(allowableValues = { "En curso", "Próximo", "Finalizado", "Dado de baja" }))
            @Pattern(regexp = "(?i)^(En curso|Próximo|Finalizado|Dado de baja)$", message = "El estado debe ser En curso, Próximo, Finalizado o Dado de baja")
            @RequestParam(required = false) String estado,

            @Parameter(description = "Fecha mínima de vigencia (dd-MM-yyyy)", example = "01-01-2026")
            @RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate fechaDesde,

            @Parameter(description = "Fecha máxima de vigencia (dd-MM-yyyy)", example = "31-12-2026")
            @RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate fechaHasta) {

        return ResponseEntity.ok(festivalService.buscarFiltrados(
                nombre, null, activo, estado, fechaDesde, fechaHasta, null));
    }
}

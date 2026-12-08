
package com.example.hito2grupo3.controllers.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.hito2grupo3.dto.api.UnidadVentaAltaDTO;
import com.example.hito2grupo3.dto.api.UnidadVentaResponseDTO;
import com.example.hito2grupo3.services.api.IUnidadVentaApiService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/unidades-venta")
@Tag(
    name = "Unidades de Venta",
    description = "Registro y consulta de unidades de venta"
)
public class UnidadVentaRestController {

    private final IUnidadVentaApiService unidadVentaApiService;

    public UnidadVentaRestController(
            IUnidadVentaApiService unidadVentaApiService) {
        this.unidadVentaApiService = unidadVentaApiService;
    }

    @PostMapping
    @Operation(
        summary = "Registrar una unidad de venta",
        description = "Registra un Food Truck o Puesto Desarmable junto con su responsable."
    )
    public ResponseEntity<UnidadVentaResponseDTO> registrar(
            @Valid @RequestBody UnidadVentaAltaDTO request) {

        UnidadVentaResponseDTO respuesta =
                unidadVentaApiService.registrar(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(respuesta);
    }

    @GetMapping
    @Operation(
        summary = "Buscar unidades de venta por filtros",
        description = "Permite consultar unidades de venta filtrando por nombre comercial, tipo de unidad y estado."
    )
    public ResponseEntity<List<UnidadVentaResponseDTO>> buscarFiltradas(

            @Parameter(description = "Nombre comercial (búsqueda parcial)")
            @RequestParam(required = false) String nombreComercial,

            @Parameter(description = "Tipo: FOOD_TRUCK o PUESTO_DESARMABLE")
            @RequestParam(required = false) String tipoUnidad,

            @Parameter(description = "Estado de la unidad: true activa, false inactiva")
            @RequestParam(required = false) Boolean activo) {

        List<UnidadVentaResponseDTO> resultado =
                unidadVentaApiService.buscarFiltradas(
                        nombreComercial,
                        tipoUnidad,
                        activo
                );

        return ResponseEntity.ok(resultado);
    }
}

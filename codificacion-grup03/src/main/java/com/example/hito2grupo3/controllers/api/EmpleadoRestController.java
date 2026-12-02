
package com.example.hito2grupo3.controllers.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.hito2grupo3.dto.EmpleadoDTO;
import com.example.hito2grupo3.entities.Staff;
import com.example.hito2grupo3.services.IEmpleadoService;
import com.example.hito2grupo3.services.api.IEmpleadoApiService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/empleados")
@Tag(name = "Empleados", description = "Gestión y consulta de empleados")
public class EmpleadoRestController {

    private final IEmpleadoService empleadoService;
    private final IEmpleadoApiService empleadoApiService;

    public EmpleadoRestController(
            IEmpleadoService empleadoService,
            IEmpleadoApiService empleadoApiService) {
        this.empleadoService = empleadoService;
        this.empleadoApiService = empleadoApiService;
    }

    @GetMapping
    @Operation(
        summary = "Buscar empleados por filtros",
        description = "Permite buscar empleados de una unidad de venta filtrando por nombre, apellido, DNI, estado, rol y email."
    )
    public ResponseEntity<List<EmpleadoDTO>> buscarEmpleados(

        @Parameter(description = "ID de la unidad de venta")
        @RequestParam(required = false) Long unidadId,

        @Parameter(description = "Nombre del empleado")
        @RequestParam(required = false) String nombre,

        @Parameter(description = "Apellido del empleado")
        @RequestParam(required = false) String apellido,

        @Parameter(description = "DNI del empleado")
        @RequestParam(required = false) String dni,

        @Parameter(description = "Estado: ACTIVOS, INACTIVOS o TODOS")
        @RequestParam(defaultValue = "TODOS") String estado,

        @Parameter(description = "Rol del empleado")
        @RequestParam(required = false) String rol,

        @Parameter(description = "Correo electrónico")
        @RequestParam(required = false) String email
    ) {

        List<Staff> empleados = empleadoService.filtrarEmpleadosPorUnidad(
            unidadId,
            nombre,
            apellido,
            dni,
            estado,
            rol,
            email
        );

        List<EmpleadoDTO> resultado = empleados.stream()
            .map(empleado ->
                empleadoService.obtenerDtoPorId(empleado.getId())
            )
            .toList();

        return ResponseEntity.ok(resultado);
    }

    @PostMapping
    @Operation(
        summary = "Dar de alta un empleado",
        description = "Registra un empleado mediante campos individuales, crea su usuario y lo asocia a la unidad de venta indicada."
    )
    public ResponseEntity<EmpleadoDTO> crearEmpleado(
            @Valid @ModelAttribute EmpleadoDTO dto) {

        EmpleadoDTO respuesta = empleadoApiService.crear(dto);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(respuesta);
    }
}

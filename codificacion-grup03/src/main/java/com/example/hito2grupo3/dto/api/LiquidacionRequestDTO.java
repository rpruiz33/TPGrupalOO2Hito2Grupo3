package com.example.hito2grupo3.dto.api;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO de entrada para ejecutar o simular una liquidación de haberes vía API REST.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Parámetros para calcular o registrar liquidaciones de haberes")
public class LiquidacionRequestDTO {

    @NotNull(message = "El ID del festival es obligatorio")
    @Positive(message = "El ID del festival debe ser positivo")
    @Schema(description = "Elegí el festival para el que querés calcular y registrar las liquidaciones. Ingresá un número entero positivo.", example = "1", minimum = "1")
    private Long festivalId;

    @Positive(message = "El ID de la unidad de venta debe ser positivo")
    @Schema(description = "Opcional. Indicá el ID entero positivo de una unidad para limitar el cálculo; si lo dejás vacío, se considerarán todas las unidades del festival.", example = "1", minimum = "1")
    private Long unidadVentaId;

    @Email(message = "El email del empleado debe tener un formato válido")
    @Schema(description = "Opcional. Ingresá el correo completo del empleado si querés calcular solo su liquidación.", example = "cajero@epicentro.com")
    private String emailEmpleado;

    @Size(max = 50, message = "El código comercial no puede superar los 50 caracteres")
    @Schema(description = "Opcional. Ingresá el código comercial de la unidad (máximo 50 caracteres).", example = "FT-0000001", maxLength = 50)
    private String codigoUnidad;
}


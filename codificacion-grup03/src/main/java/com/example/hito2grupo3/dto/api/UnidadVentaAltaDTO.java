
package com.example.hito2grupo3.dto.api;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Datos necesarios para registrar una unidad de venta y su responsable")
public class UnidadVentaAltaDTO {

    // Datos generales de la unidad de venta

    @NotBlank(message = "El nombre comercial es obligatorio")
    @Size(min = 2, max = 50, message = "El nombre comercial debe tener entre 2 y 50 caracteres")
    @Schema(description = "Nombre comercial de la unidad", example = "Sabores del Sur")
    private String nombreComercial;

    @NotNull(message = "La superficie es obligatoria")
    @DecimalMin(value = "0.01", message = "La superficie debe ser mayor que cero")
    @Digits(integer = 6, fraction = 2, message = "La superficie admite hasta 6 enteros y 2 decimales")
    @Schema(description = "Superficie de la unidad en metros cuadrados", example = "25.50")
    private BigDecimal superficieM2;

    @NotBlank(message = "El tipo de unidad es obligatorio")
    @Pattern(
        regexp = "FOOD_TRUCK|PUESTO_DESARMABLE",
        message = "El tipo debe ser FOOD_TRUCK o PUESTO_DESARMABLE"
    )
    @Schema(description = "Tipo de unidad de venta", example = "FOOD_TRUCK")
    private String tipoUnidad;

    // Datos específicos de FoodTruck

    @Schema(description = "Patente del Food Truck. Obligatoria para este tipo de unidad", example = "AB123CD")
    private String patente;

    @Schema(description = "Indica si el Food Truck requiere electricidad", example = "true")
    private Boolean requiereElectricidad;

    // Datos específicos de PuestoDesarmable

    @Schema(description = "Cantidad de carpas. Obligatoria para un Puesto Desarmable", example = "2")
    private Integer cantidadCarpas;

    @Schema(description = "Tiempo de montaje en minutos. Obligatorio para un Puesto Desarmable", example = "30")
    private Integer tiempoMontajeMin;

    // Datos del responsable

    @NotBlank(message = "El nombre del responsable es obligatorio")
    @Size(min = 2, max = 50, message = "El nombre debe tener entre 2 y 50 caracteres")
    @Schema(description = "Nombre del responsable", example = "Juan")
    private String nombre;

    @NotBlank(message = "El apellido del responsable es obligatorio")
    @Size(min = 2, max = 50, message = "El apellido debe tener entre 2 y 50 caracteres")
    @Schema(description = "Apellido del responsable", example = "Pérez")
    private String apellido;

    @NotBlank(message = "El DNI es obligatorio")
    @Pattern(regexp = "^[0-9]{7,8}$", message = "El DNI debe contener 7 u 8 dígitos numéricos")
    @Schema(description = "DNI del responsable, sin puntos", example = "35123456")
    private String dni;

    @NotNull(message = "La fecha de nacimiento es obligatoria")
    @JsonFormat(pattern = "dd-MM-yyyy")
    @Schema(description = "Fecha de nacimiento del responsable", example = "21-05-2000")
    private LocalDate fechaNacimiento;

    @NotNull(message = "La fecha de ingreso es obligatoria")
    @JsonFormat(pattern = "dd-MM-yyyy")
    @Schema(description = "Fecha de ingreso del responsable", example = "01-03-2025")
    private LocalDate fechaIngreso;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email debe tener un formato válido")
    @Schema(description = "Correo electrónico del responsable", example = "juan@gmail.com")
    private String email;

    @Schema(description = "Contraseña del responsable. Obligatoria únicamente si es un responsable nuevo", example = "Clave1234")
    private String password;
}

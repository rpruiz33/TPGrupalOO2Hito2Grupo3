
package com.example.hito2grupo3.dto.api;

import java.math.BigDecimal;

import com.example.hito2grupo3.entities.FoodTruck;
import com.example.hito2grupo3.entities.PuestoDesarmable;
import com.example.hito2grupo3.entities.UnidadVenta;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Datos de respuesta de una unidad de venta")
public class UnidadVentaResponseDTO {

    private Long id;

    private String codigo;

    private String nombreComercial;

    private BigDecimal superficieM2;

    private String tipoUnidad;

    private String patente;

    private Boolean requiereElectricidad;

    private Integer cantidadCarpas;

    private Integer tiempoMontajeMin;

    @Schema(description = "Nombre completo del responsable de la unidad")
    private String responsableNombre;

    private Boolean activo;

    public static UnidadVentaResponseDTO desde(UnidadVenta unidad) {

        UnidadVentaResponseDTO dto = new UnidadVentaResponseDTO();

        dto.setId(unidad.getId());
        dto.setCodigo(unidad.getCodigo());
        dto.setNombreComercial(unidad.getNombreComercial());
        dto.setSuperficieM2(unidad.getSuperficieM2());
        dto.setActivo(unidad.isActivo());

        if (unidad instanceof FoodTruck foodTruck) {

            dto.setTipoUnidad("FOOD_TRUCK");
            dto.setPatente(foodTruck.getPatente());
            dto.setRequiereElectricidad(foodTruck.isRequiereElectricidad());

        } else if (unidad instanceof PuestoDesarmable puesto) {

            dto.setTipoUnidad("PUESTO_DESARMABLE");
            dto.setCantidadCarpas(puesto.getCantidadCarpas());
            dto.setTiempoMontajeMin(puesto.getTiempoMontajeMin());
        }

        if (unidad.getResponsable() != null) {
            dto.setResponsableNombre(
                unidad.getResponsable().getNombre() + " "
                + unidad.getResponsable().getApellido()
            );
        }

        return dto;
    }
}

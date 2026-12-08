package com.example.hito2grupo3.services;
import java.math.BigDecimal;
import java.time.LocalDate;
import com.example.hito2grupo3.entities.UnidadVenta;

public interface IRegistroUnidadVentaService {

    UnidadVenta registrar(
            String nombreComercial,
            BigDecimal superficieM2,
            String tipoUnidad,
            String patente,
            Boolean requiereElectricidad,
            Integer cantidadCarpas,
            Integer tiempoMontajeMin,
            String nombre,
            String apellido,
            String dni,
            LocalDate fechaNacimiento,
            LocalDate fechaIngreso,
            String email,
            String password
    );
}

package com.example.hito2grupo3.services.api.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.hito2grupo3.dto.EmpleadoDTO;
import com.example.hito2grupo3.entities.Staff;
import com.example.hito2grupo3.entities.UnidadVenta;
import com.example.hito2grupo3.repositories.UnidadVentaRepository;
import com.example.hito2grupo3.services.IEmpleadoService;
import com.example.hito2grupo3.services.api.IEmpleadoApiService;

@Service
public class EmpleadoApiServiceImpl implements IEmpleadoApiService {

    private final IEmpleadoService empleadoService;
    private final UnidadVentaRepository unidadVentaRepository;

    public EmpleadoApiServiceImpl(
            IEmpleadoService empleadoService,
            UnidadVentaRepository unidadVentaRepository) {
        this.empleadoService = empleadoService;
        this.unidadVentaRepository = unidadVentaRepository;
    }

    @Override
    @Transactional
    public EmpleadoDTO crear(EmpleadoDTO request) {

        if (request.getUnidadVentaId() == null) {
            throw new IllegalArgumentException(
                    "Debe indicar la unidad de venta.");
        }

        UnidadVenta unidad = unidadVentaRepository
                .findById(request.getUnidadVentaId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "La unidad de venta indicada no existe."));

        // Crear el empleado utilizando el servicio existente.
        Staff nuevoStaff = empleadoService.crearEmpleado(request);

        // Asociar el empleado a la unidad de venta.
        unidad.getStaffAsignado().add(nuevoStaff);

        // Guardar la relación en unidad_venta_staff.
        unidadVentaRepository.save(unidad);

        return empleadoService.obtenerDtoPorId(nuevoStaff.getId());
    }
}

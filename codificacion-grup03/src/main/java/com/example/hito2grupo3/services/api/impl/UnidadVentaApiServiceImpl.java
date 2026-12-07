package com.example.hito2grupo3.services.api.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.hito2grupo3.dto.api.UnidadVentaAltaDTO;
import com.example.hito2grupo3.dto.api.UnidadVentaResponseDTO;
import com.example.hito2grupo3.entities.UnidadVenta;
import com.example.hito2grupo3.repositories.UnidadVentaRepository;
import com.example.hito2grupo3.services.IRegistroUnidadVentaService;
import com.example.hito2grupo3.services.api.IUnidadVentaApiService;

@Service
public class UnidadVentaApiServiceImpl implements IUnidadVentaApiService {

    private final IRegistroUnidadVentaService registroUnidadVentaService;
    private final UnidadVentaRepository unidadVentaRepository;

    public UnidadVentaApiServiceImpl(
            IRegistroUnidadVentaService registroUnidadVentaService,
            UnidadVentaRepository unidadVentaRepository) {
        this.registroUnidadVentaService = registroUnidadVentaService;
        this.unidadVentaRepository = unidadVentaRepository;
    }

    @Override
    @Transactional
    public UnidadVentaResponseDTO registrar(UnidadVentaAltaDTO request) {

        UnidadVenta unidad = registroUnidadVentaService.registrar(
                request.getNombreComercial(),
                request.getSuperficieM2(),
                request.getTipoUnidad(),
                request.getPatente(),
                request.getRequiereElectricidad(),
                request.getCantidadCarpas(),
                request.getTiempoMontajeMin(),
                request.getNombre(),
                request.getApellido(),
                request.getDni(),
                request.getFechaNacimiento(),
                request.getFechaIngreso(),
                request.getEmail(),
                request.getPassword());

        return UnidadVentaResponseDTO.desde(unidad);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UnidadVentaResponseDTO> buscarFiltradas(
            String nombreComercial,
            String tipoUnidad,
            Boolean activo) {

        String nombreNormalizado = (nombreComercial == null
                || nombreComercial.isBlank())
                        ? null
                        : nombreComercial.trim();

        String tipoNormalizado = (tipoUnidad == null
                || tipoUnidad.isBlank())
                        ? null
                        : tipoUnidad.trim().toUpperCase();

        if (tipoNormalizado != null
                && !tipoNormalizado.equals("FOOD_TRUCK")
                && !tipoNormalizado.equals("PUESTO_DESARMABLE")) {
            throw new IllegalArgumentException(
                    "El tipo de unidad debe ser FOOD_TRUCK o PUESTO_DESARMABLE.");
        }

        return unidadVentaRepository.buscarFiltradas(
                        nombreNormalizado,
                        tipoNormalizado,
                        activo)
                .stream()
                .map(UnidadVentaResponseDTO::desde)
                .toList();
    }
}
package com.example.hito2grupo3.services.api;

import java.util.List;

import com.example.hito2grupo3.dto.api.UnidadVentaAltaDTO;
import com.example.hito2grupo3.dto.api.UnidadVentaResponseDTO;

public interface IUnidadVentaApiService {

    UnidadVentaResponseDTO registrar(UnidadVentaAltaDTO request);

    List<UnidadVentaResponseDTO> buscarFiltradas(
            String nombreComercial,
            String tipoUnidad,
            Boolean activo);
}
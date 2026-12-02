package com.example.hito2grupo3.services;

import java.util.List;
import java.time.LocalDate;

import com.example.hito2grupo3.dto.FestivalDTO;
import com.example.hito2grupo3.entities.Festival;

public interface IFestivalService {

    List<Festival> listarTodos();

    List<FestivalDTO> listarTodosDTO();

    Festival buscarPorId(Long id);

    FestivalDTO obtenerDtoPorId(Long id);

    Festival crearFestival(FestivalDTO dto);

    Festival actualizarFestival(Long id, FestivalDTO dto);

    void desasociarUnidadDeFestival(Long festivalId, Long unidadVentaId);

    void darDeBaja(Long id);

    void reactivar(Long id);

    void eliminarFestival(Long id);

    List<Festival> buscarFestivalesActivosPorUnidadVenta(Long id);

    List<Festival> buscarFestivalesActivosPorUnidadVenta(Long id, LocalDate fecha);

    FestivalDTO crearFestivalApi(FestivalDTO request);

    List<FestivalDTO> buscarFiltrados(
            String nombre,
            String temporada,
            Boolean activo,
            String estado,
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            Long unidadVentaId);
}


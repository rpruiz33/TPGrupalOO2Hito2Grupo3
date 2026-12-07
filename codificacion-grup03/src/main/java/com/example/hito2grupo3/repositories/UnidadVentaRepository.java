package com.example.hito2grupo3.repositories;

import java.util.Optional;
import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;
import com.example.hito2grupo3.entities.UnidadVenta;

public interface UnidadVentaRepository
        extends JpaRepository<UnidadVenta, Long> {

    @Query("SELECT u FROM UnidadVenta u WHERE u.id = :id")
    @EntityGraph(attributePaths = "platosOfrecidos")
    Optional<UnidadVenta> buscarPorIdConPlatos(@Param("id") Long id);

    @Query("""
    SELECT DISTINCT u
    FROM UnidadVenta u
    JOIN u.staffAsignado s
    WHERE s.id = :staffId
""")
List<UnidadVenta> buscarPorStaffAsignado(@Param("staffId") Long staffId);
@Query("""
    SELECT DISTINCT u
    FROM UnidadVenta u
    LEFT JOIN u.staffAsignado s
    WHERE s.id = :staffId
       OR u.responsable.id = :staffId
""")
List<UnidadVenta> buscarPorStaffAsignadoOResponsable(
        @Param("staffId") Long staffId);

    // Verifica si ya existe una unidad con ese código
    boolean existsByCodigo(String codigo);
    Optional<UnidadVenta> findByCodigo(String codigo);
    Optional<UnidadVenta> findByCodigoIgnoreCase(String codigo);
    List<UnidadVenta> findByCodigoStartingWith(String prefijo);
    List<UnidadVenta> findByActivoTrue();

    Optional<UnidadVenta> findByResponsable_Id(long responsableId);

    @EntityGraph(attributePaths = "responsable")
    @Query("""
            SELECT u
            FROM UnidadVenta u
            WHERE
                (:nombreComercial IS NULL OR
                    LOWER(u.nombreComercial) LIKE
                    LOWER(CONCAT('%', :nombreComercial, '%')))
                AND
                (:activo IS NULL OR u.activo = :activo)
                AND
                (
                    :tipoUnidad IS NULL
                    OR (:tipoUnidad = 'FOOD_TRUCK' AND TYPE(u) = FoodTruck)
                    OR (:tipoUnidad = 'PUESTO_DESARMABLE' AND TYPE(u) = PuestoDesarmable)
                )
            ORDER BY u.nombreComercial
            """)
    List<UnidadVenta> buscarFiltradas(
            @Param("nombreComercial") String nombreComercial,
            @Param("tipoUnidad") String tipoUnidad,
            @Param("activo") Boolean activo);

    @Modifying
    @Transactional
    @Query("UPDATE UnidadVenta u SET u.activo = false WHERE u.id = :id AND u.activo = true")
    int darDeBaja(@Param("id") Long id);

    @Modifying
    @Transactional
    @Query("UPDATE UnidadVenta u SET u.activo = true WHERE u.id = :id AND u.activo = false")
    int reactivar(@Param("id") Long id);
    long countByActivoTrue();
}

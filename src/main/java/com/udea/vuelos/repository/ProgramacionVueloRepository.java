package com.udea.vuelos.repository;

import com.udea.vuelos.domain.ProgramacionVuelo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface ProgramacionVueloRepository extends JpaRepository<ProgramacionVuelo, Long> {

    Page<ProgramacionVuelo> findByNumeroVueloIgnoreCase(String numeroVuelo, Pageable pageable);

    @Query("""
            select v from ProgramacionVuelo v
            where lower(v.aerolinea.nombre) = lower(:aerolinea)
               or lower(v.aerolinea.codigoIata) = lower(:aerolinea)
            """)
    Page<ProgramacionVuelo> buscarPorAerolinea(@Param("aerolinea") String aerolinea, Pageable pageable);

    boolean existsByNumeroVueloIgnoreCaseAndFechaHoraSalida(String numeroVuelo, LocalDateTime fechaHoraSalida);
}

package com.udea.vuelos.repository;

import com.udea.vuelos.domain.ProgramacionVuelo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;

public interface ProgramacionVueloRepository extends JpaRepository<ProgramacionVuelo, Long> {

    Page<ProgramacionVuelo> findByNumeroVueloIgnoreCase(String numeroVuelo, Pageable pageable);

    @Query("select v from ProgramacionVuelo v where v.aerolinea.id in :ids")
    Page<ProgramacionVuelo> buscarPorAerolineas(@Param("ids") Collection<Long> ids, Pageable pageable);

    boolean existsByNumeroVueloIgnoreCaseAndFechaHoraSalida(String numeroVuelo, LocalDateTime fechaHoraSalida);
}

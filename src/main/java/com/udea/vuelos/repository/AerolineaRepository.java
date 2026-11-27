package com.udea.vuelos.repository;

import com.udea.vuelos.domain.Aerolinea;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AerolineaRepository extends JpaRepository<Aerolinea, Long> {

    boolean existsByCodigoIataIgnoreCase(String codigoIata);
}

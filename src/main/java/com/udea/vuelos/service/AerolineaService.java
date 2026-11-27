package com.udea.vuelos.service;

import com.udea.vuelos.domain.Aerolinea;
import com.udea.vuelos.dto.AerolineaDto;
import com.udea.vuelos.dto.AerolineaRequest;
import com.udea.vuelos.dto.PaginaAerolineas;
import com.udea.vuelos.exception.ConflictoException;
import com.udea.vuelos.exception.RecursoNoEncontradoException;
import com.udea.vuelos.repository.AerolineaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AerolineaService {

    private static final Logger log = LoggerFactory.getLogger(AerolineaService.class);

    private final AerolineaRepository repositorio;

    public AerolineaService(AerolineaRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Cacheable(cacheNames = "aerolineas",
            key = "'p' + #pageable.pageNumber + ':s' + #pageable.pageSize + ':' + #pageable.sort")
    @Transactional(readOnly = true)
    public PaginaAerolineas listar(Pageable pageable) {
        log.info("Consultando BD (aerolineas) pagina={} tamano={} orden={}",
                pageable.getPageNumber(), pageable.getPageSize(), pageable.getSort());
        Page<Aerolinea> pagina = repositorio.findAll(pageable);
        return new PaginaAerolineas(pagina.map(AerolineaDto::desde).getContent(),
                pagina.getNumber(), pagina.getSize(), pagina.getTotalElements());
    }

    @Cacheable(cacheNames = "aerolinea", key = "#id")
    @Transactional(readOnly = true)
    public AerolineaDto obtener(Long id) {
        log.info("Consultando BD (aerolinea) id={}", id);
        return repositorio.findById(id).map(AerolineaDto::desde)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la aerolínea con id " + id));
    }

    @CacheEvict(cacheNames = {"aerolineas", "aerolinea"}, allEntries = true)
    @Transactional
    public AerolineaDto crear(AerolineaRequest req) {
        String codigo = req.codigoIata().trim().toUpperCase(Locale.ROOT);
        if (repositorio.existsByCodigoIataIgnoreCase(codigo)) {
            throw new ConflictoException("Ya existe una aerolínea con código IATA " + codigo);
        }
        Aerolinea guardada = repositorio.save(new Aerolinea(codigo, req.nombre().trim(), req.pais().trim()));
        return AerolineaDto.desde(guardada);
    }
}

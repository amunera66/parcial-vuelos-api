package com.udea.vuelos.service;

import com.udea.vuelos.domain.Aerolinea;
import com.udea.vuelos.domain.EstadoVuelo;
import com.udea.vuelos.domain.ProgramacionVuelo;
import com.udea.vuelos.dto.PaginaVuelos;
import com.udea.vuelos.dto.VueloDto;
import com.udea.vuelos.dto.VueloRequest;
import com.udea.vuelos.exception.ConflictoException;
import com.udea.vuelos.exception.RecursoNoEncontradoException;
import com.udea.vuelos.repository.AerolineaRepository;
import com.udea.vuelos.repository.ProgramacionVueloRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

@Service
public class VueloService {

    private static final Logger log = LoggerFactory.getLogger(VueloService.class);

    private final ProgramacionVueloRepository vuelos;
    private final AerolineaRepository aerolineas;

    public VueloService(ProgramacionVueloRepository vuelos, AerolineaRepository aerolineas) {
        this.vuelos = vuelos;
        this.aerolineas = aerolineas;
    }

    /**
     * Busca por número de vuelo, por aerolínea (nombre o código) o lista todos.
     * La clave de caché incluye los filtros, la página, el tamaño y el orden.
     */
    @Cacheable(cacheNames = "vuelos",
            key = "'num=' + #numeroVuelo + ':aer=' + #aerolinea + ':p' + #pageable.pageNumber"
                    + " + ':s' + #pageable.pageSize + ':' + #pageable.sort")
    @Transactional(readOnly = true)
    public PaginaVuelos buscar(String numeroVuelo, String aerolinea, Pageable pageable) {
        log.info("Consultando BD (vuelos) numeroVuelo={} aerolinea={} pagina={} tamano={} orden={}",
                numeroVuelo, aerolinea, pageable.getPageNumber(), pageable.getPageSize(), pageable.getSort());
        Page<ProgramacionVuelo> pagina;
        if (numeroVuelo != null) {
            pagina = vuelos.findByNumeroVueloIgnoreCase(numeroVuelo, pageable);
        } else if (aerolinea != null) {
            pagina = vuelos.buscarPorAerolineas(idsDeAerolinea(aerolinea), pageable);
        } else {
            pagina = vuelos.findAll(pageable);
        }
        return new PaginaVuelos(pagina.map(VueloDto::desde).getContent(),
                pagina.getNumber(), pagina.getSize(), pagina.getTotalElements());
    }

    /**
     * Ids de las aerolíneas cuyo nombre o código coincide con el texto, sin distinguir
     * mayúsculas ni tildes ("Rapido Ochoa" encuentra "Rápido Ochoa"). Las aerolíneas son pocas.
     */
    private List<Long> idsDeAerolinea(String texto) {
        String buscado = normalizar(texto);
        List<Long> ids = aerolineas.findAll().stream()
                .filter(a -> normalizar(a.getNombre()).equals(buscado) || normalizar(a.getCodigoIata()).equals(buscado))
                .map(Aerolinea::getId)
                .toList();
        return ids.isEmpty() ? List.of(-1L) : ids;
    }

    private static String normalizar(String valor) {
        String sinTildes = Normalizer.normalize(valor.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sinTildes.replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    @Cacheable(cacheNames = "vuelo", key = "#id")
    @Transactional(readOnly = true)
    public VueloDto obtener(Long id) {
        log.info("Consultando BD (vuelo) id={}", id);
        return vuelos.findById(id).map(VueloDto::desde)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el vuelo con id " + id));
    }

    @CacheEvict(cacheNames = {"vuelos", "vuelo"}, allEntries = true)
    @Transactional
    public VueloDto crear(VueloRequest req) {
        Aerolinea aerolinea = aerolineas.findById(req.aerolineaId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe la aerolínea con id " + req.aerolineaId()));
        String numero = req.numeroVuelo().trim().toUpperCase(Locale.ROOT);
        if (vuelos.existsByNumeroVueloIgnoreCaseAndFechaHoraSalida(numero, req.fechaHoraSalida())) {
            throw new ConflictoException("Ya existe el vuelo " + numero + " con salida " + req.fechaHoraSalida());
        }
        ProgramacionVuelo vuelo = new ProgramacionVuelo(numero, aerolinea,
                req.origen().toUpperCase(Locale.ROOT), req.destino().toUpperCase(Locale.ROOT),
                req.fechaHoraSalida(), req.fechaHoraLlegada(), req.terminal().trim(), req.puertaEmbarque().trim(),
                req.estado() != null ? req.estado() : EstadoVuelo.PROGRAMADO);
        return VueloDto.desde(vuelos.saveAndFlush(vuelo));
    }
}

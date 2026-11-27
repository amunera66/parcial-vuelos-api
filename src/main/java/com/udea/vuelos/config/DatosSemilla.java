package com.udea.vuelos.config;

import com.udea.vuelos.domain.Aerolinea;
import com.udea.vuelos.domain.ProgramacionVuelo;
import com.udea.vuelos.repository.AerolineaRepository;
import com.udea.vuelos.repository.ProgramacionVueloRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static com.udea.vuelos.domain.EstadoVuelo.*;

/**
 * Carga aerolíneas y vuelos de ejemplo del Aeropuerto Internacional María José Córdova (MJC)
 * si la base de datos está vacía. Todos los vuelos salen de MJC o llegan a MJC.
 */
@Component
public class DatosSemilla implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatosSemilla.class);

    private final AerolineaRepository aerolineas;
    private final ProgramacionVueloRepository vuelos;

    public DatosSemilla(AerolineaRepository aerolineas, ProgramacionVueloRepository vuelos) {
        this.aerolineas = aerolineas;
        this.vuelos = vuelos;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (aerolineas.count() > 0) {
            log.info("Datos semilla omitidos: la base de datos ya tiene información");
            return;
        }
        Aerolinea to = aerolineas.save(new Aerolinea("TO", "Transoriente", "Colombia"));
        Aerolinea ro = aerolineas.save(new Aerolinea("RO", "Rápido Ochoa", "Colombia"));
        Aerolinea fb = aerolineas.save(new Aerolinea("FB", "Flota Bernal", "Colombia"));

        LocalDate hoy = LocalDate.now();
        LocalDate manana = hoy.plusDays(1);
        vuelos.saveAll(List.of(
                new ProgramacionVuelo("TO1234", to, "MJC", "CRT", en(hoy, 6, 0), en(hoy, 6, 55), "T1", "A1", ATERRIZADO),
                new ProgramacionVuelo("TO1235", to, "SNT", "MJC", en(hoy, 8, 15), en(hoy, 8, 45), "T1", "A2", DESPEGADO),
                new ProgramacionVuelo("RO0457", ro, "MJC", "CLD", en(hoy, 9, 30), en(hoy, 9, 55), "T1", "B1", ABORDANDO),
                new ProgramacionVuelo("FB2210", fb, "MJC", "PBR", en(hoy, 10, 40), en(hoy, 11, 30), "T2", "C3", RETRASADO),
                new ProgramacionVuelo("RO0458", ro, "LRC", "MJC", en(hoy, 12, 5), en(hoy, 13, 5), "T1", "B4", EN_HORARIO),
                new ProgramacionVuelo("TO0890", to, "MJC", "YRM", en(hoy, 14, 20), en(hoy, 14, 55), "T1", "A5", CANCELADO),
                new ProgramacionVuelo("FB2211", fb, "SHG", "MJC", en(hoy, 16, 0), en(hoy, 17, 5), "T2", "C1", PROGRAMADO),
                new ProgramacionVuelo("RO1120", ro, "MJC", "SNS", en(hoy, 18, 45), en(hoy, 19, 25), "T1", "B2", EN_HORARIO),
                new ProgramacionVuelo("TO2001", to, "MJC", "SHG", en(manana, 7, 10), en(manana, 8, 15), "T1", "A3", PROGRAMADO),
                new ProgramacionVuelo("FB3305", fb, "MJC", "LRC", en(manana, 11, 30), en(manana, 12, 35), "T2", "C2", PROGRAMADO)
        ));
        log.info("Datos semilla cargados: {} aerolíneas y {} vuelos", aerolineas.count(), vuelos.count());
    }

    private static LocalDateTime en(LocalDate dia, int hora, int minuto) {
        return LocalDateTime.of(dia, LocalTime.of(hora, minuto));
    }
}

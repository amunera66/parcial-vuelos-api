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

/** Carga aerolíneas y vuelos de ejemplo si la base de datos está vacía. */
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
        Aerolinea av = aerolineas.save(new Aerolinea("AV", "Avianca", "Colombia"));
        Aerolinea la = aerolineas.save(new Aerolinea("LA", "LATAM", "Chile"));
        Aerolinea p5 = aerolineas.save(new Aerolinea("P5", "Wingo", "Colombia"));

        LocalDate hoy = LocalDate.now();
        vuelos.saveAll(List.of(
                new ProgramacionVuelo("AV8402", av, "MDE", "BOG", en(hoy, 6, 0), en(hoy, 7, 5), "T1", "A3", ATERRIZADO),
                new ProgramacionVuelo("AV8405", av, "BOG", "MDE", en(hoy, 9, 30), en(hoy, 10, 35), "T1", "A7", DESPEGADO),
                new ProgramacionVuelo("AV0066", av, "MDE", "MIA", en(hoy, 13, 15), en(hoy, 17, 10), "T1", "B2", ABORDANDO),
                new ProgramacionVuelo("LA4251", la, "MDE", "LIM", en(hoy, 14, 40), en(hoy, 17, 55), "T1", "B5", RETRASADO),
                new ProgramacionVuelo("LA4012", la, "MDE", "CTG", en(hoy, 18, 20), en(hoy, 19, 35), "T1", "A1", EN_HORARIO),
                new ProgramacionVuelo("P57301", p5, "MDE", "PTY", en(hoy, 11, 0), en(hoy, 12, 45), "T1", "C1", CANCELADO),
                new ProgramacionVuelo("P57210", p5, "CUN", "MDE", en(hoy.plusDays(1), 7, 10), en(hoy.plusDays(1), 10, 25), "T1", "C3", PROGRAMADO),
                new ProgramacionVuelo("AV9324", av, "MDE", "MAD", en(hoy.plusDays(1), 21, 45), en(hoy.plusDays(2), 13, 50), "T1", "B8", PROGRAMADO)
        ));
        log.info("Datos semilla cargados: {} aerolíneas y {} vuelos", aerolineas.count(), vuelos.count());
    }

    private static LocalDateTime en(LocalDate dia, int hora, int minuto) {
        return LocalDateTime.of(dia, LocalTime.of(hora, minuto));
    }
}

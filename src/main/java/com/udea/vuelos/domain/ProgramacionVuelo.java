package com.udea.vuelos.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "programacion_vuelos",
        uniqueConstraints = @UniqueConstraint(name = "uk_vuelo_salida",
                columnNames = {"numero_vuelo", "fecha_hora_salida"}))
public class ProgramacionVuelo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_vuelo", nullable = false, length = 10)
    private String numeroVuelo;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "aerolinea_id", nullable = false)
    private Aerolinea aerolinea;

    @Column(nullable = false, length = 3)
    private String origen;

    @Column(nullable = false, length = 3)
    private String destino;

    @Column(name = "fecha_hora_salida", nullable = false)
    private LocalDateTime fechaHoraSalida;

    @Column(name = "fecha_hora_llegada", nullable = false)
    private LocalDateTime fechaHoraLlegada;

    @Column(nullable = false, length = 10)
    private String terminal;

    @Column(name = "puerta_embarque", nullable = false, length = 10)
    private String puertaEmbarque;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoVuelo estado;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    protected ProgramacionVuelo() {
    }

    public ProgramacionVuelo(String numeroVuelo, Aerolinea aerolinea, String origen, String destino,
                             LocalDateTime fechaHoraSalida, LocalDateTime fechaHoraLlegada,
                             String terminal, String puertaEmbarque, EstadoVuelo estado) {
        this.numeroVuelo = numeroVuelo;
        this.aerolinea = aerolinea;
        this.origen = origen;
        this.destino = destino;
        this.fechaHoraSalida = fechaHoraSalida;
        this.fechaHoraLlegada = fechaHoraLlegada;
        this.terminal = terminal;
        this.puertaEmbarque = puertaEmbarque;
        this.estado = estado;
    }

    @PrePersist
    void alCrear() {
        if (fechaCreacion == null) {
            fechaCreacion = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public String getNumeroVuelo() { return numeroVuelo; }
    public Aerolinea getAerolinea() { return aerolinea; }
    public String getOrigen() { return origen; }
    public String getDestino() { return destino; }
    public LocalDateTime getFechaHoraSalida() { return fechaHoraSalida; }
    public LocalDateTime getFechaHoraLlegada() { return fechaHoraLlegada; }
    public String getTerminal() { return terminal; }
    public String getPuertaEmbarque() { return puertaEmbarque; }
    public EstadoVuelo getEstado() { return estado; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
}

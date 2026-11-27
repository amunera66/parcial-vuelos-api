package com.udea.vuelos.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "aerolineas")
public class Aerolinea {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_iata", nullable = false, unique = true, length = 2)
    private String codigoIata;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 60)
    private String pais;

    protected Aerolinea() {
    }

    public Aerolinea(String codigoIata, String nombre, String pais) {
        this.codigoIata = codigoIata;
        this.nombre = nombre;
        this.pais = pais;
    }

    public Long getId() { return id; }
    public String getCodigoIata() { return codigoIata; }
    public String getNombre() { return nombre; }
    public String getPais() { return pais; }
}

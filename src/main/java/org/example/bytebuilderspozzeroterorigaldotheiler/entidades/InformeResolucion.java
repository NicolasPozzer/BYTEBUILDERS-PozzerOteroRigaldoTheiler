package org.example.bytebuilderspozzeroterorigaldotheiler.entidades;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/**
 *  Entidad - InformeResolucion
 *  @author Jose Nicolas Pozzer
 */
@Entity
@Table(name = "informes_resolucion")
public class InformeResolucion {

    // atributos
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "incidente_id", nullable = false)
    private Incidente incidente;

    /*
        transicion del historial (EN_PROCESO a RESUELTO) que origin este informe
        El unique = true, protege en la base de datos que una misma transicion de resolucion
        para que no pueda tener dos informes
     */
    @OneToOne(optional = false)
    @JoinColumn(name = "historial_estado_id", nullable = false, unique = true)
    private HistorialEstadoIncidente historialEstado;

    @Column(nullable = false, length = 2000)
    private String descripcionTrabajo;

    @Column(nullable = false)
    private LocalDateTime fechaHoraResolucion;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal costo;

    @Column(length = 2000)
    private String observaciones;

    @Column(nullable = false)
    private String responsable;


    // getters y setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Incidente getIncidente() {
        return incidente;
    }

    public void setIncidente(Incidente incidente) {
        this.incidente = incidente;
    }

    public HistorialEstadoIncidente getHistorialEstado() {
        return historialEstado;
    }

    public void setHistorialEstado(HistorialEstadoIncidente historialEstado) {
        this.historialEstado = historialEstado;
    }

    public String getDescripcionTrabajo() {
        return descripcionTrabajo;
    }

    public void setDescripcionTrabajo(String descripcionTrabajo) {
        this.descripcionTrabajo = descripcionTrabajo;
    }

    public LocalDateTime getFechaHoraResolucion() {
        return fechaHoraResolucion;
    }

    public void setFechaHoraResolucion(LocalDateTime fechaHoraResolucion) {
        this.fechaHoraResolucion = fechaHoraResolucion;
    }

    public BigDecimal getCosto() {
        return costo;
    }

    public void setCosto(BigDecimal costo) {
        this.costo = costo;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public String getResponsable() {
        return responsable;
    }

    public void setResponsable(String responsable) {
        this.responsable = responsable;
    }
}
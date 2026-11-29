package org.example.bytebuilderspozzeroterorigaldotheiler.Presentacion.informesresolucion;

import java.math.BigDecimal;

/**
 *  DTO - informes de resolucion
 *  @author Jose Nicolas Pozzer
 */
public class InformeResolucionDTO {

    private Long incidenteId;

    private String descripcionTrabajo;

    private BigDecimal costo;

    private String observaciones;

    private String responsable;

    public Long getIncidenteId() {
        return incidenteId;
    }

    public void setIncidenteId(Long incidenteId) {
        this.incidenteId = incidenteId;
    }

    public String getDescripcionTrabajo() {
        return descripcionTrabajo;
    }

    public void setDescripcionTrabajo(String descripcionTrabajo) {
        this.descripcionTrabajo = descripcionTrabajo;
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
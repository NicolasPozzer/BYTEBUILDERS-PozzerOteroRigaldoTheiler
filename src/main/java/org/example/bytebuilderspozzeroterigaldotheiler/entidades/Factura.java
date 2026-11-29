package org.example.bytebuilderspozzeroterigaldotheiler.entidades;

import java.time.LocalDate;
import java.time.YearMonth;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.Positive;

@Entity
public class Factura {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false) // optinal=false hace que no se pueda crear una factura sin
															// contrato
	@JoinColumn(name = "numero_contrato", nullable = false)
	private Contrato contrato;

	private String concepto;

	@Column(nullable = false)
	private LocalDate periodo;

	@Column(nullable = false)
	private LocalDate fechaEmision;

	@Column(nullable = false)
	private LocalDate fechaVencimiento;

	@Positive
	@Column(nullable = false)
	private Double importe;

	@Column(nullable = false)
	private String estado;

	@Column(nullable = false)
	private String tipoFacturacion;

	@Column(nullable = false)
	private Boolean eliminado;

	public String getEstadoEfectivo() {
		if ("Pendiente".equals(estado) && LocalDate.now().isAfter(fechaVencimiento)) {
			return "Vencida";
		}
		return estado;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Contrato getContrato() {
		return contrato;
	}

	public void setContrato(Contrato contrato) {
		this.contrato = contrato;
	}

	public String getConcepto() {
		return concepto;
	}

	public void setConcepto(String concepto) {
		this.concepto = concepto;
	}

	public LocalDate getFechaEmision() {
		return fechaEmision;
	}

	public void setFechaEmision(LocalDate fechaEmision) {
		this.fechaEmision = fechaEmision;
	}

	public LocalDate getFechaVencimiento() {
		return fechaVencimiento;
	}

	public void setFechaVencimiento(LocalDate fechaVencimiento) {
		this.fechaVencimiento = fechaVencimiento;
	}

	public Double getImporte() {
		return importe;
	}

	public void setImporte(Double importe) {
		this.importe = importe;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}

	public Boolean getEliminado() {
		return eliminado;
	}

	public void setEliminado(Boolean eliminado) {
		this.eliminado = eliminado;
	}

	public String getTipoFacturacion() {
		return tipoFacturacion;
	}

	public void setTipoFacturacion(String tipoFacturacion) {
		this.tipoFacturacion = tipoFacturacion;
	}

	public LocalDate getPeriodo() {
		return periodo;
	}

	public void setPeriodo(LocalDate periodo) {
		this.periodo = periodo;
	}

}
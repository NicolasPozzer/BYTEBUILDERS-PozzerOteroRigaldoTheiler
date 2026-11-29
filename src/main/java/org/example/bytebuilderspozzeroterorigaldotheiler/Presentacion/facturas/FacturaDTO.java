package org.example.bytebuilderspozzeroterorigaldotheiler.Presentacion.facturas;

import java.time.LocalDate;
import java.time.YearMonth;
import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.Factura;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public class FacturaDTO {

	@Schema(accessMode = Schema.AccessMode.READ_ONLY)
	private Long id;

	@NotNull(message = "El numero de contrato es obligatorio")
	private Long numeroContrato;

	@NotBlank
	private String concepto;

	@NotBlank(message = "El período es obligatorio")
	@Pattern(regexp = "\\d{4}-(0[1-9]|1[0-2])", message = "El período debe tener formato AAAA-MM")
	private String periodo;

	@Schema(description = "Si no se coloca, se usa la fecha de hoy")
	private LocalDate fechaEmision;

	@Schema(description = "Si no se coloca, se define según su contrato")
	private LocalDate fechaVencimiento;

	@Positive
	@Schema(description = "Si se omite, se usa el importe del contrato")
	private Double importe;

	@Schema(accessMode = Schema.AccessMode.READ_ONLY)
	private String estado;

	private String tipoFacturacion;

	@Schema(accessMode = Schema.AccessMode.READ_ONLY)
	private Boolean eliminado;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getNumeroContrato() {
		return numeroContrato;
	}

	public void setNumeroContrato(Long numeroContrato) {
		this.numeroContrato = numeroContrato;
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

	public Boolean getEliminado() {
		return eliminado;
	}

	public void setEliminado(Boolean eliminado) {
		this.eliminado = eliminado;
	}

	public String getPeriodo() {
		return periodo;
	}

	public void setPeriodo(String periodo) {
		this.periodo = periodo;
	}

	public String getTipoFacturacion() {
		return tipoFacturacion;
	}

	public void setTipoFacturacion(String tipoFacturacion) {
		this.tipoFacturacion = tipoFacturacion;
	}
	

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}

	public Factura toPojo() {
		Factura pojo = new Factura();
		pojo.setConcepto(concepto);
		pojo.setFechaEmision(fechaEmision);
		pojo.setFechaVencimiento(fechaVencimiento);
		pojo.setImporte(importe);
		if (periodo != null)
			pojo.setPeriodo(YearMonth.parse(periodo).atDay(1)); // String -> LocalDate
		return pojo;
	}

}
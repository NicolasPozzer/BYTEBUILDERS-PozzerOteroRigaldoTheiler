package org.example.bytebuilderspozzeroterorigaldotheiler.Presentacion.Incidente;

import java.time.LocalDateTime;

import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.EstadoIncidente;

import io.swagger.v3.oas.annotations.media.Schema;


public class HistorialEstadoIncidenteResponseDTO {

	@Schema(accessMode = Schema.AccessMode.READ_ONLY)
	private Long id;

	@Schema(accessMode = Schema.AccessMode.READ_ONLY)
	private EstadoIncidente estadoAnterior;

	@Schema(accessMode = Schema.AccessMode.READ_ONLY)
	private EstadoIncidente estadoNuevo;

	@Schema(accessMode = Schema.AccessMode.READ_ONLY)
	private LocalDateTime fechaHora;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public EstadoIncidente getEstadoAnterior() {
		return estadoAnterior;
	}

	public void setEstadoAnterior(EstadoIncidente estadoAnterior) {
		this.estadoAnterior = estadoAnterior;
	}

	public EstadoIncidente getEstadoNuevo() {
		return estadoNuevo;
	}

	public void setEstadoNuevo(EstadoIncidente estadoNuevo) {
		this.estadoNuevo = estadoNuevo;
	}

	public LocalDateTime getFechaHora() {
		return fechaHora;
	}

	public void setFechaHora(LocalDateTime fechaHora) {
		this.fechaHora = fechaHora;
	}
}

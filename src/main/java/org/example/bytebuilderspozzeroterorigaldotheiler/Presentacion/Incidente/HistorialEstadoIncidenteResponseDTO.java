package org.example.bytebuilderspozzeroterorigaldotheiler.Presentacion.Incidente;

import java.time.LocalDateTime;

import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.EstadoIncidente;


public class HistorialEstadoIncidenteResponseDTO {

	private Long id;

	private EstadoIncidente estadoAnterior;

	private EstadoIncidente estadoNuevo;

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

package org.example.bytebuilderspozzeroterorigaldotheiler.Presentacion.Incidente;

import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.EstadoIncidente;

import jakarta.validation.constraints.NotNull;

public class CambiarEstadoIncidenteDTO {

	@NotNull
	private EstadoIncidente estado;

	public EstadoIncidente getEstado() {
		return estado;
	}

	public void setEstado(EstadoIncidente estado) {
		this.estado = estado;
	}

}

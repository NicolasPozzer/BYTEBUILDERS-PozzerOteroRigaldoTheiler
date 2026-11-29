package org.example.bytebuilderspozzeroterorigaldotheiler.Presentacion.Incidente;

import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.CategoriaIncidente;
import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.PrioridadIncidente;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class IncidenteDTO {

	@NotNull
	@Positive
	private Long contratoId;

	@NotBlank
	private String titulo;

	@NotBlank
	private String descripcion;

	@NotNull
	private CategoriaIncidente categoria;

	@NotNull
	private PrioridadIncidente prioridad;

	public Long getContratoId() {
		return contratoId;
	}

	public void setContratoId(Long contratoId) {
		this.contratoId = contratoId;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public CategoriaIncidente getCategoria() {
		return categoria;
	}

	public void setCategoria(CategoriaIncidente categoria) {
		this.categoria = categoria;
	}

	public PrioridadIncidente getPrioridad() {
		return prioridad;
	}

	public void setPrioridad(PrioridadIncidente prioridad) {
		this.prioridad = prioridad;
	}

}

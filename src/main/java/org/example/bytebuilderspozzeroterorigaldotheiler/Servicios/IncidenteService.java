package org.example.bytebuilderspozzeroterorigaldotheiler.Servicios;

import java.util.List;
import java.util.Optional;

import org.example.bytebuilderspozzeroterorigaldotheiler.Presentacion.Incidente.HistorialEstadoIncidenteResponseDTO;
import org.example.bytebuilderspozzeroterorigaldotheiler.Presentacion.Incidente.IncidenteDTO;
import org.example.bytebuilderspozzeroterorigaldotheiler.Presentacion.Incidente.IncidenteResponseDTO;
import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.CategoriaIncidente;
import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.EstadoIncidente;
import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.PrioridadIncidente;
import org.example.bytebuilderspozzeroterorigaldotheiler.excepciones.Excepcion;

public interface IncidenteService {

	List<IncidenteResponseDTO> getAll(Long contratoId, EstadoIncidente estado, CategoriaIncidente categoria,
			PrioridadIncidente prioridad);

	Optional<IncidenteResponseDTO> getById(Long id) throws Excepcion;

	Long insert(IncidenteDTO dto) throws Excepcion;

	void cambiarEstado(Long id, EstadoIncidente estado) throws Excepcion;

	List<HistorialEstadoIncidenteResponseDTO> getHistorial(Long id) throws Excepcion;
}

package org.example.bytebuilderspozzeroterorigaldotheiler.Servicios;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.example.bytebuilderspozzeroterorigaldotheiler.Presentacion.Incidente.HistorialEstadoIncidenteResponseDTO;
import org.example.bytebuilderspozzeroterorigaldotheiler.Presentacion.Incidente.IncidenteDTO;
import org.example.bytebuilderspozzeroterorigaldotheiler.Presentacion.Incidente.IncidenteResponseDTO;
import org.example.bytebuilderspozzeroterorigaldotheiler.accesoDatos.IHistorialEstadoRepo;
import org.example.bytebuilderspozzeroterorigaldotheiler.accesoDatos.IIncidenteRepo;
import org.example.bytebuilderspozzeroterorigaldotheiler.Servicios.ContratoService;
import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.CategoriaIncidente;
import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.Contrato;
import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.EstadoIncidente;
import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.HistorialEstadoIncidente;
import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.Incidente;
import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.PrioridadIncidente;
import org.example.bytebuilderspozzeroterorigaldotheiler.excepciones.Excepcion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IncidenteServiceIMPL implements IncidenteService {

	@Autowired
	private IIncidenteRepo repoIncidente;

	@Autowired
	private IHistorialEstadoRepo repoHistorialEstado;

	@Autowired
	private ContratoService serviceContrato;

	@Override
	public List<IncidenteResponseDTO> getAll(Long contratoId, EstadoIncidente estado, CategoriaIncidente categoria,
			PrioridadIncidente prioridad) {

		List<Incidente> incidentes = repoIncidente.filtrar(contratoId, estado, categoria, prioridad);

		List<IncidenteResponseDTO> respuesta = new ArrayList<>();

		for (int i = 0; i < incidentes.size(); i++) {

			Incidente incidenteActual = incidentes.get(i);

			IncidenteResponseDTO dto = new IncidenteResponseDTO();
			dto.setId(incidenteActual.getId());
			dto.setContratoId(incidenteActual.getContratoId());
			dto.setTitulo(incidenteActual.getTitulo());
			dto.setDescripcion(incidenteActual.getDescripcion());
			dto.setCategoria(incidenteActual.getCategoria());
			dto.setFechaHoraAlta(incidenteActual.getFechaHoraAlta());
			dto.setPrioridad(incidenteActual.getPrioridad());
			dto.setEstado(incidenteActual.getEstado());

			respuesta.add(dto);
		}

		return respuesta;
	}

	@Override
	public Optional<IncidenteResponseDTO> getById(Long id) throws Excepcion {

		Optional<Incidente> incidenteEncontrado = repoIncidente.findById(id);

		if (incidenteEncontrado.isPresent()) {
			Incidente incidente = incidenteEncontrado.get();

			IncidenteResponseDTO dto = new IncidenteResponseDTO();

			dto.setId(incidente.getId());
			dto.setContratoId(incidente.getContratoId());
			dto.setTitulo(incidente.getTitulo());
			dto.setDescripcion(incidente.getDescripcion());
			dto.setCategoria(incidente.getCategoria());
			dto.setFechaHoraAlta(incidente.getFechaHoraAlta());
			dto.setPrioridad(incidente.getPrioridad());
			dto.setEstado(incidente.getEstado());

			return Optional.of(dto);

		} else {
			throw new Excepcion("id", "No se encontró el incidente solicitado", 404);
		}

	}

	@Override
	@Transactional(rollbackFor = Excepcion.class)
	public Long insert(IncidenteDTO dto) throws Excepcion {

		if (dto == null) {
			throw new Excepcion("dto", "Los datos del incidente son obligatorios", 400);
		}

		if (dto.getContratoId() == null) {
			throw new Excepcion("contrato", "El contrato es obligatorio", 400);
		}

		Optional<Contrato> contratoEncontrado = serviceContrato.getById(dto.getContratoId());
		if (contratoEncontrado.isEmpty()) {
			throw new Excepcion("contrato", "No se encontró el contrato solicitado", 404);
		}

		if (contratoEncontrado.get().getEliminado() == null || contratoEncontrado.get().getEliminado()) {
			throw new Excepcion("contrato", "El contrato está eliminado o tiene un estado inválido", 409);
		}
		
		if (!"Activo".equalsIgnoreCase(contratoEncontrado.get().getEstado())) {
		    throw new Excepcion("contrato", "El contrato no está activo", 409);
		}

		if (contratoEncontrado.get().getFecha() == null) {
			throw new Excepcion("contrato", "El contrato no tiene una fecha de inicio válida", 409);
		}
		
		LocalDate fechaInicio = contratoEncontrado.get().getFecha();

		if (contratoEncontrado.get().getMesesVigencia() == null || contratoEncontrado.get().getMesesVigencia() <= 0) {
			throw new Excepcion("contrato", "El contrato no tiene una vigencia válida", 409);
		}

		LocalDate fechaVencimiento = fechaInicio.plusMonths(contratoEncontrado.get().getMesesVigencia());

		if (!LocalDate.now().isBefore(fechaVencimiento)) {
			throw new Excepcion("contrato", "El contrato se encuentra vencido", 409);
		}

		if (dto.getTitulo() == null || dto.getTitulo().isBlank()) {
			throw new Excepcion("titulo", "El título es obligatorio", 400);
		}
		if (dto.getDescripcion() == null || dto.getDescripcion().isBlank()) {
			throw new Excepcion("descripcion", "La descripción es obligatoria", 400);
		}
		if (dto.getCategoria() == null) {
			throw new Excepcion("categoria", "La categoria es obligatoria", 400);
		}
		if (dto.getPrioridad() == null) {
			throw new Excepcion("prioridad", "La prioridad es obligatoria", 400);
		}

		Incidente incidente = new Incidente();

		incidente.setContratoId(dto.getContratoId());
		incidente.setTitulo(dto.getTitulo());
		incidente.setDescripcion(dto.getDescripcion());
		incidente.setCategoria(dto.getCategoria());
		incidente.setPrioridad(dto.getPrioridad());

		LocalDateTime fechaHoraActual = LocalDateTime.now();

		incidente.setEstado(EstadoIncidente.ABIERTO);
		incidente.setFechaHoraAlta(fechaHoraActual);

		Incidente incidenteGuardado = repoIncidente.save(incidente);

		HistorialEstadoIncidente historial = new HistorialEstadoIncidente();

		historial.setIncidente(incidenteGuardado);
		historial.setEstadoAnterior(null);
		historial.setEstadoNuevo(EstadoIncidente.ABIERTO);
		historial.setFechaHora(fechaHoraActual);

		repoHistorialEstado.save(historial);

		return incidenteGuardado.getId();
	}

	@Override
	@Transactional(rollbackFor = Excepcion.class)
	public void cambiarEstado(Long id, EstadoIncidente estado) throws Excepcion {

		if (estado == null) {
			throw new Excepcion("estado", "El estado es obligatorio", 400);
		}

		Optional<Incidente> incidenteEncontrado = repoIncidente.findById(id);

		if (incidenteEncontrado.isPresent()) {
			Incidente incidente = incidenteEncontrado.get();

			EstadoIncidente estadoAnterior = incidente.getEstado();

			if (estadoAnterior == null) {
				throw new Excepcion("estado", "El estado es obligatorio", 400);
			}

			switch (estadoAnterior) {

			case EstadoIncidente.ABIERTO:
				if (estado != EstadoIncidente.EN_PROCESO && estado != EstadoIncidente.CANCELADO) {
					throw new Excepcion("estado", "Se ha producido un cambio de estado no permitido", 409);
				}
				break;

			case EstadoIncidente.EN_PROCESO:
				if (estado != EstadoIncidente.CANCELADO) {
					throw new Excepcion("estado", "Se ha producido un cambio de estado no permitido", 409);
				}
				break;

			case EstadoIncidente.RESUELTO:
				if (estado != EstadoIncidente.REABIERTO) {
					throw new Excepcion("estado", "Se ha producido un cambio de estado no permitido", 409);
				}
				break;

			case EstadoIncidente.CANCELADO:
				throw new Excepcion("estado", "Un incidente cancelado no puede cambiar de estado", 409);

			case EstadoIncidente.REABIERTO:
				if (estado != EstadoIncidente.EN_PROCESO) {
					throw new Excepcion("estado", "Se ha producido un cambio de estado no permitido", 409);
				}
				break;

			default:
				throw new Excepcion("estado", "Se ha producido un cambio de estado no permitido", 409);
			}

			incidente.setEstado(estado);
			HistorialEstadoIncidente historial = new HistorialEstadoIncidente();

			historial.setIncidente(incidente);
			historial.setEstadoAnterior(estadoAnterior);
			historial.setEstadoNuevo(estado);
			historial.setFechaHora(LocalDateTime.now());

			repoIncidente.save(incidente);
			repoHistorialEstado.save(historial);

		} else {
			throw new Excepcion("id", "No se encontró el incidente solicitado", 404);
		}
	}

	@Override
	public List<HistorialEstadoIncidenteResponseDTO> getHistorial(Long id) throws Excepcion {

		Optional<Incidente> incidente = repoIncidente.findById(id);

		if (incidente.isPresent()) {
			List<HistorialEstadoIncidente> historial = repoHistorialEstado.findByIncidente_IdOrderByFechaHoraAsc(id);

			List<HistorialEstadoIncidenteResponseDTO> respuesta = new ArrayList<>();

			for (int i = 0; i < historial.size(); i++) {
				HistorialEstadoIncidente historialActual = historial.get(i);

				HistorialEstadoIncidenteResponseDTO dto = new HistorialEstadoIncidenteResponseDTO();

				dto.setId(historialActual.getId());
				dto.setEstadoAnterior(historialActual.getEstadoAnterior());
				dto.setEstadoNuevo(historialActual.getEstadoNuevo());
				dto.setFechaHora(historialActual.getFechaHora());

				respuesta.add(dto);
			}

			return respuesta;

		} else {
			throw new Excepcion("incidente", "No se encontró el incidente solicitado", 404);
		}

	}
}
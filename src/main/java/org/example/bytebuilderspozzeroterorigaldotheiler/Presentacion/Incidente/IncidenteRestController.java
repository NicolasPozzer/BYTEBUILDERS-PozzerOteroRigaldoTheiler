package org.example.bytebuilderspozzeroterorigaldotheiler.Presentacion.Incidente;

import java.net.URI;
import java.util.List;
import java.util.Optional;

import org.example.bytebuilderspozzeroterorigaldotheiler.Presentacion.contratos.ContratoRestController;
import org.example.bytebuilderspozzeroterorigaldotheiler.Presentacion.informesresolucion.InformeResolucionRestController;
import org.example.bytebuilderspozzeroterorigaldotheiler.Servicios.IncidenteService;
import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.CategoriaIncidente;
import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.EstadoIncidente;
import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.PrioridadIncidente;
import org.example.bytebuilderspozzeroterorigaldotheiler.excepciones.Excepcion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.hateoas.Link;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Incidentes", description = "Operaciones CRUD sobre incidentes")
@RestController
@RequestMapping("/incidentes")
public class IncidenteRestController {

	@Autowired
	private IncidenteService serviceIncidente;

	@Operation(summary = "Registra un nuevo incidente")
	@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> insertar(@RequestBody IncidenteDTO dto) throws Excepcion {

		Long idNuevoIncidente = serviceIncidente.insert(dto);

		URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(idNuevoIncidente)
				.toUri();

		return ResponseEntity.created(location).build();
	}

	@Operation(summary = "Obtiene todos los incidentes, con o sin filtros")
	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<List<IncidenteResponseDTO>> getIncidentes(@RequestParam(required = false) Long contratoId,
			@RequestParam(required = false) EstadoIncidente estado,
			@RequestParam(required = false) CategoriaIncidente categoria,
			@RequestParam(required = false) PrioridadIncidente prioridad) throws Excepcion {

		List<IncidenteResponseDTO> respuesta = serviceIncidente.getAll(contratoId, estado, categoria, prioridad);

		for (int i = 0; i < respuesta.size(); i++) {
			buildResponseBody(respuesta.get(i));
		}

		return ResponseEntity.status(HttpStatus.OK).body(respuesta);
	}

	@Operation(summary = "Obtiene un incidente por su ID")
	@GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<IncidenteResponseDTO> getById(@PathVariable Long id) throws Excepcion {

		Optional<IncidenteResponseDTO> respuesta = serviceIncidente.getById(id);

		return ResponseEntity.status(HttpStatus.OK).body(buildResponseBody(respuesta.get()));
	}

	@Operation(summary = "Obtiene el historial de estados de un incidente")
	@GetMapping(value = "/{id}/historial", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<List<HistorialEstadoIncidenteResponseDTO>> getHistorial(@PathVariable Long id)
			throws Excepcion {

		List<HistorialEstadoIncidenteResponseDTO> respuesta = serviceIncidente.getHistorial(id);

		return ResponseEntity.status(HttpStatus.OK).body(respuesta);
	}

	@Operation(summary = "Modifica el estado de un incidente")
	@PatchMapping(value = "/{id}/estado", consumes = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Void> cambiarEstado(@PathVariable Long id,
			@RequestBody(required = false) CambiarEstadoIncidenteDTO dto) throws Excepcion {

		if (dto == null) {
			throw new Excepcion("estado", "El cuerpo de la solicitud es obligatorio", 400);
		}

		serviceIncidente.cambiarEstado(id, dto.getEstado());

		return ResponseEntity.noContent().build();
	}

	private IncidenteResponseDTO buildResponseBody(IncidenteResponseDTO dto) {

		Link selfLink = WebMvcLinkBuilder.linkTo(IncidenteRestController.class).slash(dto.getId()).withSelfRel();

		dto.add(selfLink);

		Link contratoLink = WebMvcLinkBuilder.linkTo(ContratoRestController.class).slash(dto.getContratoId())
				.withRel("contrato");

		dto.add(contratoLink);

		Link informesLink = WebMvcLinkBuilder.linkTo(
				WebMvcLinkBuilder.methodOn(InformeResolucionRestController.class).getInformes(dto.getId(), null))
				.withRel("informes-resolucion");

		dto.add(informesLink);

		return dto;
	}
}

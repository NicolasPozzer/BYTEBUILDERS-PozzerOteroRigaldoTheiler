package org.example.bytebuilderspozzeroterorigaldotheiler.Presentacion.informesresolucion;

import java.net.URI;
import java.util.List;

import org.example.bytebuilderspozzeroterorigaldotheiler.Presentacion.Incidente.IncidenteRestController;
import org.example.bytebuilderspozzeroterorigaldotheiler.Servicios.InformeResolucionService;
import org.example.bytebuilderspozzeroterorigaldotheiler.excepciones.Excepcion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/*
 *  EndPoints del controlador - Informes de Resoucion
 *  @author Jose Nicolas Pozzer
 */

@RestController
@RequestMapping("/informes-resolucion")
public class InformeResolucionRestController {

    // atributos
    @Autowired
    private InformeResolucionService serviceInforme;

    // resolver un incidente y registrar su informe (crea informe + cambia estado + historial)
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> resolver(@RequestBody InformeResolucionDTO dto) throws Excepcion {

        Long idNuevoInforme = serviceInforme.resolver(dto);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(idNuevoInforme)
                .toUri();

        return ResponseEntity.created(location).build();
    }

    // listar informes, con filtros opcionales: incidenteId y responsable
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<InformeResolucionResponseDTO>> getInformes(
            @RequestParam(required = false) Long incidenteId,
            @RequestParam(required = false) String responsable) {

        List<InformeResolucionResponseDTO> respuesta = serviceInforme.getAll(incidenteId, responsable);

        for (int i = 0; i < respuesta.size(); i++) {
            buildResponseBody(respuesta.get(i));
        }

        return ResponseEntity.status(HttpStatus.OK).body(respuesta);
    }

    // consultar un informe por identificador
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<InformeResolucionResponseDTO> getById(@PathVariable Long id) throws Excepcion {

        InformeResolucionResponseDTO respuesta = serviceInforme.getById(id);

        return ResponseEntity.status(HttpStatus.OK).body(buildResponseBody(respuesta));
    }

    // agrega los links HATEOAS: self e incidente
    private InformeResolucionResponseDTO buildResponseBody(InformeResolucionResponseDTO dto) {

        Link selfLink = WebMvcLinkBuilder.linkTo(InformeResolucionRestController.class).slash(dto.getId())
                .withSelfRel();

        Link incidenteLink = WebMvcLinkBuilder.linkTo(IncidenteRestController.class).slash(dto.getIncidenteId())
                .withRel("incidente");

        dto.add(selfLink);
        dto.add(incidenteLink);

        return dto;
    }
}
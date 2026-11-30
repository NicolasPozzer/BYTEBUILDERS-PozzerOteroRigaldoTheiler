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

/*
 * =====================================================================================
 *  CASOS DE PRUEBA - S04 INFORMES DE RESOLUCION
 *  Base URL: http://localhost:8080  (cambiar el puerto si la app corre en otro)
 *  Supuestos: existe un contrato ACTIVO y vigente con id = 1 (cargado por script SQL).
 *  Los datos de prueba usan los enums reales: categoria (PLOMERIA, ELECTRICIDAD, GAS, GENERAL)
 *  y prioridad (BAJA, MEDIA, ALTA).
 *  Los ids (incidente 1, informe 1, etc.) son los que se generan en una base limpia;
 *  si en tu base son otros, reemplazalos.
 * =====================================================================================
 *
 *  ---- PREPARACION: dejar un incidente EN_PROCESO (usa endpoints de S03) ----
 *
 *  # P1. Crear incidente (esperado: 201 Created, Location: .../incidentes/1)
 *  curl --location --request POST 'http://localhost:8080/incidentes' \
 *    --header 'Content-Type: application/json' \
 *    --data-raw '{"contratoId":1,"titulo":"Perdida de agua en cocina","descripcion":"La canilla pierde agua","categoria":"PLOMERIA","prioridad":"ALTA"}'
 *
 *  # P2. Pasarlo a EN_PROCESO (esperado: 204 No Content)
 *  curl --location --request PATCH 'http://localhost:8080/incidentes/1/estado' \
 *    --header 'Content-Type: application/json' \
 *    --data-raw '{"estado":"EN_PROCESO"}'
 *
 *  ---- CASOS DE PRUEBA INDIVIDUALES ----
 *
 *  # CP1. Operacion principal exitosa: resolver el incidente con su informe
 *  # Esperado: 201 Created + header Location: http://localhost:8080/informes-resolucion/1
 *  # Resultado: se crea el informe, el incidente queda RESUELTO y el historial suma
 *  #            la transicion EN_PROCESO -> RESUELTO.
 *  curl --location --request POST 'http://localhost:8080/informes-resolucion' \
 *    --header 'Content-Type: application/json' \
 *    --data-raw '{"incidenteId":1,"descripcionTrabajo":"Se reemplazo la canilla y el flexible","costo":3500.50,"observaciones":"Se recomienda revisar la llave de paso","responsable":"Juan Perez - Plomero"}'
 *
 *  # CP2. Consulta por identificador
 *  # Esperado: 200 OK. Body con los datos del informe y links "self" e "incidente"
 *  curl --location --request GET 'http://localhost:8080/informes-resolucion/1'
 *
 *  # CP3. Listado con filtro (por incidente; tambien admite ?responsable=perez)
 *  # Esperado: 200 OK. Lista con los informes del incidente 1 (ordenados por fecha)
 *  curl --location --request GET 'http://localhost:8080/informes-resolucion?incidenteId=1'
 *
 *  # CP4. Rechazo por datos invalidos (costo negativo)
 *  # Esperado: 400 Bad Request. Body: {"atributo":"costo","error":"El costo no puede ser negativo"}
 *  curl --location --request POST 'http://localhost:8080/informes-resolucion' \
 *    --header 'Content-Type: application/json' \
 *    --data-raw '{"incidenteId":1,"descripcionTrabajo":"Trabajo","costo":-10,"responsable":"Juan Perez"}'
 *
 *  # CP4b. Rechazo por datos invalidos (falta el responsable)
 *  # Esperado: 400 Bad Request. Body: {"atributo":"responsable","error":"El responsable o tecnico es obligatorio"}
 *  curl --location --request POST 'http://localhost:8080/informes-resolucion' \
 *    --header 'Content-Type: application/json' \
 *    --data-raw '{"incidenteId":1,"descripcionTrabajo":"Trabajo","costo":0}'
 *
 *  # CP5. Rechazo por recurso inexistente (incidente que no existe)
 *  # Esperado: 404 Not Found. Body: {"atributo":"incidenteId","error":"No se encontro el incidente solicitado"}
 *  curl --location --request POST 'http://localhost:8080/informes-resolucion' \
 *    --header 'Content-Type: application/json' \
 *    --data-raw '{"incidenteId":99999,"descripcionTrabajo":"Trabajo","costo":0,"responsable":"Juan Perez"}'
 *
 *  # CP5b. Consulta de un informe inexistente
 *  # Esperado: 404 Not Found
 *  curl --location --request GET 'http://localhost:8080/informes-resolucion/99999'
 *
 *  # CP6. Rechazo por conflicto de negocio (el incidente 1 ya esta RESUELTO tras CP1)
 *  # Esperado: 409 Conflict. Body: {"atributo":"estado","error":"Solo se pueden resolver incidentes que esten en proceso"}
 *  curl --location --request POST 'http://localhost:8080/informes-resolucion' \
 *    --header 'Content-Type: application/json' \
 *    --data-raw '{"incidenteId":1,"descripcionTrabajo":"Segundo intento","costo":0,"responsable":"Juan Perez"}'
 *
 *  ---- CASO INTEGRADOR: RECORRIDO DE MANTENIMIENTO (base limpia o con un incidente nuevo) ----
 *  (Se asume que el nuevo incidente toma el id 2; reemplazar {id} por el que corresponda)
 *
 *  # M1. Registrar incidente -> 201 Created (estado ABIERTO, 1ra entrada del historial)
 *  curl --location --request POST 'http://localhost:8080/incidentes' \
 *    --header 'Content-Type: application/json' \
 *    --data-raw '{"contratoId":1,"titulo":"Corte de luz en living","descripcion":"Salta la termica","categoria":"ELECTRICIDAD","prioridad":"MEDIA"}'
 *
 *  # M2. Iniciar atencion -> 204 No Content (ABIERTO -> EN_PROCESO)
 *  curl --location --request PATCH 'http://localhost:8080/incidentes/2/estado' \
 *    --header 'Content-Type: application/json' \
 *    --data-raw '{"estado":"EN_PROCESO"}'
 *
 *  # M3. Primera resolucion con informe -> 201 Created (EN_PROCESO -> RESUELTO)
 *  curl --location --request POST 'http://localhost:8080/informes-resolucion' \
 *    --header 'Content-Type: application/json' \
 *    --data-raw '{"incidenteId":2,"descripcionTrabajo":"Se cambio la termica","costo":1200,"responsable":"Maria Gomez - Electricista"}'
 *
 *  # M4. Intento de resolver de nuevo mientras sigue RESUELTO -> 409 Conflict
 *  #     (operacion rechazada: no debe crear informe ni historial)
 *  curl --location --request POST 'http://localhost:8080/informes-resolucion' \
 *    --header 'Content-Type: application/json' \
 *    --data-raw '{"incidenteId":2,"descripcionTrabajo":"No deberia guardarse","costo":0,"responsable":"Maria Gomez"}'
 *
 *  # M5. Reabrir el incidente -> 204 No Content (RESUELTO -> REABIERTO)
 *  curl --location --request PATCH 'http://localhost:8080/incidentes/2/estado' \
 *    --header 'Content-Type: application/json' \
 *    --data-raw '{"estado":"REABIERTO"}'
 *
 *  # M6. Volver a iniciar la atencion -> 204 No Content (REABIERTO -> EN_PROCESO)
 *  curl --location --request PATCH 'http://localhost:8080/incidentes/2/estado' \
 *    --header 'Content-Type: application/json' \
 *    --data-raw '{"estado":"EN_PROCESO"}'
 *
 *  # M7. Segunda resolucion con otro informe -> 201 Created (informe independiente)
 *  curl --location --request POST 'http://localhost:8080/informes-resolucion' \
 *    --header 'Content-Type: application/json' \
 *    --data-raw '{"incidenteId":2,"descripcionTrabajo":"Se reemplazo el cableado del tablero","costo":4800,"observaciones":"Falla recurrente","responsable":"Maria Gomez - Electricista"}'
 *
 *  # M8. Verificar conservacion de AMBOS informes -> 200 OK, lista con 2 informes
 *  #     (el de M3 y el de M7, con distinta fecha y descripcion)
 *  curl --location --request GET 'http://localhost:8080/informes-resolucion?incidenteId=2'
 *
 *  # M9. Verificar historial completo -> 200 OK, 6 entradas en orden cronologico:
 *  #     null->ABIERTO, ABIERTO->EN_PROCESO, EN_PROCESO->RESUELTO,
 *  #     RESUELTO->REABIERTO, REABIERTO->EN_PROCESO, EN_PROCESO->RESUELTO
 *  #     (NO debe aparecer ninguna entrada generada por el intento rechazado de M4)
 *  curl --location --request GET 'http://localhost:8080/incidentes/2/historial'
 *
 *  # M10. Comprobar que las operaciones rechazadas no dejan registros parciales:
 *  #      tras M4, CP4, CP5 y CP6 la cantidad de informes y de entradas del historial
 *  #      no cambia (M8 muestra solo 2 informes y M9 solo 6 entradas). El incidente
 *  #      se mantiene en su estado anterior:
 *  curl --location --request GET 'http://localhost:8080/incidentes/2'
 * =====================================================================================
 */
/**
 *  Controller - Informes de Resolucion (S04)
 *  Expone la resolucion de incidentes y la consulta de informes.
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
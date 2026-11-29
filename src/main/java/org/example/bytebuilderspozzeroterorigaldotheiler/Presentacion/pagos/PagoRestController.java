package org.example.bytebuilderspozzeroterorigaldotheiler.Presentacion.pagos;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import org.example.bytebuilderspozzeroterorigaldotheiler.Presentacion.facturas.FacturaRestController;
import org.example.bytebuilderspozzeroterorigaldotheiler.Servicios.PagoService;
import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.Pago;
import org.example.bytebuilderspozzeroterorigaldotheiler.error.ErrorAtributo;
import org.example.bytebuilderspozzeroterorigaldotheiler.excepciones.Excepcion;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.MediaTypes;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

@RestController
@RequestMapping(
    value = "/pagos",
    produces = {
        MediaTypes.HAL_JSON_VALUE,
        MediaType.APPLICATION_JSON_VALUE
    }
)
@Tag(
    name = "Pagos",
    description = "Registro y consulta de pagos de facturas"
)
public class PagoRestController {

    @Autowired
    private PagoService service;




    @GetMapping
    @Operation(
        summary = "Lista los pagos y permite filtrar por factura"
    )
    public ResponseEntity<CollectionModel<PagoResponseDTO>> getAll(

        @RequestParam(
            name = "idFactura",
            required = false
        ) Long idFactura) throws Excepcion {


        // Validar el identificador recibido.

        if (idFactura != null && idFactura <= 0) {

            throw new Excepcion(
                "idFactura",
                "El identificador debe ser positivo",
                400
            );
        }


        List<PagoResponseDTO> respuesta =
                new ArrayList<>();


        for (Pago pago : service.getAll(idFactura)) {

            respuesta.add(buildResponseBody(pago));
        }




        Link self = Link.of(
            ServletUriComponentsBuilder
                .fromCurrentRequest()
                .build()
                .toUriString()
        ).withSelfRel();


        return ResponseEntity.ok(
            CollectionModel.of(respuesta, self)
        );
    }


    // GET /pagos

    @GetMapping("/{id}")
    @Operation(
        summary = "Consulta un pago por su identificador"
    )
    public ResponseEntity<PagoResponseDTO> getById(

        @PathVariable("id") Long id)
            throws Excepcion {


        if (id <= 0) {

            throw new Excepcion(
                "id",
                "El identificador debe ser positivo",
                400
            );
        }


        Pago pago = service.getById(id)
                .orElseThrow(() -> new Excepcion(
                    "id",
                    "El pago indicado no existe",
                    404
                ));


        return ResponseEntity.ok(
            buildResponseBody(pago)
        );
    }


    // POST /pagos

    @PostMapping(
        consumes = MediaType.APPLICATION_JSON_VALUE
    )
    @Operation(
        summary = "Registra el pago completo de una factura"
    )
    public ResponseEntity<Object> insert(

        @Valid @RequestBody PagoDTO dto,

        BindingResult result)
            throws Excepcion {


        // Validar los datos recibidos.

        if (result.hasErrors()) {

            return ResponseEntity
                    .badRequest()
                    .body(formatearErrores(result));
        }


        // Registrar el pago.

        Long id = service.insert(dto);


        // Generar la ubicación del recurso creado.

        URI location = WebMvcLinkBuilder
                .linkTo(PagoRestController.class)
                .slash(id)
                .toUri();


        Pago pago = service.getById(id)
                .orElseThrow(() -> new Excepcion(
                    "id",
                    "No se pudo consultar el pago registrado",
                    500
                ));


        return ResponseEntity
                .created(location)
                .body(buildResponseBody(pago));
    }


    // Generar la respuesta con los enlaces HATEOAS.

    private PagoResponseDTO buildResponseBody(Pago pojo) {

        PagoResponseDTO dto =
                new PagoResponseDTO(pojo);


        // Enlace al propio pago.

        Link selfLink =
                WebMvcLinkBuilder
                    .linkTo(PagoRestController.class)
                    .slash(pojo.getId())
                    .withSelfRel();


        // Enlace a la factura asociada.

        Link facturaLink =
                WebMvcLinkBuilder
                    .linkTo(FacturaRestController.class)
                    .slash(pojo.getFactura().getId())
                    .withRel("factura");


        dto.add(selfLink);
        dto.add(facturaLink);


        return dto;
    }


    // Formatear los errores de validación.

    private List<ErrorAtributo> formatearErrores(
            BindingResult result) {

        List<ErrorAtributo> respuesta =
                new ArrayList<>();


        for (var error : result.getFieldErrors()) {

            respuesta.add(
                new ErrorAtributo(
                    error.getField(),
                    error.getDefaultMessage()
                )
            );
        }


        return respuesta;
    }
}
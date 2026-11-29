package org.example.bytebuilderspozzeroterorigaldotheiler.Presentacion.pagos;

import org.example.bytebuilderspozzeroterorigaldotheiler.excepciones.Excepcion;
import org.example.bytebuilderspozzeroterorigaldotheiler.Servicios.PagoService;
import jakarta.validation.Valid;
import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.Pago;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/pagos")
public class PagoRestController {

    @Autowired
    private PagoService service;

    @GetMapping
    public ResponseEntity<List<Pago>> getAll(
            @RequestParam(required = false) Long idFactura) {

        return ResponseEntity.ok(service.getAll(idFactura));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Pago> getById(
            @PathVariable Long id)
            throws Excepcion {

        return service.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Void> insert(
            @Valid @RequestBody PagoDTO dto)
            throws Excepcion {

        Long id = service.insert(dto);

        URI location =
                ServletUriComponentsBuilder
                        .fromCurrentRequest()
                        .path("/{id}")
                        .buildAndExpand(id)
                        .toUri();

        return ResponseEntity
                .created(location)
                .build();
    }
}
package org.example.bytebuilderspozzeroterorigaldotheiler.Servicios;

import org.example.bytebuilderspozzeroterorigaldotheiler.excepciones.Excepcion;
import org.example.bytebuilderspozzeroterorigaldotheiler.Presentacion.pagos.PagoDTO;
import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.Pago;

import java.util.List;
import java.util.Optional;

public interface PagoService {

    List<Pago> getAll(Long idFactura);

    Optional<Pago> getById(Long idPago) throws Excepcion;

    Long insert(PagoDTO dto) throws Excepcion;
}
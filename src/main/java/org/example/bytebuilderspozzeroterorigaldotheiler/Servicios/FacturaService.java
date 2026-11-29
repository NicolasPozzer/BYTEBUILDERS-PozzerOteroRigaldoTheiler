package org.example.bytebuilderspozzeroterorigaldotheiler.Servicios;

import org.example.bytebuilderspozzeroterorigaldotheiler.excepciones.Excepcion;
import org.example.bytebuilderspozzeroterorigaldotheiler.Presentacion.facturas.FacturaDTO;
import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.Factura;

import java.util.List;
import java.util.Optional;

public interface FacturaService {

	List<Factura> getActivas();

	List<Factura> getAll();

	Optional<Factura> getById(Long idFactura)
			throws Excepcion;

	Long insert(FacturaDTO dto)
			throws Excepcion;

	Factura update(
			FacturaDTO dto,
			Long id)
			throws Excepcion;

	void delete(Long id)
			throws Excepcion;
}
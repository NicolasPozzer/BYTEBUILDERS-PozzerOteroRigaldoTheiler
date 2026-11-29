package org.example.bytebuilderspozzeroterorigaldotheiler.Servicios;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import org.example.bytebuilderspozzeroterorigaldotheiler.Presentacion.facturas.FacturaDTO;
import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.Factura;
import org.example.bytebuilderspozzeroterorigaldotheiler.excepciones.Excepcion;

public interface FacturaService {

	List<Factura> getActivas();

	List<Factura> getAll();

	List<Factura> getByEstado(String estado) throws Excepcion;

	List<Factura> filtrar(String estado, Long numeroContrato, YearMonth periodo, String tipo) throws Exception;

	Optional<Factura> getById(Long idFactura) throws Excepcion;
	
	Factura marcarPagada(Long id) throws Excepcion;

	Long insert(FacturaDTO dto) throws Excepcion;

	public void delete(Long id) throws Excepcion;

	Factura patch(Long id) throws Excepcion;

}
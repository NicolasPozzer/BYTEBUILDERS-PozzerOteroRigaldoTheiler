package org.example.bytebuilderspozzeroterorigaldotheiler.Servicios;

import org.example.bytebuilderspozzeroterorigaldotheiler.excepciones.Excepcion;
import org.example.bytebuilderspozzeroterorigaldotheiler.Presentacion.contratos.ContratoDTO;
import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.Contrato;

import java.util.List;
import java.util.Optional;

public interface ContratoService {
	List<Contrato> getAll();

	Optional<Contrato> getById(Long numero) throws Excepcion;

	Long insert(ContratoDTO dto) throws Excepcion;

	Contrato update(ContratoDTO dto, Long numero) throws Excepcion;

	void delete(Long numero) throws Excepcion;
}

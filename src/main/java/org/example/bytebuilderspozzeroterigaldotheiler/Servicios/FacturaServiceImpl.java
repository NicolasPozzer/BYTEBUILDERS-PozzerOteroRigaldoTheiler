package org.example.bytebuilderspozzeroterigaldotheiler.Servicios;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.example.bytebuilderspozzeroterigaldotheiler.Presentacion.facturas.FacturaDTO;
import org.example.bytebuilderspozzeroterigaldotheiler.accesoDatos.IContratoRepo;
import org.example.bytebuilderspozzeroterigaldotheiler.accesoDatos.IFacturaRepo;
import org.example.bytebuilderspozzeroterigaldotheiler.entidades.Factura;
import org.example.bytebuilderspozzeroterigaldotheiler.excepciones.Excepcion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FacturaServiceImpl implements FacturaService {

	@Autowired
	private IFacturaRepo facturaRepo;

	@Autowired
	private IContratoRepo contratoRepo;

	@Override
	public List<Factura> getAll() {
		return facturaRepo.findAll();
	}

	@Override
	public List<Factura> getActivas() {
		return facturaRepo.findByEliminadoFalse();
	}

	@Override
	public List<Factura> getByEstado(String estado) throws Excepcion {
		return facturaRepo.findByEstado(estado);
	}

	@Override
	public Optional<Factura> getById(Long idFactura) throws Excepcion {
		return facturaRepo.findById(idFactura);
	}

	@Override
	@Transactional(rollbackFor = Excepcion.class)
	public Long insert(FacturaDTO dto) throws Excepcion {
		Factura pojo = preparar(dto);

		// Validaciones de valores en blanco
		// Si no se pasan datos. La fecha de emision es la de hoy.
		if (pojo.getFechaEmision() == null) {
			pojo.setFechaEmision(LocalDate.now());
		}

		// Si no se pasan datos, la fecha de vencimiento se define según el
		// contrato.Emision contrato + meses de vifencia.
		if (pojo.getFechaVencimiento() == null) {
			pojo.setFechaVencimiento(
					pojo.getContrato().getFecha().plusMonths(pojo.getContrato().getMesesVigencia()).minusDays(1));
		}

		// Si no se pasan datos. El importe es el mismo que el del contrato.
		if (pojo.getImporte() == null) {
			pojo.setImporte(pojo.getContrato().getImporte());
			// Si este es el caso, el tipoFacturacion es mensual
			pojo.setTipoFacturacion("Mensual");

		} else {
			// Sino, es adicional
			pojo.setTipoFacturacion("Adicional");
		}

		// Cuando se crea, se define como false para gestionar eliminacion lógica
		pojo.setEliminado(false);

		// Una factura generada comienza como pendiente.
		pojo.setEstado("Pendiente");

		// Validaciones al insertar
		if (pojo.getFechaEmision().isAfter(pojo.getFechaVencimiento()))
			throw new Excepcion("id", "La fecha de emision no puede ser posterior al vencimiento", 400);
		// No puede existir una factura tipo mensual para el mismo contrato y vigencia
		if (facturaRepo.existsByContratoAndTipoFacturacionAndFechaEmisionBetweenAndEliminadoFalse(pojo.getContrato(), pojo.getTipoFacturacion(), pojo.getFechaEmision(), pojo.getFechaVencimiento()))
			throw new Excepcion("id", "Ya existe un contrato mensual en ese periodo", 400);

		return facturaRepo.save(pojo).getId();
	}

	@Override
	public void delete(Long id) throws Excepcion {
		if (!facturaRepo.existsById(id)) {
			throw new Excepcion("id", "No se encuentra el registro que desea eliminar.", 404);
		}

	}

	@Override
	public Factura update(FacturaDTO dto, Long id) throws Excepcion {
		Factura pojo = preparar(dto);
		if (!pojo.getEstado().equals("Anulada"))
			throw new Excepcion("id", "Solo se pueden modificar facturas anuladas", 400);
		return facturaRepo.save(pojo);
	}

	private Factura preparar(FacturaDTO dto) throws Excepcion {
		Factura pojo = dto.toPojo();
		if (!contratoRepo.existsByNumeroAndEliminadoFalse(dto.getNumeroContrato()))
			throw new Excepcion("numeroContrato", "El contrato no existe.", 404);
		pojo.setContrato(contratoRepo.findByNumeroAndEliminadoFalse(dto.getNumeroContrato()));
		return pojo;
	}
}

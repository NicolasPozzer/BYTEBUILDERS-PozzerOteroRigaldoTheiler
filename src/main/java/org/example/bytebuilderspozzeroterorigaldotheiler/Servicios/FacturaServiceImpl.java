package org.example.bytebuilderspozzeroterorigaldotheiler.Servicios;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import org.example.bytebuilderspozzeroterorigaldotheiler.Presentacion.facturas.FacturaDTO;
import org.example.bytebuilderspozzeroterorigaldotheiler.accesoDatos.IContratoRepo;
import org.example.bytebuilderspozzeroterorigaldotheiler.accesoDatos.IFacturaRepo;
import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.Contrato;
import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.Factura;
import org.example.bytebuilderspozzeroterorigaldotheiler.excepciones.Excepcion;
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
		return facturaRepo.findByEstadoAndEliminadoFalse(estado);
	}

	@Override
	public Optional<Factura> getById(Long idFactura) throws Excepcion {
		return facturaRepo.findById(idFactura);
	}

	@Override
	public List<Factura> filtrar(String estado, Long numeroContrato, YearMonth periodo, String tipo) throws Exception {
		return facturaRepo.findByEliminadoFalse().stream()
				.filter(f -> estado == null || f.getEstadoEfectivo().equalsIgnoreCase(estado))
				.filter(f -> numeroContrato == null || f.getContrato().getNumero().equals(numeroContrato))
				.filter(f -> periodo == null || YearMonth.from(f.getPeriodo()).equals(periodo))
				.filter(f -> tipo == null || f.getTipoFacturacion().equalsIgnoreCase(tipo)).toList();
	}

	@Override
	@Transactional(rollbackFor = Excepcion.class)
	public Long insert(FacturaDTO dto) throws Excepcion {
		Factura pojo = preparar(dto);
		Contrato contrato = pojo.getContrato();
		YearMonth periodo = YearMonth.from(pojo.getPeriodo());

		// Comprobar que el mes tiene al menos un dia dentro de la vigencia
		LocalDate inicio = contrato.getFecha();
		LocalDate fin = inicio.plusMonths(contrato.getMesesVigencia()).minusDays(1);
		if (periodo.atDay(1).isAfter(fin) || periodo.atEndOfMonth().isBefore(inicio))
			throw new Excepcion("periodo", "El período no está comprendido en la vigencia del contrato.", 400);

		// Cuando se crea, se define como false para gestionar eliminacion lógica
		pojo.setEliminado(false);
		// Una factura generada comienza como pendiente.
		pojo.setEstado("Pendiente");

		// Validaciones de valores en blanco
		// Si no se pasan datos. La fecha de emision es la de hoy.
		if (pojo.getFechaEmision() == null) {
			pojo.setFechaEmision(LocalDate.now());
		}

		// Si no se pasan datos, la fecha de vencimiento se define según el
		// contrato.Emision contrato + meses de vifencia.
		if (pojo.getFechaVencimiento() == null) {
			int diaContrato = contrato.getFecha().getDayOfMonth();
			int dia = Math.min(diaContrato, periodo.lengthOfMonth()); // si no existe, último día del mes
			pojo.setFechaVencimiento(periodo.atDay(dia));
		}

		if (pojo.getFechaEmision().isAfter(pojo.getFechaVencimiento()))
			throw new Excepcion("fechaEmision", "La fecha de emisión no puede ser posterior al vencimiento.", 400);

		// Si no se pasan datos. El importe es el mismo que el del contrato.
		if (pojo.getImporte() == null) {
			pojo.setTipoFacturacion("Mensual");
			pojo.setImporte(contrato.getImporte());

			boolean hayMensual = facturaRepo.existsByContratoAndPeriodoAndTipoFacturacionAndEstadoNot(contrato,
					pojo.getPeriodo(), "Mensual", "Anulada");

			if (hayMensual) {
				throw new Excepcion("periodo", "Ya existe una factura mensual no anulada para ese período.", 409);
			}
		} else {
			pojo.setTipoFacturacion("Adicional");
		}

		return facturaRepo.save(pojo).getId();
	}

	@Override
	public void delete(Long id) throws Excepcion {
		if (!facturaRepo.existsByIdAndEliminadoFalse(id)) {
			throw new Excepcion("id", "No se encuentra el registro que desea eliminar.", 404);
		}
		Factura factura = facturaRepo.findByIdAndEliminadoFalse(id);
		factura.setEliminado(true);
		facturaRepo.save(factura);
	}

	@Override
	@Transactional(rollbackFor = Excepcion.class)
	public Factura patch(Long id) throws Excepcion {
		Factura factura = facturaRepo.findById(id).orElseThrow(() -> new Excepcion("id", "La factura no existe.", 404));

		if ("Pagada".equalsIgnoreCase(factura.getEstado()))
			throw new Excepcion("estado", "Una factura pagada no puede anularse.", 409);

		if ("Anulada".equalsIgnoreCase(factura.getEstado()))
			throw new Excepcion("estado", "La factura ya está anulada.", 409);

		// En la base solo queda "Pendiente" (vencida o no), y ambas se pueden anular
		factura.setEstado("Anulada");
		return facturaRepo.save(factura);
	}

	@Override
	@Transactional(rollbackFor = Excepcion.class)
	public Factura marcarPagada(Long id) throws Excepcion {
		Factura factura = facturaRepo.findById(id)
				.orElseThrow(() -> new Excepcion("factura", "La factura no existe.", 404));

		if ("Anulada".equalsIgnoreCase(factura.getEstado()))
			throw new Excepcion("factura", "No se puede pagar una factura anulada.", 409);

		if ("Pagada".equalsIgnoreCase(factura.getEstado()))
			throw new Excepcion("factura", "La factura ya está pagada.", 409);

		factura.setEstado("Pagada");
		return facturaRepo.save(factura);
	}

	private Factura preparar(FacturaDTO dto) throws Excepcion {
		Factura pojo = dto.toPojo();
		Contrato contrato = contratoRepo.findByNumeroAndEliminadoFalse(dto.getNumeroContrato());
		if (contrato == null)
			throw new Excepcion("numeroContrato", "El contrato no existe.", 404);
		pojo.setContrato(contrato);
		return pojo;
	}

}
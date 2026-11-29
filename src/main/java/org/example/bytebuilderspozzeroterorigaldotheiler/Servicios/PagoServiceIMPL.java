package org.example.bytebuilderspozzeroterorigaldotheiler.Servicios;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.example.bytebuilderspozzeroterorigaldotheiler.accesoDatos.IFacturaRepo;
import org.example.bytebuilderspozzeroterorigaldotheiler.accesoDatos.IPagoRepo;
import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.Factura;
import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.Pago;
import org.example.bytebuilderspozzeroterorigaldotheiler.excepciones.Excepcion;
import org.example.bytebuilderspozzeroterorigaldotheiler.Presentacion.pagos.PagoDTO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import jakarta.validation.Validator;

@Service
public class PagoServiceIMPL implements PagoService {

    @Autowired
    private IPagoRepo repo;

    @Autowired
    private IFacturaRepo facturaRepo;

    @Autowired
    private Validator validator;

    @PersistenceContext
    private EntityManager entityManager;


    // Listar todos los pagos o filtrar por factura.
    @Override
    public List<Pago> getAll(Long idFactura) {

        if (idFactura == null) {
            return repo.findAll();
        }

        return repo.findByIdFactura(idFactura);
    }


    // Buscar un pago por su identificador.
    @Override
    public Optional<Pago> getById(Long idPago)
            throws Excepcion {

        return repo.findById(idPago);
    }


    // Registrar el pago y actualizar la factura.
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long insert(PagoDTO dto) throws Excepcion {

        // - Validar los datos recibidos.

        if (dto == null) {

            throw new Excepcion(
                "pago",
                "Los datos del pago son obligatorios",
                400
            );
        }

        var errores = validator.validate(dto);

        if (!errores.isEmpty()) {

            var error = errores.iterator().next();

            throw new Excepcion(
                error.getPropertyPath().toString(),
                error.getMessage(),
                400
            );
        }


        // - Buscar la factura.


        Factura factura = entityManager.find(
            Factura.class,
            dto.getIdFactura(),
            LockModeType.PESSIMISTIC_WRITE
        );

        if (factura == null) {

            throw new Excepcion(
                "idFactura",
                "La factura indicada no existe",
                404
            );
        }


        //- No permitir pagar facturas eliminadas.

        if (Boolean.TRUE.equals(factura.getEliminado())) {

            throw new Excepcion(
                "idFactura",
                "No se puede pagar una factura eliminada",
                409
            );
        }


        // - No permitir pagar facturas ya pagadas.

        if ("pagada".equalsIgnoreCase(factura.getEstado())) {

            throw new Excepcion(
                "estado",
                "La factura ya se encuentra pagada",
                409
            );
        }


        // - No permitir pagar facturas anuladas.

        if ("anulada".equalsIgnoreCase(factura.getEstado())) {

            throw new Excepcion(
                "estado",
                "No se puede pagar una factura anulada",
                409
            );
        }


        // - Solo aceptar facturas pendientes o vencidas.

        if (!"pendiente".equalsIgnoreCase(factura.getEstado())
                && !"vencida".equalsIgnoreCase(factura.getEstado())) {

            throw new Excepcion(
                "estado",
                "Solo se puede pagar una factura pendiente o vencida",
                409
            );
        }


        // - Una factura solo puede tener un pago.

        if (repo.existsByFactura_Id(factura.getId())) {

            throw new Excepcion(
                "idFactura",
                "La factura ya posee un pago registrado",
                409
            );
        }


        // - Determinar la fecha de pago.

        LocalDate hoy = LocalDate.now();

        LocalDate fechaPago = dto.getFechaPago();

        if (fechaPago == null) {

            fechaPago = hoy;
        }


        // Verificar que las fechas de la factura sean válidas.

        if (factura.getFechaEmision() == null
                || factura.getFechaVencimiento() == null
                || factura.getFechaVencimiento()
                          .isBefore(factura.getFechaEmision())) {

            throw new Excepcion(
                "idFactura",
                "La factura no posee fechas válidas",
                409
            );
        }


        // No se puede pagar antes de la emisión.

        if (fechaPago.isBefore(factura.getFechaEmision())) {

            throw new Excepcion(
                "fechaPago",
                "La fecha de pago no puede ser anterior a la emisión",
                400
            );
        }


        // No se puede pagar con fecha futura.

        if (fechaPago.isAfter(hoy)) {

            throw new Excepcion(
                "fechaPago",
                "La fecha de pago no puede ser futura",
                400
            );
        }


        //- Obtener el interés informado.


        BigDecimal interes = dto.getInteres();


        // - Validar el importe de la factura.

        Double importe = factura.getImporte();

        if (importe == null
                || !Double.isFinite(importe)
                || importe <= 0) {

            throw new Excepcion(
                "importe",
                "La factura no posee un importe válido",
                409
            );
        }




        BigDecimal importeFactura =
                BigDecimal.valueOf(importe);


        // El total debe ser igual al importe más el interés.

        BigDecimal importeEsperado =
                importeFactura.add(interes);


        // No permitir pagos parciales ni superiores.

        if (dto.getImportePagado()
                .compareTo(importeEsperado) != 0) {

            throw new Excepcion(
                "importePagado",
                "El importe pagado debe ser igual al importe de la factura más el interés",
                409
            );
        }


        // - Crear el pago.

        Pago pago = dto.toPojo();

        pago.setFactura(factura);
        pago.setFechaPago(fechaPago);


        // Guardar el pago.

        Pago pagoCreado;

        try {

            pagoCreado = repo.saveAndFlush(pago);

        } catch (DataIntegrityViolationException e) {

            throw new Excepcion(
                "idFactura",
                "No se pudo registrar el pago por una restricción de integridad",
                409
            );
        }


        // - Actualizar la factura a pagada.

        factura.setEstado("pagada");

        facturaRepo.saveAndFlush(factura);




        return pagoCreado.getId();
    }
}
package org.example.bytebuilderspozzeroterorigaldotheiler.Presentacion.pagos;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.MediosDePago;
import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.Pago;

import org.springframework.hateoas.RepresentationModel;

public class PagoResponseDTO
        extends RepresentationModel<PagoResponseDTO> {

    private Long id;
    private Long idFactura;
    private LocalDate fechaPago;
    private MediosDePago medioPago;
    private BigDecimal importePagado;
    private BigDecimal interes;


    public PagoResponseDTO(Pago pojo) {

        this.id = pojo.getId();
        this.idFactura = pojo.getFactura().getId();
        this.fechaPago = pojo.getFechaPago();
        this.medioPago = pojo.getMedioPago();
        this.importePagado = pojo.getImportePagado();
        this.interes = pojo.getInteres();
    }


    public Long getId() {
        return id;
    }

    public Long getIdFactura() {
        return idFactura;
    }

    public LocalDate getFechaPago() {
        return fechaPago;
    }

    public MediosDePago getMedioPago() {
        return medioPago;
    }

    public BigDecimal getImportePagado() {
        return importePagado;
    }

    public BigDecimal getInteres() {
        return interes;
    }
}
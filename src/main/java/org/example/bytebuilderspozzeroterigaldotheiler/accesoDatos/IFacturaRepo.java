package org.example.bytebuilderspozzeroterigaldotheiler.accesoDatos;

import java.util.List;
import org.example.bytebuilderspozzeroterigaldotheiler.entidades.Contrato;
import org.example.bytebuilderspozzeroterigaldotheiler.entidades.Factura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;

@Repository
public interface IFacturaRepo extends JpaRepository<Factura, Long> {

	List<Factura> findByEliminadoFalse();

	List<Factura> findByEstado(String estado);

	boolean existsByContratoAndTipoFacturacionAndFechaEmisionBetweenAndEliminadoFalse(Contrato contrato,
			String tipoFacturacion, LocalDate desde, LocalDate hasta);

	boolean existsByIdAndEliminadoFalse(Long id);

}

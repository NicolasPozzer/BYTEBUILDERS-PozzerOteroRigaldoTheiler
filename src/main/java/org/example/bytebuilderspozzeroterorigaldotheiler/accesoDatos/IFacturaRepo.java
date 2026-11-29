package org.example.bytebuilderspozzeroterorigaldotheiler.accesoDatos;

import java.util.List;
import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.Contrato;
import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.Factura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;

@Repository
public interface IFacturaRepo extends JpaRepository<Factura, Long> {

	List<Factura> findByEliminadoFalse();

	List<Factura> findByEstadoAndEliminadoFalse(String estado);

	Factura findByIdAndEliminadoFalse(Long id);

	boolean existsByContratoAndPeriodoAndTipoFacturacionAndEstadoNot(Contrato contrato, LocalDate periodo,
			String tipoFacturacion, String estado);

	List<Factura> findByContratoAndPeriodoAndTipoFacturacionAndEstadoNot(Contrato contrato, LocalDate periodo,
			String tipo, String estado);

	boolean existsByIdAndEliminadoFalse(Long id);

}
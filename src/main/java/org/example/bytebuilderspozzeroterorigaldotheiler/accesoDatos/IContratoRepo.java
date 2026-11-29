package org.example.bytebuilderspozzeroterorigaldotheiler.accesoDatos;

import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.Contrato;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IContratoRepo extends JpaRepository<Contrato, Long> {

	boolean existsByInquilinoDniOrPropietarioDni(Long dniInquilino, Long dniPropietario);

	boolean existsByNumeroAndEliminadoFalse(Long numero);

	Contrato findByNumeroAndEliminadoFalse(Long numero);
}

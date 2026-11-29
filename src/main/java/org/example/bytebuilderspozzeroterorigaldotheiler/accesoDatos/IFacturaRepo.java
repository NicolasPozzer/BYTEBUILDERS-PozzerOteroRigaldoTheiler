package org.example.bytebuilderspozzeroterorigaldotheiler.accesoDatos;

import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.Factura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IFacturaRepo extends JpaRepository<Factura, Long> {

	List<Factura> findByEliminadoFalse();

	Optional<Factura> findByIdAndEliminadoFalse(Long id);
}
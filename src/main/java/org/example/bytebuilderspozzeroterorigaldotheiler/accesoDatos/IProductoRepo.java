package org.example.bytebuilderspozzeroterorigaldotheiler.accesoDatos;

import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IProductoRepo extends JpaRepository<Producto, Long> {
	
	List<Producto> findByNombreContaining(String nombre);
	
	boolean existsByNombre(String nombre);

	boolean existsByNombreAndIdNot(String nombre, Long id);
}

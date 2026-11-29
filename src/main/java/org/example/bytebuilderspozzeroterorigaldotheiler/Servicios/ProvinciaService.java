package org.example.bytebuilderspozzeroterorigaldotheiler.Servicios;

import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.Provincia;

import java.util.List;
import java.util.Optional;

/**
 * Clase que permite gestionar la entidad Provincia en el sistema.
 * @author kuttel
 * @version 1.0
 */

public interface ProvinciaService {

	

	/**
	 * Obtiene la lista completa de Provincias
	 * @return Todas las Provincias
	 */
	List<Provincia> getAll();
	
	/**
	 * Obtiene una Provincia determinada
	 * @param idProvincia  Identificador de la Provincia buscada
	 * @return Provincia encontrada
	 */
	Optional<Provincia> getById(Long idProv) ;

}

package org.example.bytebuilderspozzeroterorigaldotheiler.accesoDatos;

import java.util.List;

import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.CategoriaIncidente;
import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.EstadoIncidente;
import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.Incidente;
import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.PrioridadIncidente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface IIncidenteRepo extends JpaRepository<Incidente, Long> {

	@Query("SELECT i FROM Incidente i " + "WHERE (:contratoId IS NULL OR i.contratoId = :contratoId) "
			+ "AND (:estado IS NULL OR i.estado = :estado) " + "AND (:categoria IS NULL OR i.categoria = :categoria) "
			+ "AND (:prioridad IS NULL OR i.prioridad = :prioridad) " + "ORDER BY i.fechaHoraAlta ASC")
	List<Incidente> filtrar(@Param("contratoId") Long contratoId, @Param("estado") EstadoIncidente estado,
			@Param("categoria") CategoriaIncidente categoria, @Param("prioridad") PrioridadIncidente prioridad);

}

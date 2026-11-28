package org.example.bytebuilderspozzeroterorigaldotheiler.accesoDatos;

import java.util.List;

import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.HistorialEstadoIncidente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IHistorialEstadoRepo extends JpaRepository<HistorialEstadoIncidente, Long> {

	List<HistorialEstadoIncidente> findByIncidente_IdOrderByFechaHoraAsc(Long incidenteId);
}

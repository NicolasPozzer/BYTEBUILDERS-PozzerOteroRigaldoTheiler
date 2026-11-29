package org.example.bytebuilderspozzeroterorigaldotheiler.accesoDatos;

import java.util.List;

import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.InformeResolucion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 *  Repo - informes de resolucion
 *  @author Jose Nicolas Pozzer
 */
@Repository
public interface IInformeResolucionRepo extends JpaRepository<InformeResolucion, Long> {

    @Query("SELECT i FROM InformeResolucion i "
            + "WHERE (:incidenteId IS NULL OR i.incidente.id = :incidenteId) "
            + "AND (:responsable IS NULL OR LOWER(i.responsable) LIKE LOWER(CONCAT('%', :responsable, '%'))) "
            + "ORDER BY i.fechaHoraResolucion ASC")
    List<InformeResolucion> filtrar(@Param("incidenteId") Long incidenteId,
                                    @Param("responsable") String responsable);
}
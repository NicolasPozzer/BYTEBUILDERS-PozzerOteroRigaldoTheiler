package org.example.bytebuilderspozzeroterorigaldotheiler.accesoDatos;

import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.Incidente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IIncidenteRepo extends JpaRepository<Incidente, Long> {

}

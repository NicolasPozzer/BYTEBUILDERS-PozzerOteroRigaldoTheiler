package org.example.bytebuilderspozzeroterorigaldotheiler.Servicios;

import org.example.bytebuilderspozzeroterorigaldotheiler.excepciones.Excepcion;
import org.example.bytebuilderspozzeroterorigaldotheiler.Presentacion.personas.PersonaDTO;
import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.Persona;

import java.util.List;
import java.util.Optional;

public interface PersonaService {
    List<Persona> getAll();
    Optional<Persona> getById(Long dni) throws Excepcion;
    Long insert(PersonaDTO dto) throws Excepcion;
    Persona update(PersonaDTO dto, Long dni) throws Excepcion;
    void delete(Long dni) throws Excepcion;
}

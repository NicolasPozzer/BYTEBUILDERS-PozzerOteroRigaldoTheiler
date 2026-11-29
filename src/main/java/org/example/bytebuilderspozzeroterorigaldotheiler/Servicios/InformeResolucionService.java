package org.example.bytebuilderspozzeroterorigaldotheiler.Servicios;

import java.util.List;

import org.example.bytebuilderspozzeroterorigaldotheiler.Presentacion.informesresolucion.InformeResolucionDTO;
import org.example.bytebuilderspozzeroterorigaldotheiler.Presentacion.informesresolucion.InformeResolucionResponseDTO;
import org.example.bytebuilderspozzeroterorigaldotheiler.excepciones.Excepcion;


/**
 *  interfaz del servicio - informes de resolucion
 *  @author Jose Nicolas Pozzer
 */
public interface InformeResolucionService {

    List<InformeResolucionResponseDTO> getAll(Long incidenteId, String responsable);

    InformeResolucionResponseDTO getById(Long id) throws Excepcion;

    Long resolver(InformeResolucionDTO dto) throws Excepcion;
}
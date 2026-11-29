package org.example.bytebuilderspozzeroterorigaldotheiler.Servicios;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.example.bytebuilderspozzeroterorigaldotheiler.Presentacion.informesresolucion.InformeResolucionDTO;
import org.example.bytebuilderspozzeroterorigaldotheiler.Presentacion.informesresolucion.InformeResolucionResponseDTO;
import org.example.bytebuilderspozzeroterorigaldotheiler.accesoDatos.IHistorialEstadoRepo;
import org.example.bytebuilderspozzeroterorigaldotheiler.accesoDatos.IIncidenteRepo;
import org.example.bytebuilderspozzeroterorigaldotheiler.accesoDatos.IInformeResolucionRepo;
import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.EstadoIncidente;
import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.HistorialEstadoIncidente;
import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.Incidente;
import org.example.bytebuilderspozzeroterorigaldotheiler.entidades.InformeResolucion;
import org.example.bytebuilderspozzeroterorigaldotheiler.excepciones.Excepcion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 *  Servicio - informes de resolucion
 *  @author Jose Nicolas Pozzer
 */
@Service
public class InformeResolucionServiceIMPL implements InformeResolucionService {

    @Autowired
    private IInformeResolucionRepo repoInforme;

    @Autowired
    private IIncidenteRepo repoIncidente;

    @Autowired
    private IHistorialEstadoRepo repoHistorialEstado;

    @Override
    public List<InformeResolucionResponseDTO> getAll(Long incidenteId, String responsable) {

        String filtroResponsable = (responsable == null || responsable.isBlank()) ? null : responsable.trim();

        List<InformeResolucion> informes = repoInforme.filtrar(incidenteId, filtroResponsable);

        List<InformeResolucionResponseDTO> respuesta = new ArrayList<>();

        for (int i = 0; i < informes.size(); i++) {
            respuesta.add(toResponseDTO(informes.get(i)));
        }

        return respuesta;
    }

    @Override
    public InformeResolucionResponseDTO getById(Long id) throws Excepcion {

        InformeResolucion informe = repoInforme.findById(id)
                .orElseThrow(() -> new Excepcion("id", "No se encontró el informe de resolución solicitado", 404));

        return toResponseDTO(informe);
    }

    /*
        operacion completa de resolucion. Las tres acciones (crear informe, cambiar el
        incidente a RESUELTO y registrar la transicion en el historial) se ejecutan en
        una misma transacción: si algo falla, no se persiste nada
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long resolver(InformeResolucionDTO dto) throws Excepcion {

            // ---------- validaciones de datos (400) -----
        if (dto == null) {
            throw new Excepcion("dto", "Los datos del informe son obligatorios", 400);
        }
        if (dto.getIncidenteId() == null) {
            throw new Excepcion("incidenteId", "El incidente es obligatorio", 400);
        }
        if (dto.getDescripcionTrabajo() == null || dto.getDescripcionTrabajo().isBlank()) {
            throw new Excepcion("descripcionTrabajo", "La descripción del trabajo realizado es obligatoria", 400);
        }
        if (dto.getCosto() == null) {
            throw new Excepcion("costo", "El costo es obligatorio (informar 0 cuando no corresponda)", 400);
        }
        if (dto.getCosto().compareTo(BigDecimal.ZERO) < 0) {
            throw new Excepcion("costo", "El costo no puede ser negativo", 400);
        }
        if (dto.getResponsable() == null || dto.getResponsable().isBlank()) {
            throw new Excepcion("responsable", "El responsable o técnico es obligatorio", 400);
        }

        // -- existencia (404) ------
        Incidente incidente = repoIncidente.findById(dto.getIncidenteId())
                .orElseThrow(() -> new Excepcion("incidenteId", "No se encontró el incidente solicitado", 404));

        // ---------- regla de negocio (409) ----
        if (incidente.getEstado() != EstadoIncidente.EN_PROCESO) {
            throw new Excepcion("estado", "Solo se pueden resolver incidentes que estén en proceso", 409);
        }

        // misma fecha y hora para el informe y la transición del historial
        LocalDateTime fechaHoraResolucion = LocalDateTime.now();

        try {
            // cambiamos estado del incidente
            incidente.setEstado(EstadoIncidente.RESUELTO);
            repoIncidente.save(incidente);

            // agregamos transicin al historial
            HistorialEstadoIncidente historial = new HistorialEstadoIncidente();
            historial.setIncidente(incidente);
            historial.setEstadoAnterior(EstadoIncidente.EN_PROCESO);
            historial.setEstadoNuevo(EstadoIncidente.RESUELTO);
            historial.setFechaHora(fechaHoraResolucion);
            HistorialEstadoIncidente historialGuardado = repoHistorialEstado.save(historial);

            // creamos el informe, vinculado a esa transicion
            InformeResolucion informe = new InformeResolucion();
            informe.setIncidente(incidente);
            informe.setHistorialEstado(historialGuardado);
            informe.setDescripcionTrabajo(dto.getDescripcionTrabajo().trim());
            informe.setFechaHoraResolucion(fechaHoraResolucion);
            informe.setCosto(dto.getCosto());
            informe.setObservaciones(dto.getObservaciones());
            informe.setResponsable(dto.getResponsable().trim());

            return repoInforme.saveAndFlush(informe).getId();

        } catch (DataIntegrityViolationException e) {
            throw new Excepcion("incidenteId", "Ya existe un informe para esta resolución del incidente", 409);
        }
    }

    private InformeResolucionResponseDTO toResponseDTO(InformeResolucion informe) {

        InformeResolucionResponseDTO dto = new InformeResolucionResponseDTO();

        dto.setId(informe.getId());
        dto.setIncidenteId(informe.getIncidente().getId());
        dto.setDescripcionTrabajo(informe.getDescripcionTrabajo());
        dto.setFechaHoraResolucion(informe.getFechaHoraResolucion());
        dto.setCosto(informe.getCosto());
        dto.setObservaciones(informe.getObservaciones());
        dto.setResponsable(informe.getResponsable());

        return dto;
    }
}
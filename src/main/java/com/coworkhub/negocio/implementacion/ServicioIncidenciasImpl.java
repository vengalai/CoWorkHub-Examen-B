package com.coworkhub.negocio.implementacion;

import com.coworkhub.negocio.excepcion.RecursoNoEncontradoException;
import com.coworkhub.negocio.excepcion.ReglaNegocioException;
import com.coworkhub.negocio.model.*;
import com.coworkhub.negocio.servicio.ServicioIncidencias;
import com.coworkhub.persistencia.repositorio.*;
import com.coworkhub.presentacion.dto.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class ServicioIncidenciasImpl implements ServicioIncidencias {
    private final RepositorioReservas reservas;
    private final RepositorioSalas salas;
    private final RepositorioIncidencias incidencias;
    private final Clock reloj;

    public ServicioIncidenciasImpl(RepositorioReservas reservas, RepositorioSalas salas,
                                   RepositorioIncidencias incidencias, Clock reloj) {
        this.reservas = reservas;
        this.salas = salas;
        this.incidencias = incidencias;
        this.reloj = reloj;
    }

    @Override
    @Transactional
    public RespuestaIncidencia reportar(Long reservaId, SolicitudIncidencia solicitud) {
        Reserva reserva = reservas.bloquearPorId(reservaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Reserva", reservaId));
        if (reserva.getEstado() != EstadoReserva.CONFIRMED && reserva.getEstado() != EstadoReserva.COMPLETED) {
            throw new ReglaNegocioException("EX-01", "Solo se admiten incidencias de reservas confirmadas o completadas");
        }
        if (incidencias.existsByBookingId(reservaId)) {
            throw new ReglaNegocioException("EX-02", "La reserva ya tiene una incidencia");
        }

        LocalDateTime fecha = LocalDateTime.now(reloj).withNano(0);
        Incident incidencia = incidencias.save(new Incident(reserva, solicitud.tipo(), solicitud.descripcion(), fecha));
        return new RespuestaIncidencia(incidencia.getId(), reservaId, solicitud.tipo(), solicitud.descripcion(), fecha);
    }

    @Override
    public List<RespuestaIncidencia> listar(Long salaId) {
        verificarSala(salaId);
        return incidencias.listarPorSala(salaId);
    }

    @Override
    public ResumenIncidencias resumir(Long salaId) {
        verificarSala(salaId);
        List<IncidentType> tipos = incidencias.tiposPorSala(salaId);
        Map<IncidentType, Long> porTipo = new EnumMap<>(IncidentType.class);
        for (IncidentType tipo : tipos) {
            long cantidad = porTipo.getOrDefault(tipo, 0L);
            porTipo.put(tipo, cantidad + 1);
        }
        return new ResumenIncidencias(salaId, tipos.size(), porTipo);
    }

    private void verificarSala(Long salaId) {
        if (!salas.existsById(salaId)) {
            throw new RecursoNoEncontradoException("Sala", salaId);
        }
    }
}

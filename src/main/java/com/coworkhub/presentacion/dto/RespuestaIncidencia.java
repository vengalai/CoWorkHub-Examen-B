package com.coworkhub.presentacion.dto;

import com.coworkhub.negocio.model.IncidentType;
import java.time.LocalDateTime;

public record RespuestaIncidencia(Long id, Long reservaId, IncidentType tipo,
                                  String descripcion, LocalDateTime fecha) {}

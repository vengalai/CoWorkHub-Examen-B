package com.coworkhub.presentacion.dto;

import com.coworkhub.negocio.model.IncidentType;
import java.util.Map;

public record ResumenIncidencias(Long salaId, long total, Map<IncidentType, Long> porTipo) {}

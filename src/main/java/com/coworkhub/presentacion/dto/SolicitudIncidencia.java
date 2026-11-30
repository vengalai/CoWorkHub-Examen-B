package com.coworkhub.presentacion.dto;

import com.coworkhub.negocio.model.IncidentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SolicitudIncidencia(@NotNull IncidentType tipo,
                                  @NotBlank @Size(max = 500) String descripcion) {}

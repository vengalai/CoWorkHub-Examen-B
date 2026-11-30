package com.coworkhub.presentacion.controlador;

import com.coworkhub.negocio.servicio.ServicioIncidencias;
import com.coworkhub.presentacion.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Incidencias")
public class ControladorIncidencias {
    private final ServicioIncidencias servicio;

    public ControladorIncidencias(ServicioIncidencias servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/reservas/{id}/incidencia")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('MEMBER') and @autorizacionServicio.puedeVerReserva(#id)")
    @Operation(summary = "Reporta una incidencia sobre una reserva propia confirmada o completada")
    @ApiResponse(responseCode = "201", description = "Incidencia registrada")
    @ApiResponse(responseCode = "409", description = "EX-01: estado no permitido. EX-02: la incidencia ya existe")
    public RespuestaIncidencia reportar(@PathVariable Long id, @Valid @RequestBody SolicitudIncidencia solicitud) {
        return servicio.reportar(id, solicitud);
    }

    @GetMapping("/salas/{id}/incidencias")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    @Operation(summary = "Lista las incidencias de una sala, de la más reciente a la más antigua")
    public List<RespuestaIncidencia> listar(@PathVariable Long id) {
        return servicio.listar(id);
    }

    @GetMapping("/salas/{id}/incidencias/resumen")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    @Operation(summary = "Devuelve el total de incidencias y su distribución por tipo")
    public ResumenIncidencias resumir(@PathVariable Long id) {
        return servicio.resumir(id);
    }
}

package com.coworkhub.negocio.servicio;

import com.coworkhub.presentacion.dto.*;
import java.util.List;

public interface ServicioIncidencias {
    RespuestaIncidencia reportar(Long reservaId, SolicitudIncidencia solicitud);
    List<RespuestaIncidencia> listar(Long salaId);
    ResumenIncidencias resumir(Long salaId);
}

package com.coworkhub.persistencia.repositorio;

import com.coworkhub.negocio.model.Incident;
import com.coworkhub.negocio.model.IncidentType;
import com.coworkhub.presentacion.dto.RespuestaIncidencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface RepositorioIncidencias extends JpaRepository<Incident, Long> {

    boolean existsByBookingId(Long reservaId);

    @Query("""
            select new com.coworkhub.presentacion.dto.RespuestaIncidencia(
                i.id, i.booking.id, i.type, i.description, i.createdAt)
            from Incident i where i.booking.sala.id = :salaId
            order by i.createdAt desc, i.id desc
            """)
    List<RespuestaIncidencia> listarPorSala(Long salaId);

    @Query("select i.type from Incident i where i.booking.sala.id = :salaId")
    List<IncidentType> tiposPorSala(Long salaId);
}

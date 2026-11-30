package com.coworkhub.negocio.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "incidents")
public class Incident {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false, unique = true)
    private Reserva booking;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private IncidentType type;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected Incident() {}

    public Incident(Reserva booking, IncidentType type, String description, LocalDateTime createdAt) {
        this.booking = booking;
        this.type = type;
        this.description = description;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
}

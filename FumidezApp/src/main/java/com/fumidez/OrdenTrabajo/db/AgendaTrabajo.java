package com.fumidez.OrdenTrabajo.db;

import com.fumidez.OrdenTrabajo.enums.EstadoAgenda;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "agenda_trabajo")
@Data
public class AgendaTrabajo {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "agenda_trabajo_id_seq"
    )
    @SequenceGenerator(
            name = "agenda_trabajo_id_seq",
            sequenceName = "agenda_trabajo_id_seq",
            allocationSize = 1
    )
    private Integer id;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;

    @Column(name = "hora_fin", nullable = false)
    private LocalTime horaFin;

    @Column(name = "cliente_id")
    private Integer clienteId;

    @Column(name = "sucursal_id")
    private Integer sucursalId;

    @Column(name = "usuario_id")
    private Integer usuarioId;

    @Column(nullable = false)
    private String titulo;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoAgenda estado = EstadoAgenda.AGENDADO;

    @Column(name = "orden_trabajo_id")
    private Integer ordenTrabajoId;
}
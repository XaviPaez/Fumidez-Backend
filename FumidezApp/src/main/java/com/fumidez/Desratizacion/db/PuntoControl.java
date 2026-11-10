package com.fumidez.Desratizacion.db;

import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

import java.time.LocalDateTime;

@Entity
@Table(name = "punto_control")
@Data
@ToString
public class PuntoControl {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "punto_control_id_seq"
    )
    @SequenceGenerator(
            name = "punto_control_id_seq",
            sequenceName = "punto_control_id_seq",
            allocationSize = 1
    )
    private Integer id;

    @Column(name = "cliente_id", nullable = false)
    private Integer clienteId;

    @Column(name = "sucursal_id")
    private Integer sucursalId;

    @Column(name = "numero_punto", nullable = false)
    private Integer numeroPunto;

    @Column(nullable = false)
    private String ubicacion;

    @Column(length = 500)
    private String observaciones;

    @Column(name = "tipo_identificador_cordon")
    private Boolean tipoIdentificadorCordon;

    private String csp;

    @Column(nullable = false)
    private Boolean activo = true;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @PrePersist
    public void prePersist() {

        if (activo == null) {
            activo = true;
        }

        if (fechaCreacion == null) {
            fechaCreacion = LocalDateTime.now();
        }
    }
}
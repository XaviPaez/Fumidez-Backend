package com.fumidez.OrdenTrabajo.db;

import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import com.fumidez.OrdenTrabajo.enums.EstadoOrdenTrabajo;
import java.time.LocalDateTime;

@Entity
@Table(name = "orden_trabajo")
@Data
@ToString
public class OrdenTrabajo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private Date fecha;
    private LocalTime hora;
    private LocalTime horaFin;
    private String numeroOrden;
    @Column(columnDefinition = "TEXT")
    private String descripcion;
    private String area;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoOrdenTrabajo estado;
    @Column(name = "usuario_id")
    public Integer idUsuarios;

    @Column(name = "cliente_id")
    public Integer idClientes;
    @OneToMany(mappedBy = "ordenTrabajo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Servicio> servicios = new ArrayList<>();

    @Column(name = "sucursal_id")
    private Integer idSucursal;


// Dentro de la clase OrdenTrabajo:

    @Column(name = "firma_cliente", columnDefinition = "bytea")
    private byte[] firmaCliente;

    @Column(name = "fecha_firma")
    private LocalDateTime fechaFirma;

    @Column(name = "firma_admin", columnDefinition = "bytea")
    private byte[] firmaAdmin;

    @Column(name = "fecha_firma_admin")
    private LocalDateTime fechaFirmaAdmin;


}

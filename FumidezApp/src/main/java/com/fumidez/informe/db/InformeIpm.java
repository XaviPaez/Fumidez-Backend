package com.fumidez.informe.db;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "informe_ipm")
@Data
@ToString
public class InformeIpm {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "informe_id_seq")
    @SequenceGenerator(name = "informe_id_seq", sequenceName = "informe_id_seq", allocationSize = 1)
    private Integer id;
    private String numFactura;
    @Column(columnDefinition = "TEXT")
    private String observacion;
    @Column(columnDefinition = "TEXT")
    private String recomendaciones;
    private String frecuencia;
    private BigDecimal precio;
    private String tiempo;
    private Integer idOrden;

    @Column(name = "firma_cliente")
    private byte[] firmaCliente;

    @Column(name = "firma_tecnico")
    private byte[] firmaTecnico;

    @Column(name = "fecha_firma_cliente")
    private java.time.LocalDateTime fechaFirmaCliente;

    @Column(name = "fecha_firma_tecnico")
    private java.time.LocalDateTime fechaFirmaTecnico;

    @OneToMany(mappedBy = "informeIpm", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<Procedimineto> procediminetos;

    @OneToOne(mappedBy = "informeIpm", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private SanitizacionConfidencial sanitizacionConfidencial;



}

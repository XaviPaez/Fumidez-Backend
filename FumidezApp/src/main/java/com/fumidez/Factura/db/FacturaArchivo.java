package com.fumidez.Factura.db;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

@Entity
@Table(name = "factura_archivo")
@Data
@ToString(exclude = "factura")
public class FacturaArchivo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // Nombre original del archivo
    private String nombreArchivo;

    // Nombre con el que se guarda físicamente
    private String nombreArchivoServidor;

    // Ruta o URL
    private String rutaArchivo;

    // Clave del objeto en el proveedor de almacenamiento (local hoy, S3 en AWS).
    private String storageKey;

    // application/pdf, image/png, etc.
    private String tipoArchivo;

    // Tamaño en bytes
    private Long tamanioArchivo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_factura")
    @JsonBackReference
    private Factura factura;

}
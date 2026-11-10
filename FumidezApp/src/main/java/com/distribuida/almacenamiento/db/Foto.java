package com.distribuida.almacenamiento.db;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.io.Serializable;

@Entity
@Table(name = "foto")
@Data
@ToString
@AllArgsConstructor
public class Foto implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "informe_id_seq")
    @SequenceGenerator(
            name = "informe_id_seq",
            sequenceName = "informe_id_seq",
            allocationSize = 1
    )
    Integer id;

    String nombre;
    Integer idInforme;
    String mimeType;

    @Lob
    @JsonIgnore
    String fotoBase64;

    String storageKey;

    String pieImagen;

    public Foto() {
    }

    public Foto(String nombre, String mimeType, String fotoBase64) {
        this.nombre = nombre;
        this.mimeType = mimeType;
        this.fotoBase64 = fotoBase64;
    }

    public Foto(
            String nombre,
            String mimeType,
            String fotoBase64,
            Integer idInforme
    ) {
        this.nombre = nombre;
        this.mimeType = mimeType;
        this.fotoBase64 = fotoBase64;
        this.idInforme = idInforme;
    }
}
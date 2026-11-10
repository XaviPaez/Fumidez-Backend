package com.fumidez.plaga.dto;

import com.fumidez.plaga.db.Plaga;
import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;

@Data
@ToString
public class CantidadProductoPlagaDto {
    Integer id;
    PlagaDto plaga;
    BigDecimal cantidadProducto;
    ProductoDto productoDto;
}

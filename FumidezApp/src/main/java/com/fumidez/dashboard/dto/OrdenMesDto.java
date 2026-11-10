package com.fumidez.dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OrdenMesDto {
    private String mes;
    private long cantidad;
}
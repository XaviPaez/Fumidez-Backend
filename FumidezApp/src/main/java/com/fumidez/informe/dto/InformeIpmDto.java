package com.fumidez.informe.dto;

import com.fumidez.informe.db.InformeIpm;
import com.fumidez.informe.db.Procedimineto;
import com.fumidez.informe.db.SanitizacionConfidencial;
import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Data
@ToString
public class InformeIpmDto {

    private Integer id;
    private String numFactura;
    private String observacion;
    private String recomendaciones;
    private String frecuencia;
    private BigDecimal precio;
    private String tiempo;
    private byte[] firmaCliente;
    private byte[] firmaTecnico;

    private OrdenDto ordenDto;
    private List<FormularioIpmDto> formularioIpmDtos;
    private List<PlagaDto> plagaDtos;
    private List<ProcediminetoDto> procedimientoDtos;
    private SanitizacionConfidencialDto sanitizacionConfidencialDto;

    public static InformeIpm convertirDto(InformeIpmDto informeIpmDto) {
        InformeIpm informeIpm = new InformeIpm();
        informeIpm.setId(informeIpmDto.getId());
        informeIpm.setNumFactura(informeIpmDto.getNumFactura());
        informeIpm.setObservacion(informeIpmDto.getObservacion());
        informeIpm.setRecomendaciones(informeIpmDto.getRecomendaciones());
        informeIpm.setFrecuencia(informeIpmDto.getFrecuencia());
        informeIpm.setPrecio(informeIpmDto.getPrecio());
        informeIpm.setIdOrden(informeIpmDto.getOrdenDto().getId());
        informeIpm.setTiempo(informeIpmDto.getTiempo());
        List<Procedimineto> procediminetos = informeIpmDto.getProcedimientoDtos().stream()
                .map(procediminetoDto -> {
                    Procedimineto p = new Procedimineto();
                    p.setTipoProcedimiento(procediminetoDto.getTipoProcedimiento());
                    p.setInformeIpm(informeIpm);
                    return p;
                }).toList();
        if (informeIpmDto.getSanitizacionConfidencialDto() != null) {
            SanitizacionConfidencial sanitizacionConfidencial = new SanitizacionConfidencial();
            sanitizacionConfidencial.setId(informeIpmDto.getSanitizacionConfidencialDto().getId());
            sanitizacionConfidencial.setAreaInterna(informeIpmDto.getSanitizacionConfidencialDto().getAreaInterna());
            sanitizacionConfidencial.setAreaExterna(informeIpmDto.getSanitizacionConfidencialDto().getAreaExterna());
            sanitizacionConfidencial.setAreaOpc1(informeIpmDto.getSanitizacionConfidencialDto().getAreaOpc1());
            sanitizacionConfidencial.setAreaOpc2(informeIpmDto.getSanitizacionConfidencialDto().getAreaOpc2());
            sanitizacionConfidencial.setAreaNombreOpc1(informeIpmDto.getSanitizacionConfidencialDto().getAreaNombreOpc1());
            sanitizacionConfidencial.setAreaNombreOpc2(informeIpmDto.getSanitizacionConfidencialDto().getAreaNombreOpc2());
            sanitizacionConfidencial.setInformeIpm(informeIpm);
            informeIpm.setSanitizacionConfidencial(sanitizacionConfidencial); // Asignar directamente
        }
        informeIpm.setProcediminetos(procediminetos);
        return informeIpm;
    }

}

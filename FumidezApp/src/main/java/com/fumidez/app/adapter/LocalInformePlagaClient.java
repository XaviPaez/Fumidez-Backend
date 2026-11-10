package com.fumidez.app.adapter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fumidez.informe.client.PlagasRestClient;
import com.fumidez.informe.dto.CantidadProductoDto;
import com.fumidez.informe.dto.PlagaDto;
import com.fumidez.informe.dto.ProductoDto;
import com.fumidez.plaga.Service.PlagaService;
import com.fumidez.plaga.repository.PlagaRepository;
import com.fumidez.producto.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class LocalInformePlagaClient implements PlagasRestClient  {

    private final PlagaRepository plagaRepository;
    private final PlagaService plagaService;
    private final ProductoRepository productoRepository;
    private final ObjectMapper objectMapper;

    @Override
    public List<PlagaDto> findByIdInforme(Integer id) {

        return plagaRepository.findByInformeId(id)
                .stream()
                .map(plaga -> {

                    PlagaDto plagaDto = new PlagaDto();

                    plagaDto.setId(plaga.getId());
                    plagaDto.setInformeId(plaga.getInformeId());
                    plagaDto.setTipoPlaga(plaga.getTipoPlaga());

                    // =====================================================
                    // PRODUCTOS UTILIZADOS PARA ESTA PLAGA
                    // =====================================================

                    List<CantidadProductoDto> cantidades =
                            plaga.getCantidadProductoPlaga()
                                    .stream()
                                    .map(cantidad -> {

                                        CantidadProductoDto cantidadDto =
                                                new CantidadProductoDto();

                                        cantidadDto.setId(
                                                cantidad.getId()
                                        );

                                        cantidadDto.setCantidadProducto(
                                                cantidad.getCantidadProducto()
                                        );

                                        // El productoId está almacenado
                                        // en cantidad_producto_plaga.
                                        if (cantidad.getProductoId() != null) {

                                            ProductoDto productoDto =
                                                    productoRepository
                                                            .findById(
                                                                    cantidad.getProductoId()
                                                            )
                                                            .map(producto ->
                                                                    objectMapper.convertValue(
                                                                            producto,
                                                                            ProductoDto.class
                                                                    )
                                                            )
                                                            .orElse(null);

                                            cantidadDto.setProductoDto(
                                                    productoDto
                                            );
                                        }

                                        return cantidadDto;
                                    })
                                    .toList();

                    plagaDto.setCantidadProductoPlaga(
                            cantidades
                    );

                    return plagaDto;
                })
                .toList();
    }

    @Override
    public ResponseEntity<String> createList(
            List<PlagaDto> plagas) {

        var localDtos =
                plagas.stream()
                        .map(dto ->
                                objectMapper.convertValue(
                                        dto,
                                        com.fumidez.plaga.dto.PlagaDto.class
                                )
                        )
                        .toList();

        plagaService.guardarListaPlagas(
                localDtos
        );

        return ResponseEntity.ok(
                "Plagas creadas correctamente"
        );
    }
}
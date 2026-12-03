package com.fumidez.plaga.Service;

import com.fumidez.plaga.client.ProductoRestClient;
import com.fumidez.plaga.db.CantidadProductoPlaga;
import com.fumidez.plaga.db.Plaga;
import com.fumidez.plaga.dto.PlagaDto;
import com.fumidez.plaga.dto.ProductoDto;
import com.fumidez.plaga.repository.PlagaRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class PlagaService {

    private final PlagaRepository plagaRepository;
    private final ProductoRestClient productoRestClient;

    public void guardarListaPlagas(List<PlagaDto> plagasDto) {

        List<Plaga> plagas = plagasDto.stream().map(plagaDto -> {

            Plaga plaga = new Plaga();
            plaga.setInformeId(plagaDto.getInformeId());
            plaga.setTipoPlaga(plagaDto.getTipoPlaga());

            List<CantidadProductoPlaga> cantidades =
                    plagaDto.getCantidadProductoPlaga()
                            .stream()
                            .map(cantidadDto -> {

                                CantidadProductoPlaga cantidad =
                                        new CantidadProductoPlaga();

                                cantidad.setCantidadProducto(
                                        cantidadDto.getCantidadProducto()
                                );

                                cantidad.setProductoId(
                                        cantidadDto.getProductoDto().getId()
                                );

                                cantidad.setPlaga(plaga);

                                return cantidad;

                            }).toList();

            plaga.setCantidadProductoPlaga(cantidades);

            return plaga;

        }).toList();

        // Guarda primero
        plagaRepository.saveAll(plagas);

        // Luego descuenta inventario
        for (Plaga plaga : plagas) {

            for (CantidadProductoPlaga cantidad : plaga.getCantidadProductoPlaga()) {

                ProductoDto producto = new ProductoDto();

                producto.setId(cantidad.getProductoId());

                producto.setCantidad(cantidad.getCantidadProducto());

                try {
                    System.out.println("ID = " + producto.getId());
                    System.out.println("Cantidad = " + producto.getCantidad());

                    productoRestClient.descontarStock(producto);

                } catch (Exception e) {

                    System.out.println("ERROR");
                    e.printStackTrace();

                    throw e;
                }
            }

        }

    }


    /*
     * Reemplaza las plagas de un informe de forma segura
     * para el inventario: primero devuelve el stock de
     * las cantidades anteriores y luego descuenta las nuevas.
     */
    public void reemplazarPlagasDeInforme(
            Integer informeId,
            List<PlagaDto> plagasDto) {

        List<Plaga> existentes =
                plagaRepository.findByInformeId(informeId);

        // 1. Devolver el stock de lo registrado antes
        for (Plaga plaga : existentes) {

            for (CantidadProductoPlaga cantidad :
                    plaga.getCantidadProductoPlaga()) {

                ProductoDto producto = new ProductoDto();

                producto.setId(cantidad.getProductoId());

                producto.setCantidad(cantidad.getCantidadProducto());

                productoRestClient.devolverStock(producto);
            }
        }

        // 2. Eliminar las plagas anteriores
        plagaRepository.deleteAll(existentes);

        plagaRepository.flush();

        // 3. Guardar las nuevas (descuenta stock nuevamente)
        if (plagasDto != null && !plagasDto.isEmpty()) {
            guardarListaPlagas(plagasDto);
        }
    }
}

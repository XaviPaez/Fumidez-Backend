package com.fumidez.producto.service;

import com.fumidez.producto.db.Producto;
import com.fumidez.producto.exception.StockInsuficienteException;
import com.fumidez.producto.repository.ProductoRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@Transactional
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;

    @Transactional
    public void descontarStock(Integer idProducto,
                               BigDecimal cantidad) {

        Producto producto = productoRepository.findById(idProducto)
                .orElseThrow(() ->
                        new RuntimeException("Producto no encontrado")
                );

        if (producto.getCantidad().compareTo(cantidad) < 0) {
            throw new StockInsuficienteException(
                    "Stock insuficiente para " + producto.getNombre()
                            + ". Disponible: " + producto.getCantidad()
                            + ", solicitado: " + cantidad
            );
        }

        producto.setCantidad(
                producto.getCantidad().subtract(cantidad)
        );

        productoRepository.save(producto);
    }

    @Transactional
    public void devolverStock(Integer idProducto,
                              BigDecimal cantidad) {

        Producto producto = productoRepository.findById(idProducto)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        producto.setCantidad(
                producto.getCantidad().add(cantidad)
        );

        productoRepository.save(producto);
    }

}
package com.fumidez.gastos.service;

import com.fumidez.Usuarios.db.Usuario;
import com.fumidez.Usuarios.repository.UsuarioRepository;
import com.fumidez.gastos.db.CompraProducto;
import com.fumidez.gastos.dto.CompraProductoRequest;
import com.fumidez.gastos.repository.CompraProductoRepository;
import com.fumidez.producto.db.Producto;
import com.fumidez.producto.repository.ProductoRepository;
import com.fumidez.storage.StorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CompraProductoService {

    private final CompraProductoRepository compraProductoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final StorageService storageService;


    // =====================================================
    // REGISTRAR COMPRA
    // =====================================================

    @Transactional
    public CompraProducto registrarCompra(
            CompraProductoRequest request,
            String correoUsuario
    ) {

        validarRequest(request);

        Producto producto =
                obtenerProducto(
                        request.getIdProducto()
                );

        Usuario usuario =
                obtenerUsuario(
                        correoUsuario
                );


        // =================================================
        // CALCULAR COMPRA
        // =================================================

        BigDecimal cantidad =
                request.getCantidad()
                        .setScale(
                                2,
                                RoundingMode.HALF_UP
                        );


        BigDecimal costoUnitario =
                request.getCostoUnitario()
                        .setScale(
                                4,
                                RoundingMode.HALF_UP
                        );


        BigDecimal costoTotal =
                calcularCostoTotal(
                        cantidad,
                        costoUnitario
                );


        // =================================================
        // ACTUALIZAR INVENTARIO
        // =================================================

        aplicarEntradaInventario(
                producto,
                cantidad,
                costoTotal
        );


        productoRepository.save(
                producto
        );


        // =================================================
        // CREAR HISTORIAL
        // =================================================

        CompraProducto compra =
                new CompraProducto();


        compra.setFecha(
                LocalDateTime.now()
        );


        compra.setIdProducto(
                producto.getId()
        );


        compra.setIdProveedor(
                resolverProveedor(
                        request,
                        producto
                )
        );


        compra.setCantidad(
                cantidad
        );


        compra.setCostoUnitario(
                costoUnitario
        );


        compra.setCostoTotal(
                costoTotal
        );


        compra.setNumeroDocumento(
                normalizarTexto(
                        request.getNumeroDocumento()
                )
        );


        compra.setObservacion(
                normalizarTexto(
                        request.getObservacion()
                )
        );


        compra.setFormaPago(
                request.getFormaPago()
        );


        compra.setIdOrden(
                request.getIdOrden()
        );


        compra.setIdUsuario(
                usuario.getId()
        );


        // =================================================
        // COMPROBANTE
        // =================================================

        guardarComprobanteNuevo(
                compra,
                request.getComprobante()
        );


        return compraProductoRepository.save(
                compra
        );
    }


    // =====================================================
    // ACTUALIZAR COMPRA
    // =====================================================

    @Transactional
    public CompraProducto actualizarCompra(
            Integer idCompra,
            CompraProductoRequest request,
            String correoUsuario
    ) {

        validarRequest(request);


        // Solo verificamos que siga siendo un usuario válido.
        obtenerUsuario(
                correoUsuario
        );


        CompraProducto compra =
                compraProductoRepository
                        .findById(
                                idCompra
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Compra no encontrada"
                                )
                        );


        Producto productoAnterior =
                obtenerProducto(
                        compra.getIdProducto()
                );


        Producto productoNuevo =
                obtenerProducto(
                        request.getIdProducto()
                );


        BigDecimal cantidadAnterior =
                compra.getCantidad();


        BigDecimal costoTotalAnterior =
                compra.getCostoTotal();


        BigDecimal cantidadNueva =
                request.getCantidad()
                        .setScale(
                                2,
                                RoundingMode.HALF_UP
                        );


        BigDecimal costoUnitarioNuevo =
                request.getCostoUnitario()
                        .setScale(
                                4,
                                RoundingMode.HALF_UP
                        );


        BigDecimal costoTotalNuevo =
                calcularCostoTotal(
                        cantidadNueva,
                        costoUnitarioNuevo
                );


        // =================================================
        // MISMO PRODUCTO
        // =================================================

        if (
                productoAnterior
                        .getId()
                        .equals(
                                productoNuevo.getId()
                        )
        ) {

            ajustarMismoProducto(
                    productoAnterior,
                    cantidadAnterior,
                    costoTotalAnterior,
                    cantidadNueva,
                    costoTotalNuevo
            );


            productoRepository.save(
                    productoAnterior
            );

        }

        // =================================================
        // CAMBIO DE PRODUCTO
        // =================================================

        else {

            /*
             * Primero quitamos del producto anterior
             * el efecto de la compra original.
             */

            revertirCompraInventario(
                    productoAnterior,
                    cantidadAnterior,
                    costoTotalAnterior
            );


            /*
             * Después aplicamos la compra corregida
             * al nuevo producto.
             */

            aplicarEntradaInventario(
                    productoNuevo,
                    cantidadNueva,
                    costoTotalNuevo
            );


            productoRepository.save(
                    productoAnterior
            );


            productoRepository.save(
                    productoNuevo
            );
        }


        // =================================================
        // ACTUALIZAR HISTORIAL
        // =================================================

        compra.setIdProducto(
                productoNuevo.getId()
        );


        compra.setIdProveedor(
                resolverProveedor(
                        request,
                        productoNuevo
                )
        );


        compra.setCantidad(
                cantidadNueva
        );


        compra.setCostoUnitario(
                costoUnitarioNuevo
        );


        compra.setCostoTotal(
                costoTotalNuevo
        );


        compra.setNumeroDocumento(
                normalizarTexto(
                        request.getNumeroDocumento()
                )
        );


        compra.setObservacion(
                normalizarTexto(
                        request.getObservacion()
                )
        );


        compra.setFormaPago(
                request.getFormaPago()
        );


        compra.setIdOrden(
                request.getIdOrden()
        );


        // =================================================
        // REEMPLAZAR COMPROBANTE
        // =================================================

        MultipartFile comprobanteNuevo =
                request.getComprobante();


        if (
                comprobanteNuevo != null
                        &&
                        !comprobanteNuevo.isEmpty()
        ) {

            reemplazarComprobante(
                    compra,
                    comprobanteNuevo
            );
        }


        /*
         * No modificamos fecha ni idUsuario.
         * Se conserva quién y cuándo creó originalmente
         * la compra.
         */

        return compraProductoRepository.save(
                compra
        );
    }


    // =====================================================
    // AJUSTAR MISMO PRODUCTO
    // =====================================================

    private void ajustarMismoProducto(
            Producto producto,
            BigDecimal cantidadAnterior,
            BigDecimal costoAnterior,
            BigDecimal cantidadNueva,
            BigDecimal costoNuevo
    ) {

        BigDecimal stockActual =
                valorSeguro(
                        producto.getCantidad()
                );


        BigDecimal costoPromedioActual =
                valorSeguro(
                        producto.getCostoPromedio()
                );


        /*
         * Ejemplo:
         *
         * compra vieja = 10
         * compra nueva = 7
         *
         * delta = -3
         */

        BigDecimal deltaCantidad =
                cantidadNueva.subtract(
                        cantidadAnterior
                );


        BigDecimal nuevoStock =
                stockActual.add(
                        deltaCantidad
                );


        if (
                nuevoStock.compareTo(
                        BigDecimal.ZERO
                ) < 0
        ) {

            throw new IllegalArgumentException(
                    "No se puede reducir esta compra porque el stock actual no es suficiente"
            );
        }


        // Valor actual del inventario

        BigDecimal valorInventarioActual =
                stockActual.multiply(
                        costoPromedioActual
                );


        /*
         * Quitamos el valor económico de la compra
         * original y colocamos el de la corregida.
         */

        BigDecimal nuevoValorInventario =
                valorInventarioActual
                        .subtract(
                                costoAnterior
                        )
                        .add(
                                costoNuevo
                        );


        if (
                nuevoValorInventario.compareTo(
                        BigDecimal.ZERO
                ) < 0
        ) {

            /*
             * Evitamos terminar con inventario
             * económicamente negativo.
             */

            nuevoValorInventario =
                    BigDecimal.ZERO;
        }


        producto.setCantidad(
                nuevoStock
                        .setScale(
                                2,
                                RoundingMode.HALF_UP
                        )
        );


        producto.setCostoPromedio(
                calcularPromedio(
                        nuevoValorInventario,
                        nuevoStock
                )
        );
    }


    // =====================================================
    // ENTRADA DE INVENTARIO
    // =====================================================

    private void aplicarEntradaInventario(
            Producto producto,
            BigDecimal cantidad,
            BigDecimal costoTotal
    ) {

        BigDecimal stockActual =
                valorSeguro(
                        producto.getCantidad()
                );


        BigDecimal costoPromedioActual =
                valorSeguro(
                        producto.getCostoPromedio()
                );


        BigDecimal valorInventarioActual =
                stockActual.multiply(
                        costoPromedioActual
                );


        BigDecimal nuevoStock =
                stockActual.add(
                        cantidad
                );


        BigDecimal nuevoValorInventario =
                valorInventarioActual.add(
                        costoTotal
                );


        producto.setCantidad(
                nuevoStock
                        .setScale(
                                2,
                                RoundingMode.HALF_UP
                        )
        );


        producto.setCostoPromedio(
                calcularPromedio(
                        nuevoValorInventario,
                        nuevoStock
                )
        );
    }


    // =====================================================
    // REVERTIR COMPRA DEL PRODUCTO ANTERIOR
    // =====================================================

    private void revertirCompraInventario(
            Producto producto,
            BigDecimal cantidadCompra,
            BigDecimal costoTotalCompra
    ) {

        BigDecimal stockActual =
                valorSeguro(
                        producto.getCantidad()
                );


        if (
                stockActual.compareTo(
                        cantidadCompra
                ) < 0
        ) {

            throw new IllegalArgumentException(
                    "No se puede cambiar el producto de esta compra porque parte del stock adquirido ya fue consumido"
            );
        }


        BigDecimal costoPromedioActual =
                valorSeguro(
                        producto.getCostoPromedio()
                );


        BigDecimal valorActual =
                stockActual.multiply(
                        costoPromedioActual
                );


        BigDecimal nuevoStock =
                stockActual.subtract(
                        cantidadCompra
                );


        BigDecimal nuevoValor =
                valorActual.subtract(
                        costoTotalCompra
                );


        if (
                nuevoValor.compareTo(
                        BigDecimal.ZERO
                ) < 0
        ) {

            nuevoValor =
                    BigDecimal.ZERO;
        }


        producto.setCantidad(
                nuevoStock
                        .setScale(
                                2,
                                RoundingMode.HALF_UP
                        )
        );


        producto.setCostoPromedio(
                calcularPromedio(
                        nuevoValor,
                        nuevoStock
                )
        );
    }


    // =====================================================
    // COSTO PROMEDIO
    // =====================================================

    private BigDecimal calcularPromedio(
            BigDecimal valorInventario,
            BigDecimal stock
    ) {

        if (
                stock == null
                        ||
                        stock.compareTo(
                                BigDecimal.ZERO
                        ) <= 0
        ) {

            return BigDecimal.ZERO
                    .setScale(
                            4,
                            RoundingMode.HALF_UP
                    );
        }


        return valorInventario
                .divide(
                        stock,
                        4,
                        RoundingMode.HALF_UP
                );
    }


    // =====================================================
    // COSTO TOTAL
    // =====================================================

    private BigDecimal calcularCostoTotal(
            BigDecimal cantidad,
            BigDecimal costoUnitario
    ) {

        return cantidad
                .multiply(
                        costoUnitario
                )
                .setScale(
                        2,
                        RoundingMode.HALF_UP
                );
    }


    // =====================================================
    // PRODUCTO
    // =====================================================

    private Producto obtenerProducto(
            Integer idProducto
    ) {

        if (
                idProducto == null
        ) {

            throw new IllegalArgumentException(
                    "Debe seleccionar un producto"
            );
        }


        return productoRepository
                .findById(
                        idProducto
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Producto no encontrado"
                        )
                );
    }


    // =====================================================
    // USUARIO
    // =====================================================

    private Usuario obtenerUsuario(
            String correo
    ) {

        if (
                correo == null
                        ||
                        correo.isBlank()
        ) {

            throw new IllegalArgumentException(
                    "Usuario autenticado no válido"
            );
        }


        Usuario usuario =
                usuarioRepository
                        .findByCorreo(
                                correo
                        );


        if (
                usuario == null
        ) {

            throw new IllegalArgumentException(
                    "Usuario autenticado no encontrado"
            );
        }


        return usuario;
    }


    // =====================================================
    // PROVEEDOR
    // =====================================================

    private Integer resolverProveedor(
            CompraProductoRequest request,
            Producto producto
    ) {

        return request.getIdProveedor() != null
                ? request.getIdProveedor()
                : producto.getIdProveedor();
    }


    // =====================================================
    // VALIDACIONES
    // =====================================================

    private void validarRequest(
            CompraProductoRequest request
    ) {

        if (
                request == null
        ) {

            throw new IllegalArgumentException(
                    "Los datos de la compra son obligatorios"
            );
        }


        if (
                request.getIdProducto() == null
        ) {

            throw new IllegalArgumentException(
                    "Debe seleccionar un producto"
            );
        }


        if (
                request.getCantidad() == null
                        ||
                        request.getCantidad()
                                .compareTo(
                                        BigDecimal.ZERO
                                ) <= 0
        ) {

            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor a cero"
            );
        }


        if (
                request.getCostoUnitario() == null
                        ||
                        request.getCostoUnitario()
                                .compareTo(
                                        BigDecimal.ZERO
                                ) <= 0
        ) {

            throw new IllegalArgumentException(
                    "El costo unitario debe ser mayor a cero"
            );
        }
    }


    // =====================================================
    // COMPROBANTE NUEVO
    // =====================================================

    private void guardarComprobanteNuevo(
            CompraProducto compra,
            MultipartFile comprobante
    ) {

        if (
                comprobante == null
                        ||
                        comprobante.isEmpty()
        ) {

            return;
        }


        validarComprobante(
                comprobante
        );


        String key =
                storageService.store(
                        "compras-productos",
                        comprobante
                );


        compra.setComprobanteStorageKey(
                key
        );


        compra.setComprobanteNombre(
                comprobante.getOriginalFilename()
        );


        compra.setComprobanteMimeType(
                comprobante.getContentType()
        );
    }


    // =====================================================
    // REEMPLAZAR COMPROBANTE
    // =====================================================

    private void reemplazarComprobante(
            CompraProducto compra,
            MultipartFile nuevoComprobante
    ) {

        validarComprobante(
                nuevoComprobante
        );


        String keyAnterior =
                compra.getComprobanteStorageKey();


        String nuevaKey =
                storageService.store(
                        "compras-productos",
                        nuevoComprobante
                );


        compra.setComprobanteStorageKey(
                nuevaKey
        );


        compra.setComprobanteNombre(
                nuevoComprobante.getOriginalFilename()
        );


        compra.setComprobanteMimeType(
                nuevoComprobante.getContentType()
        );


        /*
         * Solo después de haber guardado el nuevo
         * intentamos eliminar el archivo anterior.
         */

        if (
                keyAnterior != null
                        &&
                        !keyAnterior.isBlank()
        ) {

            try {

                storageService.delete(
                        keyAnterior
                );

            } catch (Exception e) {

                System.err.println(
                        "No se pudo eliminar el comprobante anterior: "
                                +
                                e.getMessage()
                );
            }
        }
    }


    // =====================================================
    // VALIDAR COMPROBANTE
    // =====================================================

    private void validarComprobante(
            MultipartFile comprobante
    ) {

        long maxSize =
                10L
                        *
                        1024L
                        *
                        1024L;


        if (
                comprobante.getSize()
                        >
                        maxSize
        ) {

            throw new IllegalArgumentException(
                    "El comprobante no puede superar los 10 MB"
            );
        }


        String mime =
                comprobante.getContentType();


        boolean permitido =
                "application/pdf"
                        .equalsIgnoreCase(mime)
                        ||
                        "image/jpeg"
                                .equalsIgnoreCase(mime)
                        ||
                        "image/png"
                                .equalsIgnoreCase(mime)
                        ||
                        "image/webp"
                                .equalsIgnoreCase(mime);


        if (
                !permitido
        ) {

            throw new IllegalArgumentException(
                    "El comprobante debe ser PDF, JPG, PNG o WEBP"
            );
        }
    }


    // =====================================================
    // VALOR SEGURO
    // =====================================================

    private BigDecimal valorSeguro(
            BigDecimal valor
    ) {

        return valor != null
                ? valor
                : BigDecimal.ZERO;
    }


    // =====================================================
    // NORMALIZAR TEXTO
    // =====================================================

    private String normalizarTexto(
            String valor
    ) {

        if (
                valor == null
        ) {

            return null;
        }


        String resultado =
                valor.trim();


        return resultado.isEmpty()
                ? null
                : resultado;
    }
}
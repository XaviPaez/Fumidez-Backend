package com.fumidez.gastos.service;
import com.fumidez.gastos.dto.GastoFormRequest;
import com.fumidez.storage.StorageService;
import org.springframework.web.multipart.MultipartFile;
import com.fumidez.Usuarios.db.Usuario;
import com.fumidez.Usuarios.repository.UsuarioRepository;
import com.fumidez.gastos.db.Gasto;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import com.fumidez.gastos.dto.GastoRequest;
import com.fumidez.gastos.repository.GastoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.fumidez.gastos.dto.GastoResumenDto;
import com.fumidez.gastos.repository.CompraProductoRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class GastoService {

    private final GastoRepository gastoRepository;
    private final UsuarioRepository usuarioRepository;
    private final CompraProductoRepository compraProductoRepository;
    private final StorageService storageService;

    @Transactional
    public Gasto actualizarGasto(
            Integer id,
            GastoFormRequest request,
            String correoUsuario
    ) {

        Gasto gasto =
                gastoRepository
                        .findById(id)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Gasto no encontrado"
                                )
                        );


        if (
                request.getMonto() == null
                        ||
                        request.getMonto()
                                .compareTo(BigDecimal.ZERO) <= 0
        ) {

            throw new IllegalArgumentException(
                    "El monto del gasto debe ser mayor a cero"
            );
        }


        if (
                request.getCategoria() == null
        ) {

            throw new IllegalArgumentException(
                    "La categoría del gasto es obligatoria"
            );
        }


        Usuario usuario =
                usuarioRepository
                        .findByCorreo(
                                correoUsuario
                        );


        if (
                usuario == null
        ) {

            throw new IllegalArgumentException(
                    "Usuario no encontrado"
            );
        }


        gasto.setMonto(
                request.getMonto()
        );


        gasto.setCategoria(
                request.getCategoria()
        );


        gasto.setDescripcion(
                request.getDescripcion()
        );


        gasto.setFormaPago(
                request.getFormaPago()
        );


        gasto.setIdOrden(
                request.getIdOrden()
        );


        gasto.setOperativo(
                Boolean.TRUE.equals(
                        request.getOperativo()
                )
        );


        MultipartFile comprobante =
                request.getComprobante();


        if (
                comprobante != null
                        &&
                        !comprobante.isEmpty()
        ) {

            // Eliminar archivo anterior
            if (
                    gasto.getComprobanteStorageKey() != null
                            &&
                            !gasto.getComprobanteStorageKey().isBlank()
            ) {

                storageService.delete(
                        gasto.getComprobanteStorageKey()
                );
            }


            String key =
                    storageService.store(
                            "gastos",
                            comprobante
                    );


            gasto.setComprobanteStorageKey(
                    key
            );


            gasto.setComprobanteNombre(
                    comprobante.getOriginalFilename()
            );


            gasto.setComprobanteMimeType(
                    comprobante.getContentType()
            );
        }


        return gastoRepository.save(
                gasto
        );
    }
    public Gasto registrarGastoConComprobante(
            GastoFormRequest request,
            String correoUsuario
    ) {

        if (request.getMonto() == null) {
            throw new IllegalArgumentException(
                    "El monto del gasto es obligatorio"
            );
        }

        if (
                request.getMonto()
                        .compareTo(BigDecimal.ZERO) <= 0
        ) {
            throw new IllegalArgumentException(
                    "El monto del gasto debe ser mayor a cero"
            );
        }

        if (request.getCategoria() == null) {
            throw new IllegalArgumentException(
                    "La categoría del gasto es obligatoria"
            );
        }

        Usuario usuario =
                usuarioRepository.findByCorreo(
                        correoUsuario
                );

        if (usuario == null) {
            throw new IllegalArgumentException(
                    "Usuario no encontrado"
            );
        }

        Gasto gasto =
                new Gasto();

        gasto.setFecha(
                LocalDateTime.now()
        );

        gasto.setMonto(
                request.getMonto()
        );

        gasto.setCategoria(
                request.getCategoria()
        );

        gasto.setDescripcion(
                request.getDescripcion()
        );

        gasto.setFormaPago(
                request.getFormaPago()
        );

        gasto.setIdOrden(
                request.getIdOrden()
        );

        gasto.setIdUsuario(
                usuario.getId()
        );

        gasto.setOperativo(
                Boolean.TRUE.equals(
                        request.getOperativo()
                )
        );


        // =========================================
        // COMPROBANTE
        // =========================================

        MultipartFile comprobante =
                request.getComprobante();


        if (
                comprobante != null
                        &&
                        !comprobante.isEmpty()
        ) {

            String key =
                    storageService.store(
                            "gastos",
                            comprobante
                    );


            gasto.setComprobanteStorageKey(
                    key
            );

            gasto.setComprobanteNombre(
                    comprobante.getOriginalFilename()
            );

            gasto.setComprobanteMimeType(
                    comprobante.getContentType()
            );
        }


        return gastoRepository.save(
                gasto
        );
    }
    public Gasto registrarGasto(
            GastoRequest request,
            String correoUsuario
    ) {

        // ==========================================
        // VALIDACIONES
        // ==========================================

        if (request.getMonto() == null) {
            throw new IllegalArgumentException(
                    "El monto del gasto es obligatorio"
            );
        }

        if (request.getMonto().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "El monto del gasto debe ser mayor a cero"
            );
        }

        if (request.getCategoria() == null) {
            throw new IllegalArgumentException(
                    "La categoría del gasto es obligatoria"
            );
        }

        // ==========================================
        // USUARIO AUTENTICADO
        // ==========================================

        Usuario usuario =
                usuarioRepository.findByCorreo(correoUsuario);

        if (usuario == null) {
            throw new IllegalArgumentException(
                    "Usuario no encontrado"
            );
        }

        // ==========================================
        // CREAR GASTO
        // ==========================================

        Gasto gasto = new Gasto();

        gasto.setFecha(LocalDateTime.now());

        gasto.setMonto(request.getMonto());

        gasto.setCategoria(request.getCategoria());

        gasto.setDescripcion(
                request.getDescripcion()
        );

        gasto.setFormaPago(
                request.getFormaPago()
        );

        gasto.setIdOrden(
                request.getIdOrden()
        );

        gasto.setIdUsuario(
                usuario.getId()
        );

        gasto.setOperativo(
                Boolean.TRUE.equals(
                        request.getOperativo()
                )
        );

        return gastoRepository.save(gasto);
    }
    public GastoResumenDto obtenerResumenMensual(
            Integer anio,
            Integer mes
    ) {

        // =========================================
        // VALIDAR FECHA
        // =========================================

        if (anio == null || mes == null) {
            throw new IllegalArgumentException(
                    "El año y el mes son obligatorios"
            );
        }

        if (mes < 1 || mes > 12) {
            throw new IllegalArgumentException(
                    "El mes debe estar entre 1 y 12"
            );
        }


        // =========================================
        // RANGO DEL MES
        // =========================================

        LocalDate primerDia =
                LocalDate.of(
                        anio,
                        mes,
                        1
                );

        LocalDate ultimoDia =
                primerDia.withDayOfMonth(
                        primerDia.lengthOfMonth()
                );

        LocalDateTime desde =
                primerDia.atStartOfDay();

        LocalDateTime hasta =
                ultimoDia.atTime(
                        LocalTime.MAX
                );


        // =========================================
        // GASTOS MANUALES
        // =========================================

        List<Gasto> gastos =
                gastoRepository
                        .findByFechaBetweenOrderByFechaDesc(
                                desde,
                                hasta
                        );


        BigDecimal totalGastosManuales =
                gastos.stream()
                        .map(Gasto::getMonto)
                        .filter(monto -> monto != null)
                        .reduce(
                                BigDecimal.ZERO,
                                BigDecimal::add
                        );


        // =========================================
        // COMPRAS DE PRODUCTOS
        // =========================================

        var compras =
                compraProductoRepository
                        .findByFechaBetweenOrderByFechaDesc(
                                desde,
                                hasta
                        );


        BigDecimal totalComprasProductos =
                compras.stream()
                        .map(compra -> compra.getCostoTotal())
                        .filter(total -> total != null)
                        .reduce(
                                BigDecimal.ZERO,
                                BigDecimal::add
                        );


        // =========================================
        // SALIDA TOTAL DE CAJA
        // =========================================

        BigDecimal totalSalidaCaja =
                totalGastosManuales
                        .add(
                                totalComprasProductos
                        );


        // =========================================
        // GASTOS POR CATEGORÍA
        // =========================================

        Map<String, BigDecimal> gastosPorCategoria =
                new LinkedHashMap<>();


        for (Gasto gasto : gastos) {

            if (gasto.getCategoria() == null) {
                continue;
            }


            String categoria =
                    gasto.getCategoria().name();


            BigDecimal monto =
                    gasto.getMonto() != null
                            ? gasto.getMonto()
                            : BigDecimal.ZERO;


            gastosPorCategoria.merge(
                    categoria,
                    monto,
                    BigDecimal::add
            );
        }


        // =========================================
        // RESPUESTA
        // =========================================

        return GastoResumenDto.builder()
                .anio(anio)
                .mes(mes)
                .totalGastosManuales(
                        totalGastosManuales
                )
                .totalComprasProductos(
                        totalComprasProductos
                )
                .totalSalidaCaja(
                        totalSalidaCaja
                )
                .cantidadGastosManuales(
                        gastos.size()
                )
                .cantidadComprasProductos(
                        compras.size()
                )
                .gastosPorCategoria(
                        gastosPorCategoria
                )
                .build();
    }

}
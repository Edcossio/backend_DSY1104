package com.figuras.pos.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.figuras.pos.dto.request.CobroRequest;
import com.figuras.pos.dto.request.ItemVentaRequest;
import com.figuras.pos.dto.request.PagoRequest;
import com.figuras.pos.dto.response.BoletaResponse;
import com.figuras.pos.dto.response.VentaResponse;
import com.figuras.pos.entity.DetalleVenta;
import com.figuras.pos.entity.Pago;
import com.figuras.pos.entity.Producto;
import com.figuras.pos.entity.Turno;
import com.figuras.pos.entity.Venta;
import com.figuras.pos.entity.enums.EstadoVenta;
import com.figuras.pos.entity.enums.MetodoPago;
import com.figuras.pos.exception.BusinessException;
import com.figuras.pos.exception.ResourceNotFoundException;
import com.figuras.pos.mapper.VentaMapper;
import com.figuras.pos.repository.TurnoRepository;
import com.figuras.pos.repository.VentaRepository;
import com.figuras.pos.service.ProductoService;
import com.figuras.pos.service.UsuarioService;
import com.figuras.pos.service.VentaService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class VentaServiceImpl implements VentaService {

    private final VentaRepository ventaRepository;
    private final TurnoRepository turnoRepository;
    private final ProductoService productoService;
    private final UsuarioService usuarioService;
    private final VentaMapper ventaMapper;

    @Override
    public VentaResponse procesarVenta(CobroRequest request, String cajeroCorreo, String cajeroNombre, Long turnoId) {
        Turno turno = turnoRepository.findById(turnoId)
                .orElseThrow(() -> new ResourceNotFoundException("Turno no encontrado: " + turnoId));

        if (!turno.getEstado().name().equals("ABIERTO")) {
            throw new BusinessException("El turno no está abierto");
        }

        // Validar que el total coincida con la suma de items
        BigDecimal subtotalCalculado = request.getItems().stream()
                .map(item -> item.getPrecioUnitario().multiply(BigDecimal.valueOf(item.getCantidad())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal descuentoMonto = subtotalCalculado
                .multiply(BigDecimal
                        .valueOf(request.getDescuentoPorcentaje() != null ? request.getDescuentoPorcentaje() : 0))
                .divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_UP);

        BigDecimal totalEsperado = subtotalCalculado.subtract(descuentoMonto);

        // Redondear a entero para CLP (sin centavos)
        totalEsperado = totalEsperado.setScale(0, BigDecimal.ROUND_HALF_UP);
        BigDecimal totalVentaRedondeado = request.getTotalVenta().setScale(0, BigDecimal.ROUND_HALF_UP);

        if (totalEsperado.compareTo(totalVentaRedondeado) != 0) {
            throw new BusinessException("El total de la venta (" + totalVentaRedondeado
                    + ") no coincide con la suma de items (" + totalEsperado + ")");
        }

        // Validar que el total de pagos cubra el total
        BigDecimal totalPagos = request.getPagos().stream()
                .map(PagoRequest::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalPagos.compareTo(request.getTotalVenta()) < 0) {
            throw new BusinessException("El total de pagos (" + totalPagos + ") es menor al total de la venta ("
                    + request.getTotalVenta() + ")");
        }

        // Validar y descontar stock ANTES de crear la venta (transaccional)
        for (ItemVentaRequest itemReq : request.getItems()) {
            productoService.descontarStock(itemReq.getProductoId(), itemReq.getCantidad());
        }

        // Crear venta con items
        Venta venta = Venta.builder()
                .folio("BOL-" + System.currentTimeMillis())
                .turno(turno)
                .cajeroCorreo(cajeroCorreo)
                .cajeroNombre(cajeroNombre)
                .fechaHora(LocalDateTime.now())
                .subtotal(subtotalCalculado)
                .descuento(descuentoMonto)
                .total(request.getTotalVenta())
                .estado(EstadoVenta.EMITIDA)
                .build();

        // Crear DetalleVenta para cada item
        List<DetalleVenta> detalles = request.getItems().stream()
                .map(itemReq -> {
                    Producto producto = productoService.obtenerEntidadPorId(itemReq.getProductoId());
                    return DetalleVenta.builder()
                            .venta(venta)
                            .productoId(itemReq.getProductoId())
                            .productoNombre(producto.getNombre())
                            .precioUnitario(itemReq.getPrecioUnitario())
                            .cantidad(itemReq.getCantidad())
                            .subtotal(itemReq.getPrecioUnitario().multiply(BigDecimal.valueOf(itemReq.getCantidad())))
                            .stockMomentoVenta(producto.getStock() + itemReq.getCantidad())
                            .build();
                })
                .toList();
        venta.setItems(detalles);

        // Procesar pagos
        List<Pago> pagos = request.getPagos().stream()
                .map(p -> Pago.builder()
                        .venta(venta)
                        .metodo(p.getMetodo())
                        .monto(p.getMonto())
                        .build())
                .toList();
        venta.setPagos(pagos);

        // Calcular vuelto (solo efectivo)
        BigDecimal efectivoRecibido = pagos.stream()
                .filter(p -> p.getMetodo() == MetodoPago.EFECTIVO)
                .map(Pago::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal montoParaEfectivo = request.getTotalVenta()
                .subtract(pagos.stream()
                        .filter(p -> p.getMetodo() != MetodoPago.EFECTIVO)
                        .map(Pago::getMonto)
                        .reduce(BigDecimal.ZERO, BigDecimal::add));

        BigDecimal vuelto = efectivoRecibido.subtract(montoParaEfectivo);
        if (vuelto.compareTo(BigDecimal.ZERO) < 0)
            vuelto = BigDecimal.ZERO;
        venta.setVuelto(vuelto);

        Venta guardada = ventaRepository.save(venta);
        log.info("Venta procesada: {} - Total: {} - Items: {}", guardada.getFolio(), guardada.getTotal(),
                detalles.size());

        return ventaMapper.toResponse(guardada);
    }

    @Override
    public VentaResponse anularVenta(String folio, String adminCorreo, String motivo) {
        Venta venta = obtenerEntidadPorFolio(folio);

        if (venta.getEstado() == EstadoVenta.ANULADA) {
            throw new BusinessException("La venta ya está anulada");
        }

        // Reponer stock
        for (DetalleVenta item : venta.getItems()) {
            productoService.reponerStock(item.getProductoId(), item.getCantidad());
        }

        venta.setEstado(EstadoVenta.ANULADA);
        venta.setAutorizadoPorAdminCorreo(adminCorreo);
        venta.setFechaAnulacion(LocalDateTime.now());
        venta.setMotivoAnulacion(motivo);

        Venta guardada = ventaRepository.save(venta);
        log.warn("Venta anulada: {} por {} - Motivo: {}", folio, adminCorreo, motivo);

        return ventaMapper.toResponse(guardada);
    }

    @Override
    @Transactional(readOnly = true)
    public VentaResponse reimprimirBoleta(String folio) {
        Venta venta = obtenerEntidadPorFolio(folio);
        return ventaMapper.toResponse(venta);
    }

    @Override
    @Transactional(readOnly = true)
    public BoletaResponse obtenerBoletaParaImprimir(String folio) {
        Venta venta = obtenerEntidadPorFolio(folio);
        return ventaMapper.toBoletaResponse(venta);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VentaResponse> listarVentasPorTurno(Long turnoId) {
        return ventaRepository.findByTurnoIdAndEstado(turnoId, EstadoVenta.EMITIDA).stream()
                .map(ventaMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<VentaResponse> listarVentasAnuladasPorTurno(Long turnoId) {
        return ventaRepository.findByTurnoIdAndEstado(turnoId, EstadoVenta.ANULADA).stream()
                .map(ventaMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Venta obtenerEntidadPorFolio(String folio) {
        return ventaRepository.findByFolio(folio)
                .orElseThrow(() -> new ResourceNotFoundException("Venta no encontrada: " + folio));
    }

    // 🔒 Validar clave de supervisor (debe ser un ADMINISTRADOR)
    @Override
    @Transactional(readOnly = true)
    public boolean validarClaveSupervisor(String passwordPlano) {
        return usuarioService.validarClaveSupervisor(passwordPlano);
    }

    // 🔒 Obtener correo del supervisor para auditoría
    @Override
    @Transactional(readOnly = true)
    public String obtenerCorreoSupervisor(String passwordPlano) {
        return usuarioService.obtenerCorreoSupervisor(passwordPlano);
    }

    // 💰 Calcular efectivo esperado en caja para arqueo correcto
    // Suma pagos EFECTIVO de ventas EMITIDA - vueltos entregados
    @Override
    @Transactional(readOnly = true)
    public BigDecimal calcularEfectivoEsperadoTurno(Long turnoId) {
        List<Venta> ventasEmitidas = ventaRepository.findByTurnoIdAndEstado(turnoId, EstadoVenta.EMITIDA);

        BigDecimal totalEfectivoRecibido = ventasEmitidas.stream()
                .flatMap(v -> v.getPagos().stream())
                .filter(p -> p.getMetodo() == MetodoPago.EFECTIVO)
                .map(Pago::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalVueltos = ventasEmitidas.stream()
                .map(Venta::getVuelto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Efectivo neto en caja = efectivo recibido - vueltos entregados
        BigDecimal efectivoNeto = totalEfectivoRecibido.subtract(totalVueltos);
        return efectivoNeto.max(BigDecimal.ZERO);
    }
}
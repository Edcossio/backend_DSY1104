package com.figuras.pos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.figuras.pos.dto.request.CobroRequest;
import com.figuras.pos.dto.request.ItemVentaRequest;
import com.figuras.pos.dto.request.PagoRequest;
import com.figuras.pos.dto.response.VentaResponse;
import com.figuras.pos.entity.DetalleVenta;
import com.figuras.pos.entity.Producto;
import com.figuras.pos.entity.Turno;
import com.figuras.pos.entity.Venta;
import com.figuras.pos.entity.enums.EstadoTurno;
import com.figuras.pos.entity.enums.EstadoVenta;
import com.figuras.pos.entity.enums.MetodoPago;
import com.figuras.pos.exception.BusinessException;
import com.figuras.pos.mapper.VentaMapper;
import com.figuras.pos.repository.TurnoRepository;
import com.figuras.pos.repository.VentaRepository;
import com.figuras.pos.service.impl.VentaServiceImpl;

@ExtendWith(MockitoExtension.class)
class VentaServiceTest {

    @Mock
    private VentaRepository ventaRepository;
    @Mock
    private TurnoRepository turnoRepository;
    @Mock
    private ProductoService productoService;
    @Mock
    private VentaMapper ventaMapper;
    @InjectMocks
    private VentaServiceImpl ventaService; // ← Usar la impl

    private Turno turno;
    private Producto producto;

    @BeforeEach
    void setUp() {
        turno = Turno.builder()
                .id(1L)
                .codigoTurno("TRN-123")
                .estado(EstadoTurno.ABIERTO)
                .build();

        producto = Producto.builder()
                .id("FIG-001")
                .nombre("Test Product")
                .precio(new BigDecimal("10000"))
                .stock(10)
                .build();
    }

    @Test
    @DisplayName("Debe procesar venta con items y pagos mixtos")
    void procesarVenta_exitoso() {
        CobroRequest request = CobroRequest.builder()
                .totalVenta(new BigDecimal("25000"))
                .descuentoPorcentaje(0)
                .items(List.of(
                        ItemVentaRequest.builder().productoId("FIG-001").cantidad(2)
                                .precioUnitario(new BigDecimal("10000")).build(),
                        ItemVentaRequest.builder().productoId("FIG-002").cantidad(1)
                                .precioUnitario(new BigDecimal("5000")).build()))
                .pagos(List.of(
                        PagoRequest.builder().metodo(MetodoPago.EFECTIVO).monto(new BigDecimal("30000")).build()))
                .build();

        when(turnoRepository.findById(1L)).thenReturn(Optional.of(turno));
        when(productoService.obtenerEntidadPorId("FIG-001")).thenReturn(producto);
        when(productoService.obtenerEntidadPorId("FIG-002")).thenReturn(
                Producto.builder().id("FIG-002").nombre("Prod 2").precio(new BigDecimal("5000")).stock(5).build());
        when(ventaRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(ventaMapper.toResponse(any())).thenReturn(
                VentaResponse.builder().folio("BOL-123").total(new BigDecimal("25000")).estado(EstadoVenta.EMITIDA)
                        .build());

        VentaResponse response = ventaService.procesarVenta(request, "jose@shinobi7.cl", "Jose", 1L);

        assertThat(response).isNotNull();
        assertThat(response.getEstado()).isEqualTo(EstadoVenta.EMITIDA);
        verify(productoService, times(2)).descontarStock(anyString(), anyInt());
        verify(ventaRepository).save(any());
    }

    @Test
    @DisplayName("Debe fallar si total no coincide con items")
    void procesarVenta_fallaTotalIncoherente() {
        CobroRequest request = CobroRequest.builder()
                .totalVenta(new BigDecimal("10000"))
                .items(List.of(ItemVentaRequest.builder().productoId("FIG-001").cantidad(2)
                        .precioUnitario(new BigDecimal("10000")).build()))
                .pagos(List
                        .of(PagoRequest.builder().metodo(MetodoPago.EFECTIVO).monto(new BigDecimal("20000")).build()))
                .build();

        when(turnoRepository.findById(1L)).thenReturn(Optional.of(turno));

        assertThatThrownBy(() -> ventaService.procesarVenta(request, "jose@shinobi7.cl", "Jose", 1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("no coincide");
    }

    @Test
    @DisplayName("Debe fallar si pagos no cubren total")
    void procesarVenta_fallaPagosInsuficientes() {
        CobroRequest request = CobroRequest.builder()
                .totalVenta(new BigDecimal("20000"))
                .items(List.of(ItemVentaRequest.builder().productoId("FIG-001").cantidad(2)
                        .precioUnitario(new BigDecimal("10000")).build()))
                .pagos(List
                        .of(PagoRequest.builder().metodo(MetodoPago.EFECTIVO).monto(new BigDecimal("15000")).build()))
                .build();

        when(turnoRepository.findById(1L)).thenReturn(Optional.of(turno));

        assertThatThrownBy(() -> ventaService.procesarVenta(request, "jose@shinobi7.cl", "Jose", 1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("menor al total");
    }

    @Test
    @DisplayName("Debe fallar si turno no está abierto")
    void procesarVenta_fallaTurnoCerrado() {
        turno.setEstado(EstadoTurno.CERRADO);
        CobroRequest request = CobroRequest.builder()
                .totalVenta(new BigDecimal("20000"))
                .items(List.of(ItemVentaRequest.builder().productoId("FIG-001").cantidad(2)
                        .precioUnitario(new BigDecimal("10000")).build()))
                .pagos(List
                        .of(PagoRequest.builder().metodo(MetodoPago.EFECTIVO).monto(new BigDecimal("20000")).build()))
                .build();

        when(turnoRepository.findById(1L)).thenReturn(Optional.of(turno));

        assertThatThrownBy(() -> ventaService.procesarVenta(request, "jose@shinobi7.cl", "Jose", 1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("no está abierto");
    }

    @Test
    @DisplayName("Debe anular venta y reponer stock")
    void anularVenta_exitoso() {
        Venta venta = Venta.builder()
                .folio("BOL-123")
                .estado(EstadoVenta.EMITIDA)
                .items(List.of(DetalleVenta.builder().productoId("FIG-001").cantidad(2).build()))
                .build();

        when(ventaRepository.findByFolio("BOL-123")).thenReturn(Optional.of(venta));
        when(ventaRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(ventaMapper.toResponse(any())).thenReturn(
                VentaResponse.builder().folio("BOL-123").estado(EstadoVenta.ANULADA).build());

        VentaResponse response = ventaService.anularVenta("BOL-123", "admin@sistema.cl", "Error");

        assertThat(response.getEstado()).isEqualTo(EstadoVenta.ANULADA);
        verify(productoService).reponerStock("FIG-001", 2);
    }
}
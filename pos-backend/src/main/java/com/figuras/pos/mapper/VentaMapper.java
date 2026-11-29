package com.figuras.pos.mapper;

import com.figuras.pos.dto.response.DetalleVentaResponse;
import com.figuras.pos.dto.response.PagoResponse;
import com.figuras.pos.dto.response.VentaResponse;
import com.figuras.pos.dto.response.BoletaResponse;
import com.figuras.pos.entity.Venta;
import com.figuras.pos.entity.DetalleVenta;
import com.figuras.pos.entity.Pago;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class VentaMapper {

    public VentaResponse toResponse(Venta entity) {
        List<DetalleVentaResponse> items = entity.getItems().stream()
                .map(this::toDetalleResponse)
                .toList();

        List<PagoResponse> pagos = entity.getPagos().stream()
                .map(this::toPagoResponse)
                .toList();

        BigDecimal efectivoRecibido = pagos.stream()
                .filter(p -> p.getMetodo().name().equals("EFECTIVO"))
                .map(PagoResponse::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return VentaResponse.builder()
                .id(entity.getId())
                .folio(entity.getFolio())
                .turnoId(entity.getTurno().getId())
                .cajeroCorreo(entity.getCajeroCorreo())
                .cajeroNombre(entity.getCajeroNombre())
                .fechaHora(entity.getFechaHora())
                .items(items)
                .pagos(pagos)
                .subtotal(entity.getSubtotal())
                .descuento(entity.getDescuento())
                .total(entity.getTotal())
                .vuelto(entity.getVuelto())
                .montoIva(entity.getMontoIva())
                .estado(entity.getEstado())
                .autorizadoPorAdminCorreo(entity.getAutorizadoPorAdminCorreo())
                .fechaAnulacion(entity.getFechaAnulacion())
                .motivoAnulacion(entity.getMotivoAnulacion())
                .build();
    }

    public BoletaResponse toBoletaResponse(Venta entity) {
        List<DetalleVentaResponse> items = entity.getItems().stream()
                .map(this::toDetalleResponse)
                .toList();

        List<PagoResponse> pagos = entity.getPagos().stream()
                .map(this::toPagoResponse)
                .toList();

        BigDecimal efectivoRecibido = pagos.stream()
                .filter(p -> p.getMetodo().name().equals("EFECTIVO"))
                .map(PagoResponse::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return BoletaResponse.builder()
                .folio(entity.getFolio())
                .turnoId(entity.getTurno().getId())
                .cajeroNombre(entity.getCajeroNombre())
                .fechaHora(entity.getFechaHora())
                .items(items)
                .pagos(pagos)
                .subtotal(entity.getSubtotal())
                .descuento(entity.getDescuento())
                .total(entity.getTotal())
                .montoIva(entity.getMontoIva())
                .vuelto(entity.getVuelto())
                .efectivoRecibido(efectivoRecibido)
                .build();
    }

    private DetalleVentaResponse toDetalleResponse(DetalleVenta d) {
        return DetalleVentaResponse.builder()
                .id(d.getId())
                .productoId(d.getProductoId())
                .productoNombre(d.getProductoNombre())
                .precioUnitario(d.getPrecioUnitario())
                .cantidad(d.getCantidad())
                .subtotal(d.getSubtotal())
                .stockMomentoVenta(d.getStockMomentoVenta())
                .build();
    }

    private PagoResponse toPagoResponse(Pago p) {
        return PagoResponse.builder()
                .id(p.getId())
                .metodo(p.getMetodo())
                .monto(p.getMonto())
                .build();
    }
}
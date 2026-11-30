package com.figuras.pos.service;

import com.figuras.pos.dto.request.CobroRequest;
import com.figuras.pos.dto.request.PagoRequest;
import com.figuras.pos.dto.response.VentaResponse;
import com.figuras.pos.dto.response.BoletaResponse;
import com.figuras.pos.entity.Venta;
import com.figuras.pos.entity.enums.EstadoVenta;

import java.math.BigDecimal;
import java.util.List;

public interface VentaService {
    VentaResponse procesarVenta(CobroRequest request, String cajeroCorreo, String cajeroNombre, Long turnoId);
    VentaResponse anularVenta(String folio, String adminCorreo, String motivo);
    VentaResponse reimprimirBoleta(String folio);
    BoletaResponse obtenerBoletaParaImprimir(String folio);
    List<VentaResponse> listarVentasPorTurno(Long turnoId);
    List<VentaResponse> listarVentasAnuladasPorTurno(Long turnoId);
    Venta obtenerEntidadPorFolio(String folio);

    // 🔒 Nuevos métodos para anulación con supervisor
    boolean validarClaveSupervisor(String passwordPlano);
    String obtenerCorreoSupervisor(String passwordPlano);

    // 💰 Nuevo método para cálculo correcto de arqueo
    BigDecimal calcularEfectivoEsperadoTurno(Long turnoId);
}
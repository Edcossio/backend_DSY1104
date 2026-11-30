package com.figuras.pos.service.impl;

import com.figuras.pos.dto.request.AperturaTurnoRequest;
import com.figuras.pos.dto.request.CierreTurnoRequest;
import com.figuras.pos.dto.response.TurnoResponse;
import com.figuras.pos.entity.Turno;
import com.figuras.pos.entity.enums.EstadoTurno;
import com.figuras.pos.exception.BusinessException;
import com.figuras.pos.mapper.TurnoMapper;
import com.figuras.pos.repository.TurnoRepository;
import com.figuras.pos.service.TurnoService;
import com.figuras.pos.service.VentaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TurnoServiceImpl implements TurnoService {

    private final TurnoRepository turnoRepository;
    private final TurnoMapper turnoMapper;
    private final VentaService ventaService; // Inyectar VentaService para cálculo correcto

    @Override
    public TurnoResponse abrirTurno(AperturaTurnoRequest request, String cajeroCorreo, String cajeroNombre) {
        if (hayTurnoAbierto()) {
            throw new BusinessException("Ya hay un turno abierto. Debe cerrar el turno actual primero.");
        }

        Turno turno = Turno.builder()
                .codigoTurno("TRN-" + System.currentTimeMillis())
                .cajeroCorreo(cajeroCorreo)
                .cajeroNombre(cajeroNombre)
                .montoInicial(request.getMontoInicial())
                .estado(EstadoTurno.ABIERTO)
                .fechaApertura(LocalDateTime.now())
                .build();

        Turno guardado = turnoRepository.save(turno);
        log.info("Turno abierto: {} por {}", guardado.getCodigoTurno(), cajeroNombre);
        return turnoMapper.toResponse(guardado);
    }

    @Override
    public TurnoResponse cerrarTurno(CierreTurnoRequest request, String cajeroCorreo) {
        Turno turno = obtenerEntidadActiva();

        if (!turno.getCajeroCorreo().equalsIgnoreCase(cajeroCorreo)) {
            throw new BusinessException("Solo el cajero que abrió el turno puede cerrarlo");
        }

        BigDecimal montoDeclarado = request.getMontoDeclarado();

        // 💰 CÁLCULO CORRECTO DE ARQUEO:
        // Efectivo esperado = montoInicial + (efectivo neto recibido en ventas del turno)
        // Efectivo neto = pagos EFECTIVO de ventas EMITIDA - vueltos entregados
        BigDecimal efectivoEsperadoVentas = ventaService.calcularEfectivoEsperadoTurno(turno.getId());
        BigDecimal efectivoTotalEsperado = turno.getMontoInicial().add(efectivoEsperadoVentas);

        BigDecimal diferencia = montoDeclarado.subtract(efectivoTotalEsperado);

        turno.setEstado(EstadoTurno.CERRADO);
        turno.setFechaCierre(LocalDateTime.now());
        turno.setMontoDeclaradoCierre(montoDeclarado);
        turno.setDiferenciaCierre(diferencia);
        turno.setObservacionesCierre(request.getObservaciones());

        Turno guardado = turnoRepository.save(turno);
        log.info("Turno cerrado: {} por {}, montoInicial: {}, efectivoVentas: {}, esperado: {}, declarado: {}, diferencia: {}",
                guardado.getCodigoTurno(), cajeroCorreo,
                turno.getMontoInicial(), efectivoEsperadoVentas, efectivoTotalEsperado,
                montoDeclarado, diferencia);
        return turnoMapper.toResponse(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public TurnoResponse obtenerTurnoActivo() {
        return turnoRepository.findFirstByEstadoOrderByFechaAperturaDesc(EstadoTurno.ABIERTO)
                .map(turnoMapper::toResponse)
                .orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hayTurnoAbierto() {
        return turnoRepository.findFirstByEstadoOrderByFechaAperturaDesc(EstadoTurno.ABIERTO).isPresent();
    }

    @Override
    @Transactional(readOnly = true)
    public Turno obtenerEntidadActiva() {
        return turnoRepository.findFirstByEstadoOrderByFechaAperturaDesc(EstadoTurno.ABIERTO)
                .orElseThrow(() -> new BusinessException("No hay turno abierto"));
    }
}
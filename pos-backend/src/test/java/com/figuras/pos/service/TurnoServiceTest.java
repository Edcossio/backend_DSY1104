package com.figuras.pos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.figuras.pos.dto.request.AperturaTurnoRequest;
import com.figuras.pos.dto.request.CierreTurnoRequest;
import com.figuras.pos.dto.response.TurnoResponse;
import com.figuras.pos.entity.Turno;
import com.figuras.pos.entity.enums.EstadoTurno;
import com.figuras.pos.exception.BusinessException;
import com.figuras.pos.mapper.TurnoMapper;
import com.figuras.pos.repository.TurnoRepository;
import com.figuras.pos.service.impl.TurnoServiceImpl;

@ExtendWith(MockitoExtension.class)
class TurnoServiceTest {

    @Mock
    private TurnoRepository turnoRepository;
    @Mock
    private TurnoMapper turnoMapper;
    @InjectMocks
    private TurnoServiceImpl turnoService; // ← Cambiar a TurnoServiceImpl (es la clase concreta)

    private Turno turnoAbierto;

    @BeforeEach
    void setUp() {
        turnoAbierto = Turno.builder()
                .id(1L)
                .codigoTurno("TRN-123456")
                .cajeroCorreo("jose@shinobi7.cl")
                .cajeroNombre("Jose Pizarro")
                .montoInicial(new BigDecimal("50000"))
                .estado(EstadoTurno.ABIERTO)
                .fechaApertura(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Debe abrir turno exitosamente cuando no hay turno activo")
    void abrirTurno_exitoso() {
        AperturaTurnoRequest request = new AperturaTurnoRequest();
        request.setMontoInicial(new BigDecimal("50000"));

        when(turnoRepository.findFirstByEstadoOrderByFechaAperturaDesc(EstadoTurno.ABIERTO))
                .thenReturn(Optional.empty());
        when(turnoRepository.save(any(Turno.class))).thenReturn(turnoAbierto);
        when(turnoMapper.toResponse(any(Turno.class)))
                .thenReturn(TurnoResponse.builder()
                        .id(1L)
                        .codigoTurno("TRN-123456")
                        .cajeroCorreo("jose@shinobi7.cl")
                        .cajeroNombre("Jose Pizarro")
                        .montoInicial(new BigDecimal("50000"))
                        .estado(EstadoTurno.ABIERTO)
                        .fechaApertura(LocalDateTime.now())
                        .build());

        TurnoResponse response = turnoService.abrirTurno(request, "jose@shinobi7.cl", "Jose Pizarro");

        assertThat(response).isNotNull();
        assertThat(response.getEstado()).isEqualTo(EstadoTurno.ABIERTO);
        verify(turnoRepository).save(any(Turno.class));
    }

    @Test
    @DisplayName("Debe lanzar excepción si ya hay turno abierto")
    void abrirTurno_fallaSiYaHayAbierto() {
        AperturaTurnoRequest request = new AperturaTurnoRequest();
        request.setMontoInicial(new BigDecimal("50000"));

        when(turnoRepository.findFirstByEstadoOrderByFechaAperturaDesc(EstadoTurno.ABIERTO))
                .thenReturn(Optional.of(turnoAbierto));

        assertThatThrownBy(() -> turnoService.abrirTurno(request, "jose@shinobi7.cl", "Jose Pizarro"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Ya hay un turno abierto");
    }

    @Test
    @DisplayName("Debe cerrar turno y calcular diferencia")
    void cerrarTurno_exitoso() {
        CierreTurnoRequest request = new CierreTurnoRequest();
        request.setMontoDeclarado(new BigDecimal("52000"));
        request.setObservaciones("Cuadre perfecto");

        when(turnoRepository.findFirstByEstadoOrderByFechaAperturaDesc(EstadoTurno.ABIERTO))
                .thenReturn(Optional.of(turnoAbierto));
        when(turnoRepository.save(any(Turno.class))).thenAnswer(inv -> inv.getArgument(0));
        when(turnoMapper.toResponse(any(Turno.class)))
                .thenReturn(TurnoResponse.builder()
                        .id(1L)
                        .estado(EstadoTurno.CERRADO)
                        .montoDeclaradoCierre(new BigDecimal("52000"))
                        .diferenciaCierre(new BigDecimal("2000"))
                        .build());

        TurnoResponse response = turnoService.cerrarTurno(request, "jose@shinobi7.cl");

        assertThat(response.getEstado()).isEqualTo(EstadoTurno.CERRADO);
        assertThat(response.getDiferenciaCierre()).isEqualByComparingTo("2000");
        verify(turnoRepository).save(any(Turno.class));
    }

    @Test
    @DisplayName("Debe lanzar excepción si cajero distinto intenta cerrar")
    void cerrarTurno_fallaSiCajeroDistinto() {
        CierreTurnoRequest request = new CierreTurnoRequest();
        request.setMontoDeclarado(new BigDecimal("50000"));

        when(turnoRepository.findFirstByEstadoOrderByFechaAperturaDesc(EstadoTurno.ABIERTO))
                .thenReturn(Optional.of(turnoAbierto));

        assertThatThrownBy(() -> turnoService.cerrarTurno(request, "otro@correo.cl"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Solo el cajero que abrió el turno");
    }

    @Test
    @DisplayName("Debe retornar null si no hay turno activo")
    void obtenerTurnoActivo_null() {
        when(turnoRepository.findFirstByEstadoOrderByFechaAperturaDesc(EstadoTurno.ABIERTO))
                .thenReturn(Optional.empty());

        assertThat(turnoService.obtenerTurnoActivo()).isNull();
    }

    @Test
    @DisplayName("Debe retornar true si hay turno abierto")
    void hayTurnoAbierto_true() {
        when(turnoRepository.findFirstByEstadoOrderByFechaAperturaDesc(EstadoTurno.ABIERTO))
                .thenReturn(Optional.of(turnoAbierto));

        assertThat(turnoService.hayTurnoAbierto()).isTrue();
    }
}
package com.bp.accounts.service;

import com.bp.accounts.api.dto.ReporteEstadoCuentaResponse;
import com.bp.accounts.domain.Cuenta;
import com.bp.accounts.domain.Movimiento;
import com.bp.accounts.domain.TipoCuenta;
import com.bp.accounts.domain.TipoMovimiento;
import com.bp.accounts.exception.BusinessException;
import com.bp.accounts.mapper.ReporteMapper;
import com.bp.accounts.repository.CuentaRepository;
import com.bp.accounts.repository.MovimientoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.mockito.Spy;


@ExtendWith(MockitoExtension.class)
class ReporteServiceTest {

    @Mock CuentaRepository cuentas;
    @Mock MovimientoRepository movs;
    @Mock ClienteViewService clienteViewService;

    @Spy
    ReporteMapper mapper = new ReporteMapper();

    @InjectMocks ReporteService service;

    @Test
    @DisplayName("generar: OK arma resumen por cuenta y resuelve nombre cliente")
    void generar_ok() {
        Long clienteId = 1L;
        LocalDate desde = LocalDate.of(2025, 2, 8);
        LocalDate hasta = LocalDate.of(2025, 2, 10);

        when(clienteViewService.find(clienteId))
                .thenReturn(Optional.of(new com.bp.accounts.domain.ClienteView(clienteId, "Juan", true)));

        var c1 = Cuenta.builder().id(10L).numeroCuenta("A1").tipoCuenta(TipoCuenta.AHORROS)
                .saldoActual(new BigDecimal("1500.00")).build();
        var c2 = Cuenta.builder().id(11L).numeroCuenta("A2").tipoCuenta(TipoCuenta.CORRIENTE)
                .saldoActual(new BigDecimal("500.00")).build();
        when(cuentas.findByClienteId(clienteId)).thenReturn(List.of(c1, c2));

        var d1 = desde.atStartOfDay();
        var d2 = hasta.atTime(23,59,59);

        when(movs.findByCuentaIdAndFechaBetween(eq(10L), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of(
                        Movimiento.builder().fecha(d1.plusHours(1)).tipoMovimiento(TipoMovimiento.DEPOSITO)
                                .valor(new BigDecimal("200.00")).saldo(new BigDecimal("1700.00")).build()
                ));

        when(movs.findByCuentaIdAndFechaBetween(eq(11L), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of());

        ReporteEstadoCuentaResponse r = service.generar(clienteId, desde, hasta);

        assertEquals(clienteId, r.getClienteId());
        assertEquals("Juan", r.getClienteNombre());
        assertEquals(2, r.getCuentas().size());

        var r1 = r.getCuentas().get(0);
        assertEquals(10L, r1.getCuentaId());
        assertEquals("A1", r1.getNumeroCuenta());
        assertEquals("AHORROS", r1.getTipo());
        assertEquals(0, r1.getSaldoActual().compareTo(new BigDecimal("1500.00")));
        assertEquals(1, r1.getMovimientos().size());

        var r2 = r.getCuentas().get(1);
        assertEquals(11L, r2.getCuentaId());
        assertEquals(0, r2.getMovimientos().size());

        verify(cuentas).findByClienteId(clienteId);
        verify(movs, times(2)).findByCuentaIdAndFechaBetween(anyLong(), any(), any());
    }

    @Test
    @DisplayName("generar: cliente sin nombre en proyección -> 'N/D'")
    void generar_nombreND() {
        when(clienteViewService.find(2L)).thenReturn(Optional.empty());
        when(cuentas.findByClienteId(2L)).thenReturn(List.of());

        var r = service.generar(2L, LocalDate.now(), LocalDate.now());
        assertEquals("N/D", r.getClienteNombre());
    }

    @Test
    @DisplayName("generar: validaciones de parámetros (clienteId requerido, rango válido)")
    void generar_validaciones() {
        var ex1 = assertThrows(BusinessException.class,
                () -> service.generar(null, LocalDate.now(), LocalDate.now()));
        assertEquals(400, ex1.getStatus().value());

        var ex2 = assertThrows(BusinessException.class,
                () -> service.generar(1L, null, LocalDate.now()));
        assertEquals(400, ex2.getStatus().value());

        var ex3 = assertThrows(BusinessException.class,
                () -> service.generar(1L, LocalDate.of(2025,2,10), LocalDate.of(2025,2,8)));
        assertEquals(400, ex3.getStatus().value());
    }
}
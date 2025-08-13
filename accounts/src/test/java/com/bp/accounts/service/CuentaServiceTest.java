package com.bp.accounts.service;
import com.bp.accounts.api.dto.CrearCuentaRequest;
import com.bp.accounts.domain.Cuenta;
import com.bp.accounts.domain.Movimiento;
import com.bp.accounts.domain.TipoCuenta;
import com.bp.accounts.domain.TipoMovimiento;
import com.bp.accounts.exception.BusinessException;
import com.bp.accounts.mapper.CuentaCommandMapper;
import com.bp.accounts.mapper.MovimientoCommandMapper;
import com.bp.accounts.repository.CuentaRepository;
import com.bp.accounts.repository.MovimientoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CuentaServiceTest {

    @Mock
    CuentaRepository cuentaRepository;
    @Mock
    MovimientoRepository movimientoRepository;
    @Mock
    ClienteViewService clienteViewService;

    // Spies de los mappers usados por el service (instancias reales)
    @Spy
    CuentaCommandMapper cuentaMapper = new CuentaCommandMapper();
    @Spy
    MovimientoCommandMapper movimientoMapper = new MovimientoCommandMapper();

    @InjectMocks
    CuentaService service;

    private CrearCuentaRequest reqBase() {
        var r = new CrearCuentaRequest();
        r.setNumeroCuenta(" 123456 ");
        r.setTipoCuenta(TipoCuenta.AHORROS);
        r.setSaldoInicial(new BigDecimal("2000"));
        r.setClienteId(1L);
        r.setEstado(true);
        return r;
    }

    @Test
    @DisplayName("crearCuenta: OK crea con saldoActual = saldoInicial y trim de número")
    void crearCuenta_ok() {
        var req = reqBase();

        when(clienteViewService.exists(1L)).thenReturn(true);
        when(cuentaRepository.existsByNumeroCuenta("123456")).thenReturn(false);
        when(cuentaRepository.save(any(Cuenta.class))).thenAnswer(inv -> {
            Cuenta c = inv.getArgument(0);
            c.setId(10L);
            return c;
        });

        Cuenta saved = service.crearCuenta(req);

        assertEquals(10L, saved.getId());
        assertEquals("123456", saved.getNumeroCuenta());
        assertEquals(0, saved.getSaldoInicial().compareTo(new BigDecimal("2000.00")));
        assertEquals(0, saved.getSaldoActual().compareTo(new BigDecimal("2000.00")));
        verify(cuentaRepository).existsByNumeroCuenta("123456");
        verify(cuentaRepository).save(any(Cuenta.class));
    }

    @Test
    @DisplayName("crearCuenta: cliente no existe -> 422 UNPROCESSABLE_ENTITY")
    void crearCuenta_clienteNoExiste() {
        var req = reqBase();
        when(clienteViewService.exists(1L)).thenReturn(false);

        var ex = assertThrows(BusinessException.class, () -> service.crearCuenta(req));
        assertEquals(422, ex.getStatus().value());
        assertEquals("UNPROCESSABLE", ex.getCode());
        assertTrue(ex.getMessage().toLowerCase().contains("cliente no existe"));
        verify(cuentaRepository, never()).save(any());
    }

    @Test
    @DisplayName("crearCuenta: número duplicado -> 409 CONFLICT")
    void crearCuenta_numeroDuplicado() {
        var req = reqBase();
        when(clienteViewService.exists(1L)).thenReturn(true);
        when(cuentaRepository.existsByNumeroCuenta("123456")).thenReturn(true);

        var ex = assertThrows(BusinessException.class, () -> service.crearCuenta(req));
        assertEquals(409, ex.getStatus().value());
        assertEquals("CONFLICT", ex.getCode());
        verify(cuentaRepository, never()).save(any());
    }

    @Test
    @DisplayName("crearCuenta: saldoInicial null -> usa 0.00")
    void crearCuenta_saldoDefaultCero() {
        var req = reqBase();
        req.setSaldoInicial(null);

        when(clienteViewService.exists(1L)).thenReturn(true);
        when(cuentaRepository.existsByNumeroCuenta("123456")).thenReturn(false);
        when(cuentaRepository.save(any(Cuenta.class))).thenAnswer(inv -> inv.getArgument(0));

        Cuenta saved = service.crearCuenta(req);

        assertEquals(0, saved.getSaldoInicial().compareTo(new BigDecimal("0.00")));
        assertEquals(0, saved.getSaldoActual().compareTo(new BigDecimal("0.00")));
    }

    @Test
    @DisplayName("registrarMovimiento: depósito incrementa saldo y guarda movimiento")
    void registrarMovimiento_deposito() {
        var cuenta = Cuenta.builder()
                .id(5L).numeroCuenta("N1").tipoCuenta(TipoCuenta.AHORROS)
                .saldoInicial(new BigDecimal("1000.00"))
                .saldoActual(new BigDecimal("1000.00"))
                .estado(true).clienteId(1L).build();

        when(cuentaRepository.findById(5L)).thenReturn(Optional.of(cuenta));
        when(movimientoRepository.save(any(Movimiento.class))).thenAnswer(inv -> inv.getArgument(0));

        var mov = service.registrarMovimiento(5L, TipoMovimiento.DEPOSITO, new BigDecimal("500"));

        assertEquals(0, cuenta.getSaldoActual().compareTo(new BigDecimal("1500.00")));
        assertEquals(TipoMovimiento.DEPOSITO, mov.getTipoMovimiento());
        assertEquals(0, mov.getValor().compareTo(new BigDecimal("500.00")));
        verify(movimientoRepository).save(any(Movimiento.class));
    }

    @Test
    @DisplayName("registrarMovimiento: retiro con fondos insuficientes -> 422 UNPROCESSABLE_ENTITY")
    void registrarMovimiento_insuficiente() {
        var cuenta = Cuenta.builder()
                .id(6L).numeroCuenta("N2").tipoCuenta(TipoCuenta.AHORROS)
                .saldoInicial(new BigDecimal("100.00"))
                .saldoActual(new BigDecimal("100.00"))
                .estado(true).clienteId(1L).build();

        when(cuentaRepository.findById(6L)).thenReturn(Optional.of(cuenta));

        var ex = assertThrows(BusinessException.class,
                () -> service.registrarMovimiento(6L, TipoMovimiento.RETIRO, new BigDecimal("150")));

        assertEquals(422, ex.getStatus().value());
        assertEquals("UNPROCESSABLE", ex.getCode());
        verify(movimientoRepository, never()).save(any());
    }

    @Test
    @DisplayName("registrarMovimiento: cuenta inactiva -> 409 CONFLICT")
    void registrarMovimiento_cuentaInactiva() {
        var cuenta = Cuenta.builder()
                .id(7L).numeroCuenta("N3").tipoCuenta(TipoCuenta.AHORROS)
                .saldoInicial(new BigDecimal("100.00"))
                .saldoActual(new BigDecimal("100.00"))
                .estado(false).clienteId(1L).build();

        when(cuentaRepository.findById(7L)).thenReturn(Optional.of(cuenta));

        var ex = assertThrows(BusinessException.class,
                () -> service.registrarMovimiento(7L, TipoMovimiento.DEPOSITO, new BigDecimal("10")));

        assertEquals(409, ex.getStatus().value());
        assertEquals("CONFLICT", ex.getCode());
        verify(movimientoRepository, never()).save(any());
    }

    @Test
    @DisplayName("getCuenta: id null -> 400 BAD_REQUEST")
    void getCuenta_idNull() {
        var ex = assertThrows(BusinessException.class, () -> service.getCuenta(null));
        assertEquals(400, ex.getStatus().value());
        assertEquals("BAD_REQUEST", ex.getCode());
    }

    @Test
    @DisplayName("getCuenta: no encontrada -> 404 NOT_FOUND")
    void getCuenta_notFound() {
        when(cuentaRepository.findById(99L)).thenReturn(Optional.empty());
        var ex = assertThrows(BusinessException.class, () -> service.getCuenta(99L));
        assertEquals(404, ex.getStatus().value());
        assertEquals("NOT_FOUND", ex.getCode());
    }

    @Test
    @DisplayName("cuentasPorCliente: clienteId null -> 400 BAD_REQUEST")
    void cuentasPorCliente_clienteIdNull() {
        var ex = assertThrows(BusinessException.class, () -> service.cuentasPorCliente(null));
        assertEquals(400, ex.getStatus().value());
        assertEquals("BAD_REQUEST", ex.getCode());
    }
}
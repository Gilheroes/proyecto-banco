package com.bp.accounts.service;

import com.bp.accounts.api.dto.CrearCuentaRequest;
import com.bp.accounts.exception.BusinessException;
import com.bp.accounts.mapper.CuentaCommandMapper;
import com.bp.accounts.mapper.MovimientoCommandMapper;
import com.bp.accounts.repository.CuentaRepository;
import com.bp.accounts.repository.MovimientoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import com.bp.accounts.domain.Cuenta;
import com.bp.accounts.domain.Movimiento;
import com.bp.accounts.domain.TipoMovimiento;


@Slf4j
@Service
@RequiredArgsConstructor
public class CuentaService {

    private final CuentaRepository cuentaRepository;
    private final MovimientoRepository movimientoRepository;
    private final ClienteViewService clienteViewService;

    private final CuentaCommandMapper cuentaMapper;
    private final MovimientoCommandMapper movimientoMapper;

    @Transactional(readOnly = true)
    public Cuenta getCuenta(Long id) {
        if (id == null) throw BusinessException.badRequest("Id de cuenta es requerido");
        return cuentaRepository.findById(id)
                .orElseThrow(() -> BusinessException.notFound("Cuenta no encontrada"));
    }

    @Transactional(readOnly = true)
    public List<Cuenta> cuentasPorCliente(Long clienteId) {
        if (clienteId == null) throw BusinessException.badRequest("ClienteId es requerido");
        return cuentaRepository.findByClienteId(clienteId);
    }

    @Transactional
    public Cuenta crearCuenta(CrearCuentaRequest req) {
        validarReq(req);
        validarClienteExistente(req.getClienteId());
        asegurarNumeroCuentaDisponible(req.getNumeroCuenta());

        BigDecimal saldoInicial = normalizarDinero(defaultSaldo(req.getSaldoInicial()));
        boolean estado = defaultEstado(req.getEstado());

        Cuenta cuenta = cuentaMapper.toNuevaCuenta(req, estado, saldoInicial);
        Cuenta saved = cuentaRepository.save(cuenta);

        log.info("Cuenta creada");
        return saved;
    }

    @Transactional
    public Movimiento registrarMovimiento(Long cuentaId, TipoMovimiento tipo, BigDecimal valor) {
        validarMovimientoArgs(cuentaId, tipo, valor);

        Cuenta c = getCuenta(cuentaId);
        if (Boolean.FALSE.equals(c.getEstado())) {
            throw BusinessException.conflict("La cuenta está inactiva");
        }

        BigDecimal monto = normalizarDinero(valor);
        BigDecimal nuevoSaldo = calcularNuevoSaldo(c.getSaldoActual(), tipo, monto);
        c.setSaldoActual(nuevoSaldo);

        Movimiento m = movimientoMapper.nuevoMovimiento(c, tipo, monto, nuevoSaldo, LocalDateTime.now());
        movimientoRepository.save(m);

        log.info("Movimiento registrado");
        return m;
    }

    private void validarReq(CrearCuentaRequest req) {
        if (req == null) throw BusinessException.badRequest("Solicitud inválida");
        if (req.getClienteId() == null) throw BusinessException.badRequest("ClienteId es requerido");
        if (req.getTipoCuenta() == null) throw BusinessException.badRequest("Tipo de cuenta es requerido");
        if (req.getNumeroCuenta() == null || req.getNumeroCuenta().isBlank())
            throw BusinessException.badRequest("Número de cuenta es requerido");
        if (req.getSaldoInicial() != null && req.getSaldoInicial().compareTo(BigDecimal.ZERO) < 0)
            throw BusinessException.badRequest("Saldo inicial no puede ser negativo");
    }

    private void validarClienteExistente(Long clienteId) {
        if (!clienteViewService.exists(clienteId)) {
            throw BusinessException.unprocessable("Cliente no existe (aún) en proyección");
        }
    }

    private void asegurarNumeroCuentaDisponible(String numeroCuenta) {
        String numero = numeroCuenta.trim();
        if (cuentaRepository.existsByNumeroCuenta(numero)) {
            throw BusinessException.conflict("El número de cuenta ya existe");
        }
    }

    private void validarMovimientoArgs(Long cuentaId, TipoMovimiento tipo, BigDecimal valor) {
        if (cuentaId == null) throw BusinessException.badRequest("CuentaId es requerido");
        if (tipo == null) throw BusinessException.badRequest("Tipo de movimiento es requerido");
        if (valor == null) throw BusinessException.badRequest("Valor es requerido");
        if (valor.compareTo(BigDecimal.ZERO) <= 0)
            throw BusinessException.badRequest("Valor debe ser positivo");
    }

    private BigDecimal calcularNuevoSaldo(BigDecimal saldoActual, TipoMovimiento tipo, BigDecimal monto) {
        return switch (tipo) {
            case DEPOSITO -> saldoActual.add(monto);
            case RETIRO -> {
                if (saldoActual.compareTo(monto) <= 0) {
                    throw BusinessException.unprocessable("Saldo no disponible");
                }
                yield saldoActual.subtract(monto);
            }
        };
    }

    private BigDecimal defaultSaldo(BigDecimal saldo) { return saldo == null ? BigDecimal.ZERO : saldo; }
    private boolean defaultEstado(Boolean estado) { return estado == null || estado; }
    private BigDecimal normalizarDinero(BigDecimal v) { return v.setScale(2, RoundingMode.HALF_UP); }
}
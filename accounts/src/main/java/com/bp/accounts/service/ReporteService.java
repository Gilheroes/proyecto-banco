package com.bp.accounts.service;

import com.bp.accounts.api.dto.CuentaResumen;
import com.bp.accounts.api.dto.ReporteEstadoCuentaResponse;
import com.bp.accounts.domain.Cuenta;
import com.bp.accounts.domain.Movimiento;
import com.bp.accounts.exception.BusinessException;
import com.bp.accounts.mapper.ReporteMapper;
import com.bp.accounts.repository.CuentaRepository;
import com.bp.accounts.repository.MovimientoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReporteService {

    private final CuentaRepository cuentas;
    private final MovimientoRepository movs;
    private final ClienteViewService clienteViewService;
    private final ReporteMapper mapper;

    @Transactional(readOnly = true)
    public ReporteEstadoCuentaResponse generar(Long clienteId, LocalDate desde, LocalDate hasta) {
        validarParametros(clienteId, desde, hasta);

        String clienteNombre = clienteViewService.find(clienteId)
                .map(cv -> cv.getNombre() != null ? cv.getNombre() : "N/D")
                .orElse("N/D");

        LocalDateTime d1 = inicioDelDia(desde);
        LocalDateTime d2 = finDelDia(hasta);

        List<Cuenta> delCliente = cuentas.findByClienteId(clienteId);

        var respuesta = new ReporteEstadoCuentaResponse();
        respuesta.setClienteId(clienteId);
        respuesta.setClienteNombre(clienteNombre);
        respuesta.setCuentas(
                delCliente.stream()
                        .map(c -> construirResumenCuenta(c, d1, d2))
                        .collect(Collectors.toList())
        );

        log.info("Reporte generado");
        return respuesta;
    }

    private void validarParametros(Long clienteId, LocalDate desde, LocalDate hasta) {
        if (clienteId == null) throw BusinessException.badRequest("clienteId es requerido");
        if (desde == null || hasta == null) {
            throw BusinessException.badRequest("Rango de fechas inválido (desde/hasta requeridos)");
        }
        if (desde.isAfter(hasta)) {
            throw BusinessException.badRequest("La fecha 'desde' no puede ser mayor a 'hasta'");
        }
    }

    private LocalDateTime inicioDelDia(LocalDate d) { return d.atStartOfDay(); }

    private LocalDateTime finDelDia(LocalDate d) { return d.atTime(23, 59, 59); }

    private CuentaResumen construirResumenCuenta(Cuenta c, LocalDateTime d1, LocalDateTime d2) {
        List<Movimiento> movimientos = movs.findByCuentaIdAndFechaBetween(c.getId(), d1, d2);
        return mapper.toCuentaResumen(c, movimientos);
    }
}

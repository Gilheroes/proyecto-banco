package com.bp.accounts.mapper;

import com.bp.accounts.api.dto.CuentaResumen;
import com.bp.accounts.api.dto.MovimientoResumen;
import com.bp.accounts.domain.Cuenta;
import com.bp.accounts.domain.Movimiento;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ReporteMapper {

    public CuentaResumen toCuentaResumen(Cuenta c, List<Movimiento> movimientos) {
        var cr = new CuentaResumen();
        cr.setCuentaId(c.getId());
        cr.setNumeroCuenta(c.getNumeroCuenta());
        cr.setTipo(c.getTipoCuenta().name());
        cr.setSaldoActual(c.getSaldoActual());
        cr.setMovimientos(movimientos.stream().map(this::toMovimientoResumen).collect(Collectors.toList()));
        return cr;
    }

    public MovimientoResumen toMovimientoResumen(Movimiento m) {
        return new MovimientoResumen(
                m.getFecha(),
                m.getTipoMovimiento().name(),
                m.getValor(),
                m.getSaldo()
        );
    }
}

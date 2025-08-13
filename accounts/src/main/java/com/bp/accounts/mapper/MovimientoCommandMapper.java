package com.bp.accounts.mapper;

import com.bp.accounts.domain.Cuenta;
import com.bp.accounts.domain.Movimiento;
import com.bp.accounts.domain.TipoMovimiento;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class MovimientoCommandMapper {

    public Movimiento nuevoMovimiento(Cuenta cuenta,
                                      TipoMovimiento tipo,
                                      BigDecimal monto,
                                      BigDecimal nuevoSaldo,
                                      LocalDateTime fecha) {
        return Movimiento.builder()
                .cuenta(cuenta)
                .fecha(fecha)
                .tipoMovimiento(tipo)
                .valor(monto)
                .saldo(nuevoSaldo)
                .build();
    }
}

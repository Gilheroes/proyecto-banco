package com.bp.accounts.mapper;

import com.bp.accounts.api.dto.CrearCuentaRequest;
import com.bp.accounts.domain.Cuenta;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class CuentaCommandMapper {

    public Cuenta toNuevaCuenta(CrearCuentaRequest req, boolean estado, BigDecimal saldoInicial) {
        return Cuenta.builder()
                .numeroCuenta(req.getNumeroCuenta().trim())
                .tipoCuenta(req.getTipoCuenta())
                .saldoInicial(saldoInicial)
                .estado(estado)
                .clienteId(req.getClienteId())
                .saldoActual(saldoInicial)
                .build();
    }
}

package com.bp.accounts.mapper;

import com.bp.accounts.api.dto.CuentaResponse;
import com.bp.accounts.domain.Cuenta;

public final class CuentaMapper {
    private CuentaMapper(){}

    public static CuentaResponse toResponse(Cuenta c){
        CuentaResponse r = new CuentaResponse();
        r.setId(c.getId());
        r.setNumeroCuenta(c.getNumeroCuenta());
        r.setTipoCuenta(c.getTipoCuenta().name());
        r.setSaldoInicial(c.getSaldoInicial());
        r.setSaldoActual(c.getSaldoActual());
        r.setEstado(c.getEstado());
        r.setClienteId(c.getClienteId());
        return r;
    }
}

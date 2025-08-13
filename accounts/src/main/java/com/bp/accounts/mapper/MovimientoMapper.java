package com.bp.accounts.mapper;

import com.bp.accounts.api.dto.MovimientoResponse;
import com.bp.accounts.domain.Movimiento;

public final class MovimientoMapper {
    private MovimientoMapper(){}

    public static MovimientoResponse toResponse(Movimiento m){
        MovimientoResponse r = new MovimientoResponse();
        r.setId(m.getId());
        r.setCuentaId(m.getCuenta().getId());
        r.setFecha(m.getFecha());
        r.setTipo(m.getTipoMovimiento().name());
        r.setValor(m.getValor());
        r.setSaldo(m.getSaldo());
        return r;
    }
}
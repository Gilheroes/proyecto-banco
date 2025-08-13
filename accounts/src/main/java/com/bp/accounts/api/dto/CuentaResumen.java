package com.bp.accounts.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CuentaResumen{

    private Long cuentaId;

    private String numeroCuenta;

    private String tipo;

    private BigDecimal saldoActual;

    private List<MovimientoResumen> movimientos;

}
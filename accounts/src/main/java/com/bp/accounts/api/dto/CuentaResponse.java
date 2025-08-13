package com.bp.accounts.api.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CuentaResponse {
    private Long id;
    private String numeroCuenta;
    private String tipoCuenta;
    private BigDecimal saldoInicial;
    private BigDecimal saldoActual;
    private Boolean estado;
    private Long clienteId;
}

package com.bp.accounts.api.dto;

import com.bp.accounts.domain.TipoCuenta;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CrearCuentaRequest {
    @NotBlank
    private String numeroCuenta;

    @NotNull
    private TipoCuenta tipoCuenta;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal saldoInicial;

    @NotNull
    private Long clienteId;

    private Boolean estado = Boolean.TRUE;
}

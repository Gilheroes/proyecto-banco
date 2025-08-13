package com.bp.accounts.api.dto;

import com.bp.accounts.domain.TipoMovimiento;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class MovimientoRequest {
    @NotNull
    private Long cuentaId;

    @NotNull
    private TipoMovimiento tipoMovimiento;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal valor;
}

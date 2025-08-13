package com.bp.accounts.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReporteEstadoCuentaResponse {
    private Long clienteId;
    private String clienteNombre;
    private List<CuentaResumen> cuentas;




}

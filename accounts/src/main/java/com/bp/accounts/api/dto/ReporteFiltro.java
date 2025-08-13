package com.bp.accounts.api.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ReporteFiltro {
    @NotNull
    private Long clienteId;

    @NotNull
    private LocalDate desde;

    @NotNull
    private LocalDate hasta;
}
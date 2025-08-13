package com.bp.accounts.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name="cuenta", indexes=@Index(columnList="numeroCuenta", unique=true))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cuenta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, unique=true)
    private String numeroCuenta;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    private TipoCuenta tipoCuenta;

    @Column(nullable=false)
    private BigDecimal saldoInicial;

    @Column(nullable=false)
    private Boolean estado = Boolean.TRUE;

    @Column(nullable=false)
    private Long clienteId;

    @Column(nullable=false)
    private BigDecimal saldoActual;
}

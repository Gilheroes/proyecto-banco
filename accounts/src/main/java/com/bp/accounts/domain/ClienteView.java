package com.bp.accounts.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="cliente_view")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClienteView {
    @Id
    private Long id;

    private String nombre;

    private Boolean estado;
}

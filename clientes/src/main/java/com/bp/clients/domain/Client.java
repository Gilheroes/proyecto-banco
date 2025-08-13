package com.bp.clients.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="cliente")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Client extends Person {
    @Column(nullable = false)
    private String contrasena;

    @Column(nullable = false)
    private Boolean estado = Boolean.TRUE;
}

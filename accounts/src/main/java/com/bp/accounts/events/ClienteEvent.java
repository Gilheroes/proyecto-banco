package com.bp.accounts.events;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClienteEvent {
    public enum Tipo {CREATED, UPDATED, DELETED}
    private Tipo tipo;
    private Long id;
    private String nombre;
    private Boolean estado;
}

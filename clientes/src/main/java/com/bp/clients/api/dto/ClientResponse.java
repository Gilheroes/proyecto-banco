package com.bp.clients.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Respuesta pública del cliente")
public class ClientResponse {
    @Schema(example = "1")
    private Long id;

    @Schema(example = "Jose Lema")
    private String nombre;

    @Schema(example = "M")
    private String genero;

    @Schema(example = "32")
    private Integer edad;

    @Schema(example = "1720000001")
    private String identificacion;

    @Schema(example = "Otavalo sn y principal")
    private String direccion;

    @Schema(example = "098254785")
    private String telefono;

    @Schema(example = "true")
    private Boolean estado;
}

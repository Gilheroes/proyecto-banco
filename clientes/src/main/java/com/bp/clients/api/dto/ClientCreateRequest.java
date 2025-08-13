package com.bp.clients.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
@Schema(description = "Payload para crear cliente")
public class ClientCreateRequest {
    @NotBlank @Size(max = 100)
    @Schema(example = "Jose Lema")
    private String nombre;

    @Size(max = 20)
    @Schema(example = "M")
    private String genero;

    @Min(0) @Max(120)
    @Schema(example = "32")
    private Integer edad;

    @NotBlank @Size(max = 50)
    @Schema(example = "1720000001")
    private String identificacion;

    @NotBlank @Size(max = 200)
    @Schema(example = "Otavalo sn y principal")
    private String direccion;

    @NotBlank @Size(max = 30)
    @Schema(example = "098254785")
    private String telefono;

    @NotBlank @Size(max = 120)
    @Schema(example = "1234")
    private String contrasena;

    @Schema(example = "true")
    private Boolean estado;


}



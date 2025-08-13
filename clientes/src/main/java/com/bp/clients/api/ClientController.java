package com.bp.clients.api;

import com.bp.clients.api.dto.ClientCreateRequest;
import com.bp.clients.api.dto.ClientResponse;
import com.bp.clients.api.dto.ClientUpdateRequest;
import com.bp.clients.domain.Client;
import com.bp.clients.mapper.ClientMapper;
import com.bp.clients.model.ErrorResponse;
import com.bp.clients.service.ClientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

import static java.util.stream.Collectors.toList;

@Tag(name = "Clientes", description = "CRUD de clientes")
@RestController
@RequestMapping(value = "/api/v1/clientes", produces = "application/json")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService service;

    @Operation(summary = "Listar clientes")
    @GetMapping
    public List<ClientResponse> list() {
        return service.list().stream().map(ClientMapper::toResponse).collect(toList());
    }

    @Operation(summary = "Obtener cliente por id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Encontrado"),
            @ApiResponse(responseCode = "400", description = "Id inválido", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "No encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public ClientResponse get(@Parameter(description = "Id del cliente") @PathVariable("id") Long id) {
        return ClientMapper.toResponse(service.get(id));
    }

    @Operation(summary = "Crear cliente")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Identificación duplicada", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping(consumes = "application/json")
    public ResponseEntity<ClientResponse> create(@Valid @RequestBody ClientCreateRequest body) {
        Client saved = service.create(ClientMapper.toEntity(body));
        return ResponseEntity
                .created(URI.create("/api/v1/clientes/" + saved.getId()))
                .body(ClientMapper.toResponse(saved));
    }

    @Operation(summary = "Actualizar cliente (PUT)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos/Id inválidos", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "No encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Identificación duplicada", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping(value = "/{id}", consumes = "application/json")
    public ResponseEntity<ClientResponse> update(
            @Parameter(description = "Id del cliente") @PathVariable("id") Long id,
            @Valid @RequestBody ClientUpdateRequest body) {

        Client current = service.get(id);
        ClientMapper.apply(current, body);
        Client saved = service.update(id, current);
        return ResponseEntity.ok(ClientMapper.toResponse(saved));
    }

    @Operation(summary = "Eliminar cliente")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Eliminado"),
            @ApiResponse(responseCode = "400", description = "Id inválido", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "No encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@Parameter(description = "Id del cliente") @PathVariable("id")Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}

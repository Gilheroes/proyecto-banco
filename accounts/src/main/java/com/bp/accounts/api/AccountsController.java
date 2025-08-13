package com.bp.accounts.api;

import com.bp.accounts.api.dto.CrearCuentaRequest;
import com.bp.accounts.api.dto.CuentaResponse;
import com.bp.accounts.api.dto.MovimientoRequest;
import com.bp.accounts.api.dto.MovimientoResponse;
import com.bp.accounts.api.dto.ReporteEstadoCuentaResponse;
import com.bp.accounts.mapper.CuentaMapper;
import com.bp.accounts.mapper.MovimientoMapper;
import com.bp.accounts.service.CuentaService;
import com.bp.accounts.service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDate;

@Tag(name = "Cuentas")
@RestController
@RequestMapping(value = "/api/v1", produces = "application/json")
@RequiredArgsConstructor
public class AccountsController {

    private final CuentaService cuentaService;
    private final ReporteService reporteService;

    @Operation(summary = "Crear cuenta")
    @PostMapping(value = "/cuentas", consumes = "application/json")
    public ResponseEntity<CuentaResponse> crearCuenta(@RequestBody @Valid CrearCuentaRequest req) {
        var saved = cuentaService.crearCuenta(req);
        return ResponseEntity
                .created(URI.create("/api/v1/cuentas/" + saved.getId()))
                .body(CuentaMapper.toResponse(saved));
    }

    @Operation(summary = "Registrar movimiento")
    @PostMapping(value = "/movimientos", consumes = "application/json")
    public ResponseEntity<MovimientoResponse> registrarMovimiento(@RequestBody @Valid MovimientoRequest req) {
        var m = cuentaService.registrarMovimiento(req.getCuentaId(), req.getTipoMovimiento(), req.getValor());
        return ResponseEntity.ok(MovimientoMapper.toResponse(m));
    }

    @Operation(summary = "Generar reporte de estado de cuenta")
    @GetMapping("/reportes")
    public ReporteEstadoCuentaResponse reporte(
            @RequestParam("clienteId") Long clienteId,
            @RequestParam("desde") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam("hasta") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta
    ) {
        return reporteService.generar(clienteId, desde, hasta);
    }
}

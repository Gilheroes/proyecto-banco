package com.bp.accounts.it;

import com.bp.accounts.api.dto.CrearCuentaRequest;
import com.bp.accounts.api.dto.ReporteEstadoCuentaResponse;
import com.bp.accounts.domain.TipoCuenta;
import com.bp.accounts.domain.TipoMovimiento;
import com.bp.accounts.events.ClienteEvent;
import com.bp.accounts.service.ClienteViewService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@EmbeddedKafka(partitions = 1, topics = {"clientes.eventos"})
@ActiveProfiles("test")
class AccountsIntegrationTest {

    @Autowired
    MockMvc mvc;
    @Autowired
    ObjectMapper mapper;
    @Autowired
    KafkaTemplate<String, Object> kafkaTemplate;
    @Autowired
    ClienteViewService clienteViewService;

    @Test
    @DisplayName("E2E: evento cliente -> crear cuenta -> movimiento -> reporte")
    void flujoCompleto() throws Exception {
        long clienteId = 100L;

        // 1) Publicar evento de cliente y esperar proyección
        kafkaTemplate.send("clientes.eventos",
                new ClienteEvent(ClienteEvent.Tipo.CREATED, clienteId, "Juan IT", true));

        Awaitility.await().atMost(Duration.ofSeconds(8))
                .untilAsserted(() -> assertThat(clienteViewService.exists(clienteId)).isTrue());

        // 2) Crear cuenta
        var reqCuenta = new CrearCuentaRequest();
        reqCuenta.setNumeroCuenta("IT-0001");
        reqCuenta.setTipoCuenta(TipoCuenta.AHORROS);
        reqCuenta.setSaldoInicial(new BigDecimal("2000"));
        reqCuenta.setClienteId(clienteId);
        reqCuenta.setEstado(true);

        String createResp = mvc.perform(post("/api/v1/cuentas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(reqCuenta)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.numeroCuenta").value("IT-0001"))
                .andExpect(jsonPath("$.tipoCuenta").value("AHORROS"))
                .andReturn()
                .getResponse().getContentAsString();

        JsonNode cuentaJson = mapper.readTree(createResp);
        long cuentaId = cuentaJson.path("id").asLong(); // path() evita NPE
        assertThat(cuentaId).isPositive();

        // 3) Registrar movimiento (DEPOSITO 600)
        String movBody = """
                {"cuentaId":%d,"tipoMovimiento":"DEPOSITO","valor":600}
                """.formatted(cuentaId);

        String movResp = mvc.perform(post("/api/v1/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(movBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cuentaId").value((int) cuentaId))
                .andExpect(jsonPath("$.tipo").value("DEPOSITO")) // <--- campo correcto
                .andReturn()
                .getResponse().getContentAsString();

        JsonNode movJson = mapper.readTree(movResp);
        assertThat(movJson.path("tipo").asText()).isEqualTo(TipoMovimiento.DEPOSITO.name());
        assertThat(movJson.path("valor").decimalValue()).isEqualByComparingTo("600.00");
        assertThat(movJson.path("saldo").decimalValue()).isEqualByComparingTo("2600.00");

        // 4) Reporte
        LocalDate desde = LocalDate.now().minusDays(1);
        LocalDate hasta = LocalDate.now().plusDays(1);

        String repResp = mvc.perform(get("/api/v1/reportes")
                        .param("clienteId", String.valueOf(clienteId))
                        .param("desde", desde.toString())
                        .param("hasta", hasta.toString()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        ReporteEstadoCuentaResponse reporte = mapper.readValue(repResp, ReporteEstadoCuentaResponse.class);
        assertThat(reporte.getClienteId()).isEqualTo(clienteId);
        assertThat(reporte.getClienteNombre()).isEqualTo("Juan IT");
        assertThat(reporte.getCuentas()).isNotEmpty();

        var cuentaRep = reporte.getCuentas().stream()
                .filter(c -> c.getCuentaId().equals(cuentaId))
                .findFirst().orElseThrow();

        assertThat(cuentaRep.getNumeroCuenta()).isEqualTo("IT-0001");
        assertThat(cuentaRep.getSaldoActual()).isEqualByComparingTo("2600.00");
        assertThat(cuentaRep.getMovimientos()).anySatisfy(m -> {
            assertThat(m.getTipo()).isEqualTo(TipoMovimiento.DEPOSITO.name());
            assertThat(m.getValor()).isEqualByComparingTo("600.00");
        });
    }
}

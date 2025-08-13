package com.bp.clients.it;

import com.bp.clients.domain.Client;
import com.bp.clients.repository.ClientRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@EmbeddedKafka(partitions = 1, topics = {"clientes.eventos"})
@ActiveProfiles("test")
class ClientsIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired ClientRepository repo;
    @Autowired EmbeddedKafkaBroker embeddedKafka;

    @Test
    @DisplayName("Crear cliente -> 201, persiste y publica ClienteEvent")
    void crearYPublicarEvento() throws Exception {
        String body = """
            { "nombre":"Jose","genero":"M","edad":32,
              "identificacion":"1720000001","direccion":"Dir",
              "telefono":"0999","contrasena":"1234","estado":true }
            """;

        String json = mvc.perform(post("/api/v1/clientes")
                        .contentType(APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andReturn().getResponse().getContentAsString();

        JsonNode created = mapper.readTree(json);
        long id = created.get("id").asLong();

        Client c = repo.findById(id).orElseThrow();
        assertThat(c.getNombre()).isEqualTo("Jose");
        assertThat(c.getIdentificacion()).isEqualTo("1720000001");

        Map<String, Object> props = KafkaTestUtils.consumerProps("test-group", "true", embeddedKafka);
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);

        try (Consumer<String, String> consumer =
                     new DefaultKafkaConsumerFactory<String, String>(props).createConsumer()) {
            embeddedKafka.consumeFromAnEmbeddedTopic(consumer, "clientes.eventos");
            var record = KafkaTestUtils.getSingleRecord(consumer, "clientes.eventos");
            JsonNode evt = mapper.readTree(record.value());
            assertThat(evt.get("tipo").asText()).isEqualTo("CREATED");
            assertThat(evt.get("id").asLong()).isEqualTo(id);
            assertThat(evt.get("nombre").asText()).isEqualTo("Jose");
            assertThat(evt.get("estado").asBoolean()).isTrue();
        }
    }
}

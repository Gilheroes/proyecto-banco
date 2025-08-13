package com.bp.clients.service;

import com.bp.clients.domain.Client;
import com.bp.clients.events.ClienteEvent;
import com.bp.clients.exeption.BusinessException;
import com.bp.clients.repository.ClientRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock ClientRepository repo;
    @Mock KafkaTemplate<String, Object> kafka;
    @InjectMocks ClientService service;

    private Client nuevo() {
        Client c = new Client();
        c.setNombre(" Jose ");
        c.setGenero("M");
        c.setEdad(30);
        c.setIdentificacion(" 1720000001 ");
        c.setDireccion(" Dir ");
        c.setTelefono(" 0999 ");
        c.setContrasena(" 1234 ");
        c.setEstado(true);
        return c;
    }

    @Test @DisplayName("create: OK, normaliza y publica evento CREATED")
    void create_ok() {
        Client c = nuevo();
        when(repo.findByIdentificacion("1720000001")).thenReturn(Optional.empty());
        when(repo.save(any(Client.class))).thenAnswer(inv -> {
            Client s = inv.getArgument(0);
            s.setId(10L);
            return s;
        });

        Client saved = service.create(c);

        assertEquals(10L, saved.getId());
        assertEquals("Jose", saved.getNombre());
        assertEquals("1720000001", saved.getIdentificacion());
        verify(repo).save(any(Client.class));
        verify(kafka).send(eq("clientes.eventos"), argThat(evt ->
                evt instanceof ClienteEvent ce && ce.getTipo() == ClienteEvent.Tipo.CREATED && ce.getId().equals(10L)
        ));
    }

    @Test @DisplayName("create: identificación duplicada -> 409 CONFLICT")
    void create_duplicado() {
        when(repo.findByIdentificacion("1720000001")).thenReturn(Optional.of(new Client()));
        BusinessException ex = assertThrows(BusinessException.class, () -> service.create(nuevo()));
        assertEquals(409, ex.getStatus().value());
    }

    @Test @DisplayName("get: not found -> 404 NOT_FOUND")
    void get_notFound() {
        when(repo.findById(99L)).thenReturn(Optional.empty());
        BusinessException ex = assertThrows(BusinessException.class, () -> service.get(99L));
        assertEquals(404, ex.getStatus().value());
    }

    @Test @DisplayName("update: cambia identificacion validando duplicado y publica UPDATED")
    void update_ok() {
        Client current = nuevo(); current.setId(1L); current.setIdentificacion("A");
        Client body = new Client(); body.setIdentificacion("B"); body.setNombre("Nuevo");

        when(repo.findById(1L)).thenReturn(Optional.of(current));
        when(repo.findByIdentificacion("B")).thenReturn(Optional.empty());
        when(repo.save(any(Client.class))).thenAnswer(inv -> inv.getArgument(0));

        Client saved = service.update(1L, body);

        assertEquals("B", saved.getIdentificacion());
        assertEquals("Nuevo", saved.getNombre());
        verify(kafka).send(eq("clientes.eventos"), argThat(evt ->
                evt instanceof ClienteEvent ce && ce.getTipo() == ClienteEvent.Tipo.UPDATED && ce.getId().equals(1L)
        ));
    }

    @Test @DisplayName("delete: elimina y publica DELETED")
    void delete_ok() {
        Client c = nuevo(); c.setId(7L);
        when(repo.findById(7L)).thenReturn(Optional.of(c));

        service.delete(7L);

        verify(repo).delete(c);
        verify(kafka).send(eq("clientes.eventos"), argThat(evt ->
                evt instanceof ClienteEvent ce && ce.getTipo() == ClienteEvent.Tipo.DELETED && ce.getId().equals(7L)
        ));
    }

    @Test @DisplayName("list: delega en repo.findAll")
    void list_ok() {
        when(repo.findAll()).thenReturn(List.of(new Client()));
        assertEquals(1, service.list().size());
        verify(repo).findAll();
    }
}
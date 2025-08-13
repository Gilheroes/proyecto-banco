package com.bp.clients.service;

import com.bp.clients.domain.Client;
import com.bp.clients.events.ClienteEvent;
import com.bp.clients.exeption.BusinessException;
import com.bp.clients.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClientService {

    private static final String TOPIC = "clientes.eventos";

    private final ClientRepository repo;
    private final KafkaTemplate<String, Object> kafka;

    @Transactional(readOnly = true)
    public List<Client> list() {
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public Client get(Long id) {
        if (id == null) throw BusinessException.badRequest("Id de cliente es requerido");
        return repo.findById(id).orElseThrow(() -> BusinessException.notFound("Cliente no encontrado"));
    }

    @Transactional
    public Client create(Client c) {
        validarNuevo(c);
        normalizar(c);
        if (c.getEstado() == null) c.setEstado(Boolean.TRUE);

        repo.findByIdentificacion(c.getIdentificacion().trim())
                .ifPresent(x -> { throw BusinessException.conflict("Identificación ya registrada"); });

        Client saved = repo.save(c);
        afterCommit(() -> publishEvent(ClienteEvent.Tipo.CREATED, saved));
        log.info("Cliente creado id={}, identificacion={}", saved.getId(), saved.getIdentificacion());
        return saved;
    }

    @Transactional
    public Client update(Long id, Client change) {
        if (id == null) throw BusinessException.badRequest("Id de cliente es requerido");
        validarCambio(change);
        normalizar(change);

        Client current = get(id);

        if (change.getIdentificacion() != null) {
            String nuevaId = change.getIdentificacion().trim();
            if (!nuevaId.equals(current.getIdentificacion())) {
                repo.findByIdentificacion(nuevaId).ifPresent(x -> {
                    if (!x.getId().equals(id)) throw BusinessException.conflict("Identificación ya registrada");
                });
                current.setIdentificacion(nuevaId);
            }
        }

        if (change.getNombre() != null)      current.setNombre(change.getNombre());
        if (change.getGenero() != null)      current.setGenero(change.getGenero());
        if (change.getEdad() != null)        current.setEdad(change.getEdad());
        if (change.getDireccion() != null)   current.setDireccion(change.getDireccion());
        if (change.getTelefono() != null)    current.setTelefono(change.getTelefono());
        if (change.getContrasena() != null)  current.setContrasena(change.getContrasena());
        if (change.getEstado() != null)      current.setEstado(change.getEstado());

        Client saved = repo.save(current);
        afterCommit(() -> publishEvent(ClienteEvent.Tipo.UPDATED, saved));
        log.info("Cliente actualizado id={}", saved.getId());
        return saved;
    }

    @Transactional
    public void delete(Long id) {
        Client c = get(id);
        repo.delete(c);
        afterCommit(() -> publishEvent(ClienteEvent.Tipo.DELETED, c));
        log.info("Cliente eliminado id={}", id);
    }

    private void validarNuevo(Client c) {
        if (c == null) throw BusinessException.badRequest("Solicitud inválida");
        if (isBlank(c.getNombre()))         throw BusinessException.badRequest("Nombre es requerido");
        if (isBlank(c.getIdentificacion())) throw BusinessException.badRequest("Identificación es requerida");
        if (isBlank(c.getDireccion()))      throw BusinessException.badRequest("Dirección es requerida");
        if (isBlank(c.getTelefono()))       throw BusinessException.badRequest("Teléfono es requerido");
        if (isBlank(c.getContrasena()))     throw BusinessException.badRequest("Contraseña es requerida");
        if (c.getEdad() != null && c.getEdad() < 0)
            throw BusinessException.badRequest("Edad inválida");
    }

    private void validarCambio(Client c) {
        if (c == null) throw BusinessException.badRequest("Solicitud inválida");
        if (c.getEdad() != null && c.getEdad() < 0)
            throw BusinessException.badRequest("Edad inválida");
    }

    private void normalizar(Client c) {
        if (c.getNombre() != null)         c.setNombre(c.getNombre().trim());
        if (c.getGenero() != null)         c.setGenero(c.getGenero().trim());
        if (c.getIdentificacion() != null) c.setIdentificacion(c.getIdentificacion().trim());
        if (c.getDireccion() != null)      c.setDireccion(c.getDireccion().trim());
        if (c.getTelefono() != null)       c.setTelefono(c.getTelefono().trim());
        if (c.getContrasena() != null)     c.setContrasena(c.getContrasena().trim());
    }

    private boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }

    private void publishEvent(ClienteEvent.Tipo tipo, Client c) {
        kafka.send(TOPIC, new ClienteEvent(tipo, c.getId(), c.getNombre(), c.getEstado()));
    }

    private void afterCommit(Runnable action) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override public void afterCommit() { action.run(); }
            });
        } else {
            action.run();
        }
    }
}

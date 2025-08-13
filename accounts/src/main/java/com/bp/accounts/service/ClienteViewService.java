package com.bp.accounts.service;

import com.bp.accounts.domain.ClienteView;
import com.bp.accounts.events.ClienteEvent;
import com.bp.accounts.exception.BusinessException;
import com.bp.accounts.mapper.ClienteViewEventMapper;
import com.bp.accounts.repository.ClienteViewRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClienteViewService {

    private final ClienteViewRepository repository;
    private final ClienteViewEventMapper mapper;

    @Transactional(readOnly = true)
    public Optional<ClienteView> find(Long id) {
        if (id == null) throw BusinessException.badRequest("Id es requerido");
        return repository.findById(id);
    }

    @Transactional(readOnly = true)
    public boolean exists(Long id) {
        if (id == null) return false;
        return repository.existsById(id);
    }

    @Transactional
    public ClienteView save(ClienteView view) {
        if (view == null || view.getId() == null) throw BusinessException.badRequest("ClienteView inválido");
        return repository.save(view);
    }

    @Transactional
    public void upsertFromEvent(ClienteEvent e) {
        if (e == null || e.getTipo() == null) throw BusinessException.badRequest("Evento inválido");
        switch (e.getTipo()) {
            case CREATED, UPDATED -> {
                ClienteView cv = mapper.fromEvent(e);
                repository.save(cv);
                log.info("ClienteView upsert id={}", cv.getId());
            }
            case DELETED -> {
                if (e.getId() == null) throw BusinessException.badRequest("Evento DELETE sin id");
                if (repository.existsById(e.getId())) {
                    repository.deleteById(e.getId());
                    log.info("ClienteView eliminado id={}", e.getId());
                } else {
                    log.info("ClienteView id={} no existe; DELETE ignorado", e.getId());
                }
            }
            default -> throw BusinessException.badRequest("Tipo de evento no soportado: " + e.getTipo());
        }
    }
}
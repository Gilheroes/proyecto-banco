package com.bp.accounts.mapper;

import com.bp.accounts.domain.ClienteView;
import com.bp.accounts.events.ClienteEvent;
import com.bp.accounts.exception.BusinessException;
import org.springframework.stereotype.Component;

@Component
public class ClienteViewEventMapper {

    public ClienteView fromEvent(ClienteEvent e) {
        if (e == null) throw BusinessException.badRequest("Evento nulo");
        if (e.getId() == null) throw BusinessException.badRequest("Evento sin id");
        return new ClienteView(e.getId(), safe(e.getNombre()), e.getEstado() != null ? e.getEstado() : Boolean.TRUE);
    }

    private String safe(String s) { return s == null ? "N/D" : s.trim(); }
}

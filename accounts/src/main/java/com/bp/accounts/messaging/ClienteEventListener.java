package com.bp.accounts.messaging;

import com.bp.accounts.events.ClienteEvent;
import com.bp.accounts.service.ClienteViewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class ClienteEventListener {
    private final ClienteViewService clienteViewService;

    @KafkaListener(topics = "clientes.eventos", groupId = "accounts")
    @Transactional
    public void onClienteEvent(ClienteEvent event) {
        if (event == null) return;
        clienteViewService.upsertFromEvent(event);
        log.debug("Procesado evento {} id={}", event.getTipo(), event.getId());
    }
}

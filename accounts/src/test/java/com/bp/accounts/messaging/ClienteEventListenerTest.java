package com.bp.accounts.messaging;

import com.bp.accounts.events.ClienteEvent;
import com.bp.accounts.service.ClienteViewService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ClienteEventListenerTest {

    @Mock
    ClienteViewService clienteViewService;

    @Test
    void onClienteEvent_delegaEnService() {
        var listener = new ClienteEventListener(clienteViewService);
        var evt = new ClienteEvent(ClienteEvent.Tipo.CREATED, 1L, "Juan", true);

        listener.onClienteEvent(evt);

        verify(clienteViewService, times(1)).upsertFromEvent(evt);
    }
}
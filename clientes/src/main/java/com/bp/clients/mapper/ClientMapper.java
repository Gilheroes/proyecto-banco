package com.bp.clients.mapper;

import com.bp.clients.api.dto.ClientCreateRequest;
import com.bp.clients.api.dto.ClientResponse;
import com.bp.clients.api.dto.ClientUpdateRequest;
import com.bp.clients.domain.Client;

public final class ClientMapper {
    private ClientMapper(){}

    public static Client toEntity(ClientCreateRequest req) {
        Client c = new Client();
        c.setNombre(req.getNombre());
        c.setGenero(req.getGenero());
        c.setEdad(req.getEdad());
        c.setIdentificacion(req.getIdentificacion());
        c.setDireccion(req.getDireccion());
        c.setTelefono(req.getTelefono());
        c.setContrasena(req.getContrasena());
        c.setEstado(req.getEstado());
        return c;
    }

    public static void apply(Client target, ClientUpdateRequest req) {
        if (req.getNombre() != null)
            target.setNombre(req.getNombre());
        if (req.getGenero() != null)
            target.setGenero(req.getGenero());
        if (req.getEdad() != null)
            target.setEdad(req.getEdad());
        if (req.getIdentificacion() != null)
            target.setIdentificacion(req.getIdentificacion());
        if (req.getDireccion() != null)
            target.setDireccion(req.getDireccion());
        if (req.getTelefono() != null)
            target.setTelefono(req.getTelefono());
        if (req.getContrasena() != null)
            target.setContrasena(req.getContrasena());
        if (req.getEstado() != null)
            target.setEstado(req.getEstado());
    }

    public static ClientResponse toResponse(Client c) {
        ClientResponse r = new ClientResponse();
        r.setId(c.getId());
        r.setNombre(c.getNombre());
        r.setGenero(c.getGenero());
        r.setEdad(c.getEdad());
        r.setIdentificacion(c.getIdentificacion());
        r.setDireccion(c.getDireccion());
        r.setTelefono(c.getTelefono());
        r.setEstado(c.getEstado());
        return r;
    }
}

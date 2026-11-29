package com.tienda.bladis.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

public class AvisosPedidoException extends ResponseStatusException {
    public AvisosPedidoException(List<String> message) {
        super(HttpStatus.CONFLICT, String.join(";", message));
    }
}

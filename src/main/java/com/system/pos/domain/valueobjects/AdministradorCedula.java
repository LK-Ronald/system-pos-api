package com.system.pos.domain.valueobjects;

import com.system.pos.domain.exception.AdministradorInvalidoException;

public record AdministradorCedula(String valor) {
    public AdministradorCedula {
        if (valor == null || !valor.matches("[0-9]+")) {
            throw new AdministradorInvalidoException("La cédula debe contener dígitos");
        }
    }
}

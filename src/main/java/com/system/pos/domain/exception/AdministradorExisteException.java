package com.system.pos.domain.exception;

public final class AdministradorExisteException extends DomainException {
    public AdministradorExisteException() {
        super("Ya existe un administrador con esa cédula o correo.");
    }
}

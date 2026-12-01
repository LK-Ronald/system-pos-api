package com.system.pos.domain.exception;

public final class CredencialesInvalidasException extends DomainException {
    public CredencialesInvalidasException() {
        super("Correo o contraseña incorrectos");
    }
}

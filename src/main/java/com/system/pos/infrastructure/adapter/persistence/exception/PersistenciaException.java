package com.system.pos.infrastructure.adapter.persistence.exception;

public final class PersistenciaException extends RuntimeException {
    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}

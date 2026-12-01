package com.system.pos.domain.valueobjects;

import com.system.pos.domain.exception.AdministradorInvalidoException;
import java.util.regex.Pattern;

public record AdministradorCorreo(String valor) {
    private static final Pattern FORMATO = Pattern.compile("[^\\s@]+@[^\\s@]+");

    public AdministradorCorreo {
        if (valor == null || !FORMATO.matcher(valor).matches()) {
            throw new AdministradorInvalidoException("El correo debe contener una dirección válida");
        }
    }
}

package com.system.pos.infrastructure.security;

import com.system.pos.application.port.out.Contrasenas;
import com.system.pos.domain.exception.AdministradorInvalidoException;
import com.system.pos.domain.valueobjects.AdministradorHashContrasena;
import java.nio.charset.StandardCharsets;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public final class ContrasenasBCrypt implements Contrasenas {
    private static final int LIMITE_BYTES = 72;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    public AdministradorHashContrasena generarHash(String contrasena) {
        if (!longitudValida(contrasena)) {
            throw new AdministradorInvalidoException("La contraseña admite como máximo 72 bytes en UTF-8");
        }
        return new AdministradorHashContrasena(encoder.encode(contrasena));
    }

    @Override
    public boolean coincide(String contrasena, AdministradorHashContrasena hash) {
        return longitudValida(contrasena) && encoder.matches(contrasena, hash.valor());
    }

    private boolean longitudValida(String contrasena) {
        return contrasena.getBytes(StandardCharsets.UTF_8).length <= LIMITE_BYTES;
    }
}

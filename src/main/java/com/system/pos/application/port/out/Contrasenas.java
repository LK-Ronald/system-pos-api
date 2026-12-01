package com.system.pos.application.port.out;

import com.system.pos.domain.valueobjects.AdministradorHashContrasena;

public interface Contrasenas {
    AdministradorHashContrasena generarHash(String contrasena);

    boolean coincide(String contrasena, AdministradorHashContrasena hash);
}

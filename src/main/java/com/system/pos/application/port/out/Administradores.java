package com.system.pos.application.port.out;

import com.system.pos.domain.model.Administrador;
import com.system.pos.domain.model.Establecimiento;
import com.system.pos.domain.valueobjects.AdministradorCorreo;
import java.util.Optional;

public interface Administradores {
    /**
     * Guarda ambos modelos en una transacción. La unicidad de cédula y correo es global.
     * Si cualquiera ya existe, lanza AdministradorExisteException y revierte el registro.
     */
    void registrar(Administrador administrador, Establecimiento establecimiento);

    Optional<Administrador> buscarPorCorreo(AdministradorCorreo correo);
}

package com.system.pos.domain.model;

import com.system.pos.domain.exception.AdministradorInvalidoException;
import com.system.pos.domain.valueobjects.AdministradorCedula;
import com.system.pos.domain.valueobjects.AdministradorCorreo;

import com.system.pos.domain.valueobjects.EstablecimientoId;
import com.system.pos.domain.valueobjects.AdministradorHashContrasena;
import java.util.UUID;

public record Administrador(AdministradorCedula cedula, AdministradorCorreo correo, AdministradorHashContrasena hashContrasena, EstablecimientoId establecimientoId) {
    public Administrador {
        if (cedula == null) {
            throw new AdministradorInvalidoException("Se requiere cédula");
        }
        if (correo == null) {
            throw new AdministradorInvalidoException("Se requiere correo");
        }
        if (hashContrasena == null) {
            throw new AdministradorInvalidoException("Se requiere hash de contraseña");
        }
        if (establecimientoId == null) {
            throw new AdministradorInvalidoException("Se requiere establecimientoId");
        }
    }

    public Administrador(String cedula, String correo, String hashContrasena, UUID establecimientoId) {
        this(new AdministradorCedula(cedula), new AdministradorCorreo(correo), new AdministradorHashContrasena(hashContrasena), new EstablecimientoId(establecimientoId));
    }

    @Override
    public String toString() {
        return "Administrador[establecimientoId=" + establecimientoId + "]";
    }
}

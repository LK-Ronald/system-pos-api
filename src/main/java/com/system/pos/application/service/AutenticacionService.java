package com.system.pos.application.service;

import com.system.pos.application.port.in.IniciarSesion;
import com.system.pos.application.port.in.RegistrarAdministrador;
import com.system.pos.application.port.out.Administradores;
import com.system.pos.application.port.out.Contrasenas;
import com.system.pos.application.port.out.EmisorToken;
import com.system.pos.application.service.dto.command.IniciarSesionComando;
import com.system.pos.application.service.dto.command.RegistrarAdministradorComando;
import com.system.pos.application.service.dto.result.RegistroAdministrador;
import com.system.pos.application.service.dto.result.Sesion;
import com.system.pos.application.service.mapper.ResultadosMapper;
import com.system.pos.domain.exception.AdministradorInvalidoException;
import com.system.pos.domain.exception.CredencialesInvalidasException;
import com.system.pos.domain.exception.EstablecimientoInvalidoException;
import com.system.pos.domain.model.Administrador;
import com.system.pos.domain.model.Establecimiento;
import com.system.pos.domain.valueobjects.AdministradorCedula;
import com.system.pos.domain.valueobjects.AdministradorCorreo;
import com.system.pos.domain.valueobjects.EstablecimientoDireccion;

public final class AutenticacionService implements RegistrarAdministrador, IniciarSesion {
    private final Administradores administradores;
    private final Contrasenas contrasenas;
    private final EmisorToken emisorToken;

    public AutenticacionService(Administradores administradores, Contrasenas contrasenas, EmisorToken emisorToken) {
        this.administradores = administradores;
        this.contrasenas = contrasenas;
        this.emisorToken = emisorToken;
    }

    @Override
    public RegistroAdministrador registrar(RegistrarAdministradorComando comando) {
        var cedula = new AdministradorCedula(comando.cedula());
        var correo = new AdministradorCorreo(comando.correo());
        var direccion = comando.direccion();
        if (direccion == null) {
            throw new EstablecimientoInvalidoException("Se requiere una dirección");
        }
        var establecimiento = Establecimiento.registrar(comando.nombreEstablecimiento(),
                new EstablecimientoDireccion(direccion.calle(), direccion.manzana(), direccion.lote()));
        if (comando.contrasena() == null || comando.contrasena().isBlank()) {
            throw new AdministradorInvalidoException("Se requiere contraseña");
        }

        var administrador = new Administrador(cedula, correo, contrasenas.generarHash(comando.contrasena()),
                establecimiento.id());
        administradores.registrar(administrador, establecimiento);
        return ResultadosMapper.de(administrador);
    }

    @Override
    public Sesion iniciarSesion(IniciarSesionComando comando) {
        if (comando.contrasena() == null || comando.contrasena().isBlank()) {
            throw new CredencialesInvalidasException();
        }
        AdministradorCorreo correo;
        try {
            correo = new AdministradorCorreo(comando.correo());
        } catch (AdministradorInvalidoException excepcion) {
            throw new CredencialesInvalidasException();
        }
        var administrador = administradores.buscarPorCorreo(correo)
                .filter(cuenta -> contrasenas.coincide(comando.contrasena(), cuenta.hashContrasena()))
                .orElseThrow(CredencialesInvalidasException::new);
        return new Sesion(emisorToken.emitir(administrador.cedula(), administrador.establecimientoId()));
    }
}

package com.system.pos.application.port.in;

import com.system.pos.application.service.dto.command.IniciarSesionComando;
import com.system.pos.application.service.dto.result.Sesion;

public interface IniciarSesion {
    Sesion iniciarSesion(IniciarSesionComando comando);
}

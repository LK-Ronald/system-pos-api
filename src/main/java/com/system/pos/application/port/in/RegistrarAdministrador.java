package com.system.pos.application.port.in;

import com.system.pos.application.service.dto.command.RegistrarAdministradorComando;
import com.system.pos.application.service.dto.result.RegistroAdministrador;

public interface RegistrarAdministrador {
    RegistroAdministrador registrar(RegistrarAdministradorComando comando);
}

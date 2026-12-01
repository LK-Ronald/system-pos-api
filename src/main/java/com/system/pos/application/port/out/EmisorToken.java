package com.system.pos.application.port.out;

import com.system.pos.domain.valueobjects.AdministradorCedula;
import com.system.pos.domain.valueobjects.EstablecimientoId;

public interface EmisorToken {
    String emitir(AdministradorCedula cedula, EstablecimientoId establecimiento);
}

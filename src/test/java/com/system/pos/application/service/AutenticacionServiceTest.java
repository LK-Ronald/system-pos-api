package com.system.pos.application.service;

import com.system.pos.application.port.out.Administradores;
import com.system.pos.application.port.out.Contrasenas;
import com.system.pos.application.port.out.EmisorToken;
import com.system.pos.application.service.dto.command.IniciarSesionComando;
import com.system.pos.application.service.dto.command.RegistrarAdministradorComando;
import com.system.pos.domain.exception.AdministradorExisteException;
import com.system.pos.domain.exception.CredencialesInvalidasException;
import com.system.pos.domain.model.Administrador;
import com.system.pos.domain.model.Establecimiento;
import com.system.pos.domain.valueobjects.AdministradorCorreo;
import com.system.pos.domain.valueobjects.AdministradorHashContrasena;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AutenticacionServiceTest {
    private final Administradores administradores = mock(Administradores.class);
    private final Contrasenas contrasenas = mock(Contrasenas.class);
    private final EmisorToken emisor = mock(EmisorToken.class);
    private final AutenticacionService servicio = new AutenticacionService(administradores, contrasenas, emisor);
    private final AdministradorHashContrasena hash = new AdministradorHashContrasena("hash-simulado");

    @Test
    void registraAdministradorYEstablecimientoJuntosConElHash() {
        when(contrasenas.generarHash("entrada-prueba")).thenReturn(hash);
        var resultado = servicio.registrar(comando());
        var administrador = ArgumentCaptor.forClass(Administrador.class);
        var establecimiento = ArgumentCaptor.forClass(Establecimiento.class);
        verify(administradores).registrar(administrador.capture(), establecimiento.capture());

        assertEquals(hash, administrador.getValue().hashContrasena());
        assertEquals(establecimiento.getValue().id(), administrador.getValue().establecimientoId());
        assertEquals(establecimiento.getValue().id().valor(), resultado.establecimientoId());
        assertEquals("001", resultado.cedula());
        assertEquals("Centro", establecimiento.getValue().nombre().valor());
        assertFalse(comando().toString().contains("entrada-prueba"));
    }

    @Test
    void propagaElConflictoDelRegistroAtomico() {
        when(contrasenas.generarHash("entrada-prueba")).thenReturn(hash);
        doThrow(new AdministradorExisteException()).when(administradores).registrar(any(), any());

        assertThrows(AdministradorExisteException.class, () -> servicio.registrar(comando()));
        verifyNoInteractions(emisor);
    }

    @Test
    void emiteElTokenConElEstablecimientoDeLaCuenta() {
        var administrador = new Administrador("001", "admin@example.com", hash.valor(), UUID.randomUUID());
        when(administradores.buscarPorCorreo(administrador.correo())).thenReturn(Optional.of(administrador));
        when(contrasenas.coincide("entrada-prueba", hash)).thenReturn(true);
        when(emisor.emitir(administrador.cedula(), administrador.establecimientoId())).thenReturn("token-simulado");

        assertEquals("token-simulado", servicio.iniciarSesion(
                new IniciarSesionComando("admin@example.com", "entrada-prueba")).token());
    }

    @Test
    void noEmiteTokenConContrasenaIncorrectaOCorreoDesconocido() {
        var administrador = new Administrador("001", "admin@example.com", hash.valor(), UUID.randomUUID());
        when(administradores.buscarPorCorreo(administrador.correo())).thenReturn(Optional.of(administrador));
        when(administradores.buscarPorCorreo(new AdministradorCorreo("otro@example.com"))).thenReturn(Optional.empty());

        assertThrows(CredencialesInvalidasException.class,
                () -> servicio.iniciarSesion(new IniciarSesionComando("admin@example.com", "incorrecta")));
        assertThrows(CredencialesInvalidasException.class,
                () -> servicio.iniciarSesion(new IniciarSesionComando("otro@example.com", "entrada-prueba")));
        verifyNoInteractions(emisor);
    }

    private RegistrarAdministradorComando comando() {
        return new RegistrarAdministradorComando("001", "admin@example.com", "entrada-prueba", "Centro",
                new RegistrarAdministradorComando.Direccion("Calle 1", null, null));
    }
}

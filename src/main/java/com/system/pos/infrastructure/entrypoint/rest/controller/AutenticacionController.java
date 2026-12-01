package com.system.pos.infrastructure.entrypoint.rest.controller;

import com.system.pos.application.port.in.IniciarSesion;
import com.system.pos.application.port.in.RegistrarAdministrador;
import com.system.pos.infrastructure.entrypoint.rest.dto.AutenticacionHttp.LoginRequest;
import com.system.pos.infrastructure.entrypoint.rest.dto.AutenticacionHttp.LoginResponse;
import com.system.pos.infrastructure.entrypoint.rest.dto.AutenticacionHttp.RegistroRequest;
import com.system.pos.infrastructure.entrypoint.rest.dto.AutenticacionHttp.RegistroResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación")
public class AutenticacionController {
    private final RegistrarAdministrador registro;
    private final IniciarSesion sesion;

    public AutenticacionController(RegistrarAdministrador registro, IniciarSesion sesion) {
        this.registro = registro;
        this.sesion = sesion;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar un administrador con su establecimiento")
    public RegistroResponse registrar(@Valid @RequestBody RegistroRequest solicitud) {
        return RegistroResponse.de(registro.registrar(solicitud.aComando()));
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión y obtener un JWT Bearer")
    public ResponseEntity<LoginResponse> iniciarSesion(@Valid @RequestBody LoginRequest solicitud) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(LoginResponse.de(sesion.iniciarSesion(solicitud.aComando())));
    }
}

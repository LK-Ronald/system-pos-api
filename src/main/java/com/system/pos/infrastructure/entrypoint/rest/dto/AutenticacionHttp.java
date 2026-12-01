package com.system.pos.infrastructure.entrypoint.rest.dto;

import com.system.pos.application.service.dto.command.IniciarSesionComando;
import com.system.pos.application.service.dto.command.RegistrarAdministradorComando;
import com.system.pos.application.service.dto.result.RegistroAdministrador;
import com.system.pos.application.service.dto.result.Sesion;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public final class AutenticacionHttp {
    private AutenticacionHttp() {}

    public record RegistroRequest(@NotBlank String cedula, @NotBlank @Email String correo,
                                  @NotBlank @Schema(format = "password", accessMode = Schema.AccessMode.WRITE_ONLY)
                                  String contrasena,
                                  @NotBlank String nombreEstablecimiento,
                                  @NotNull @Valid DireccionRequest direccion) {
        public RegistrarAdministradorComando aComando() {
            return new RegistrarAdministradorComando(cedula, correo, contrasena, nombreEstablecimiento,
                    new RegistrarAdministradorComando.Direccion(direccion.calle(), direccion.manzana(), direccion.lote()));
        }

        @Override
        public String toString() {
            return "RegistroRequest";
        }
    }

    public record DireccionRequest(String calle, String manzana, String lote) {}

    public record LoginRequest(@NotBlank String correo,
                               @NotBlank @Schema(format = "password", accessMode = Schema.AccessMode.WRITE_ONLY)
                               String contrasena) {
        public IniciarSesionComando aComando() {
            return new IniciarSesionComando(correo, contrasena);
        }

        @Override
        public String toString() {
            return "LoginRequest";
        }
    }

    public record RegistroResponse(String cedula, String correo, UUID establecimientoId) {
        public static RegistroResponse de(RegistroAdministrador registro) {
            return new RegistroResponse(registro.cedula(), registro.correo(), registro.establecimientoId());
        }
    }

    public record LoginResponse(String token, String tipo) {
        public static LoginResponse de(Sesion sesion) {
            return new LoginResponse(sesion.token(), "Bearer");
        }

        @Override
        public String toString() {
            return "LoginResponse";
        }
    }
}

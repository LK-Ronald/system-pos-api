package com.system.pos.infrastructure.security;

import com.system.pos.application.port.out.EmisorToken;
import com.system.pos.application.service.dto.EstablecimientoAutenticado;
import com.system.pos.domain.valueobjects.AdministradorCedula;
import com.system.pos.domain.valueobjects.EstablecimientoId;
import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

public final class TokensJwt implements EmisorToken {
    public static final String EMISOR = "system-post";
    private static final String AUDIENCIA = "system-post-api";
    private static final String ESTABLECIMIENTO = "establecimiento_id";
    private final JwtEncoder encoder;
    private final Clock reloj;
    private final Duration vigencia;

    public TokensJwt(JwtEncoder encoder, Clock reloj, Duration vigencia) {
        if (vigencia.isNegative() || vigencia.isZero()) {
            throw new IllegalArgumentException("La vigencia del token debe ser positiva");
        }
        this.encoder = encoder;
        this.reloj = reloj;
        this.vigencia = vigencia;
    }

    @Override
    public String emitir(AdministradorCedula cedula, EstablecimientoId establecimiento) {
        var ahora = reloj.instant();
        var claims = JwtClaimsSet.builder()
                .issuer(EMISOR)
                .subject(cedula.valor())
                .audience(List.of(AUDIENCIA))
                .issuedAt(ahora)
                .expiresAt(ahora.plus(vigencia))
                .claim(ESTABLECIMIENTO, establecimiento.valor().toString())
                .build();
        var encabezado = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(encabezado, claims)).getTokenValue();
    }

    public static OAuth2TokenValidatorResult validarClaims(Jwt jwt) {
        var id = jwt.getClaimAsString(ESTABLECIMIENTO);
        var audiencias = jwt.getAudience();
        if (jwt.getSubject() == null || !jwt.getSubject().matches("[0-9]+") || jwt.getExpiresAt() == null
                || audiencias == null || !audiencias.contains(AUDIENCIA) || id == null) {
            return claimsInvalidos();
        }
        try {
            return UUID.fromString(id).toString().equals(id)
                    ? OAuth2TokenValidatorResult.success() : claimsInvalidos();
        } catch (IllegalArgumentException fallo) {
            return claimsInvalidos();
        }
    }

    public static EstablecimientoAutenticado establecimientoDe(Jwt jwt) {
        return new EstablecimientoAutenticado(new EstablecimientoId(UUID.fromString(jwt.getClaimAsString(ESTABLECIMIENTO))));
    }

    private static OAuth2TokenValidatorResult claimsInvalidos() {
        return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "Claims JWT inválidos", null));
    }
}

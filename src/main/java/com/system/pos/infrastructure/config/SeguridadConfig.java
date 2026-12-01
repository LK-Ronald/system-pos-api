package com.system.pos.infrastructure.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.system.pos.application.port.out.Contrasenas;
import com.system.pos.application.port.out.EmisorToken;
import com.system.pos.infrastructure.entrypoint.rest.error.ProblemasHttp;
import com.system.pos.infrastructure.security.ContrasenasBCrypt;
import com.system.pos.infrastructure.security.TokensJwt;
import jakarta.servlet.DispatcherType;
import java.time.Clock;
import java.time.Duration;
import java.util.Base64;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtIssuerValidator;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.AuthenticationEntryPoint;

@Configuration(proxyBeanMethods = false)
public class SeguridadConfig {
    @Bean
    Contrasenas contrasenas() {
        return new ContrasenasBCrypt();
    }

    @Bean
    SecretKey claveJwt(@Value("${pos.jwt.secreto-base64}") String secretoBase64) {
        byte[] bytes;
        try {
            bytes = Base64.getDecoder().decode(secretoBase64);
        } catch (IllegalArgumentException fallo) {
            throw new IllegalArgumentException("JWT_SECRET_BASE64 debe estar codificado en Base64");
        }
        if (bytes.length < 32) {
            throw new IllegalArgumentException("JWT_SECRET_BASE64 debe contener al menos 32 bytes aleatorios");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    EmisorToken emisorToken(SecretKey claveJwt, Clock reloj, @Value("${pos.jwt.minutos}") long minutos) {
        return new TokensJwt(new NimbusJwtEncoder(new ImmutableSecret<>(claveJwt)), reloj, Duration.ofMinutes(minutos));
    }

    @Bean
    JwtDecoder jwtDecoder(SecretKey claveJwt, Clock reloj) {
        var decoder = NimbusJwtDecoder.withSecretKey(claveJwt).macAlgorithm(MacAlgorithm.HS256).build();
        var fechas = new JwtTimestampValidator(Duration.ZERO);
        fechas.setClock(reloj);
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                fechas, new JwtIssuerValidator(TokensJwt.EMISOR), TokensJwt::validarClaims));
        return decoder;
    }

    @Bean
    SecurityFilterChain seguridad(HttpSecurity http, ObjectMapper json) throws Exception {
        AuthenticationEntryPoint noAutenticado = (solicitud, respuesta, excepcion) -> {
            respuesta.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
            ProblemasHttp.escribir(json, respuesta, HttpStatus.UNAUTHORIZED, "Se requiere un token válido");
        };
        AccessDeniedHandler accesoDenegado = (solicitud, respuesta, excepcion) ->
                ProblemasHttp.escribir(json, respuesta, HttpStatus.FORBIDDEN, "Acceso denegado");

        return http
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .requestCache(AbstractHttpConfigurer::disable)
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(reglas -> reglas
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.GET, "/health", "/swagger-ui.html", "/swagger-ui/**",
                                "/v3/api-docs", "/v3/api-docs.yaml", "/v3/api-docs/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/registro", "/api/auth/login").permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(errores -> errores.authenticationEntryPoint(noAutenticado)
                        .accessDeniedHandler(accesoDenegado))
                .oauth2ResourceServer(oauth -> oauth.authenticationEntryPoint(noAutenticado)
                        .accessDeniedHandler(accesoDenegado).jwt(jwt -> {}))
                .build();
    }
}

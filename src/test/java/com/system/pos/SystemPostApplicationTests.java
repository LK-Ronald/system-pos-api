package com.system.pos;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.system.pos.application.port.out.Contrasenas;
import com.system.pos.application.port.out.EmisorToken;
import com.system.pos.domain.model.Administrador;
import com.system.pos.domain.valueobjects.AdministradorCedula;
import com.system.pos.domain.valueobjects.AdministradorCorreo;
import com.system.pos.domain.valueobjects.EstablecimientoId;
import com.system.pos.domain.valueobjects.VentaId;
import com.system.pos.infrastructure.adapter.persistence.jdbc.AdministradoresJdbc;
import com.system.pos.infrastructure.adapter.persistence.jdbc.CatalogoJdbc;
import com.system.pos.infrastructure.adapter.persistence.jdbc.VentasJdbc;
import com.system.pos.infrastructure.security.TokensJwt;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.username=fixture",
        "spring.datasource.password=",
        "spring.sql.init.mode=never",
        "springdoc.api-docs.enabled=true",
        "springdoc.swagger-ui.enabled=true"
})
@AutoConfigureMockMvc
class SystemPostApplicationTests {
    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;
    @Autowired private Contrasenas contrasenas;
    @Autowired private EmisorToken emisor;
    @Autowired private SecretKey clave;
    @Autowired private Clock reloj;
    @MockitoBean private AdministradoresJdbc administradores;
    @MockitoBean private CatalogoJdbc catalogo;
    @MockitoBean private VentasJdbc ventas;

    @DynamicPropertySource
    static void secreto(DynamicPropertyRegistry propiedades) {
        var claveDePrueba = Base64.getEncoder().encodeToString(claveAleatoria().getEncoded());
        propiedades.add("pos.jwt.secreto-base64", () -> claveDePrueba);
    }

    @Test
    void publicaSwaggerYDocumentaBearerSoloEnOperacionesProtegidas() throws Exception {
        mvc.perform(get("/health")).andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("UP"));
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
                .andExpect(jsonPath("$.paths['/api/ventas'].get.security[0].bearerAuth").isArray())
                .andExpect(jsonPath("$.paths['/api/auth/login'].post.security").doesNotExist());
    }

    @Test
    void protegeLasRutasDeNegocioYDevuelveUnProblemaJson() throws Exception {
        mvc.perform(get("/api/productos").param("codigoBarras", "001"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(401));
        verifyNoInteractions(catalogo);
    }

    @Test
    void permiteLoginYUsaSoloElEstablecimientoDelToken() throws Exception {
        var local = EstablecimientoId.nuevo();
        var otro = EstablecimientoId.nuevo();
        var administrador = new Administrador(new AdministradorCedula("001"),
                new AdministradorCorreo("admin@example.com"), contrasenas.generarHash("entrada-prueba"), local);
        when(administradores.buscarPorCorreo(administrador.correo())).thenReturn(Optional.of(administrador));

        var respuesta = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
                {"correo":"admin@example.com","contrasena":"entrada-prueba"}
                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andExpect(jsonPath("$.hashContrasena").doesNotExist())
                .andReturn().getResponse();
        var token = json.readTree(respuesta.getContentAsByteArray()).get("token").asText();

        mvc.perform(get("/api/ventas").param("establecimientoId", otro.valor().toString())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());
        verify(ventas).consultarHistorial(local);
        verify(ventas, never()).consultarHistorial(otro);
    }

    @Test
    void rechazaCredencialesIncorrectasSinEntregarToken() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
                {"correo":"admin@example.com","contrasena":"incorrecta"}
                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.token").doesNotExist());
    }

    @Test
    void rechazaFirmaIncorrectaExpiracionYClaimsInvalidos() throws Exception {
        var ahora = reloj.instant();
        var local = EstablecimientoId.nuevo().valor().toString();
        List<String> invalidos = List.of(
                firmar(claveAleatoria(), local, "system-post-api", ahora.plusSeconds(60)),
                firmar(clave, local, "system-post-api", ahora.minusSeconds(60)),
                firmar(clave, local, "audiencia-ajena", ahora.plusSeconds(60)),
                firmar(clave, "sin-uuid", "system-post-api", ahora.plusSeconds(60))
        );
        for (var token : invalidos) {
            mvc.perform(get("/api/ventas").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.status").value(401));
        }
        verifyNoInteractions(ventas);
    }

    @Test
    void validaElCuerpoDeLaVentaAntesDeConsultarElCatalogo() throws Exception {
        var token = emisor.emitir(new AdministradorCedula("001"), EstablecimientoId.nuevo());
        mvc.perform(post("/api/ventas").header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                        {"lineas":[{"codigoBarras":"001","cantidad":0}]}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400));
        verifyNoInteractions(catalogo, ventas);
    }

    @Test
    void devuelve404CuandoLaVentaNoExisteEnElEstablecimientoAutenticado() throws Exception {
        var local = EstablecimientoId.nuevo();
        var token = emisor.emitir(new AdministradorCedula("001"), local);
        var id = new VentaId(UUID.randomUUID());
        when(ventas.buscar(local, id)).thenReturn(Optional.empty());

        mvc.perform(get("/api/ventas/{id}", id.valor()).header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
        verify(ventas).buscar(local, id);
    }

    private String firmar(SecretKey secreto, String establecimiento, String audiencia, java.time.Instant expiracion) {
        var claims = JwtClaimsSet.builder().issuer(TokensJwt.EMISOR).subject("001")
                .audience(List.of(audiencia)).issuedAt(expiracion.minus(Duration.ofMinutes(5))).expiresAt(expiracion)
                .claim("establecimiento_id", establecimiento).build();
        return new NimbusJwtEncoder(new ImmutableSecret<>(secreto))
                .encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
    }

    private static SecretKey claveAleatoria() {
        var bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return new SecretKeySpec(bytes, "HmacSHA256");
    }
}

package com.system.pos.infrastructure.config;

import com.system.pos.application.port.out.Administradores;
import com.system.pos.application.port.out.Contrasenas;
import com.system.pos.application.port.out.EmisorToken;
import com.system.pos.application.port.out.EscritorCatalogo;
import com.system.pos.application.port.out.LectorCatalogo;
import com.system.pos.application.port.out.LectorVentas;
import com.system.pos.application.port.out.RegistroVentas;
import com.system.pos.application.service.AutenticacionService;
import com.system.pos.application.service.CatalogoService;
import com.system.pos.application.service.VentasService;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class CasosDeUsoConfig {
    @Bean
    Clock reloj() {
        return Clock.systemUTC();
    }

    @Bean
    AutenticacionService autenticacion(Administradores administradores, Contrasenas contrasenas, EmisorToken tokens) {
        return new AutenticacionService(administradores, contrasenas, tokens);
    }

    @Bean
    CatalogoService catalogo(LectorCatalogo lector, EscritorCatalogo escritor) {
        return new CatalogoService(lector, escritor);
    }

    @Bean
    VentasService ventas(LectorCatalogo catalogo, RegistroVentas registro, LectorVentas lector, Clock reloj) {
        return new VentasService(catalogo, registro, lector, reloj);
    }
}

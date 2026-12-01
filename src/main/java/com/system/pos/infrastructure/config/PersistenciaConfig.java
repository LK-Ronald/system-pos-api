package com.system.pos.infrastructure.config;

import com.system.pos.infrastructure.adapter.persistence.jdbc.AdministradoresJdbc;
import com.system.pos.infrastructure.adapter.persistence.jdbc.CatalogoJdbc;
import com.system.pos.infrastructure.adapter.persistence.jdbc.VentasJdbc;
import javax.sql.DataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class PersistenciaConfig {
    @Bean
    AdministradoresJdbc administradoresJdbc(DataSource dataSource) {
        return new AdministradoresJdbc(dataSource);
    }

    @Bean
    CatalogoJdbc catalogoJdbc(DataSource dataSource) {
        return new CatalogoJdbc(dataSource);
    }

    @Bean
    VentasJdbc ventasJdbc(DataSource dataSource) {
        return new VentasJdbc(dataSource);
    }
}

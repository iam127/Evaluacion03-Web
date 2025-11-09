package com.tecsup.restaurante.menu.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@Configuration
@EnableJpaAuditing
public class AuditingConfig {
    // Esta configuración habilita las anotaciones @CreatedDate, @LastModifiedDate, etc.
    // Si quisieras agregar auditoría de quién modificó, necesitarías implementar AuditorAware
}
package com.example.demo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * ⚙️ CONFIGURAÇÃO JPA - Auditoria Automática
 * 
 * HACKATHON MAGIC: Campos preenchidos automaticamente!
 * - criadoEm: Data/hora de criação
 * - atualizadoEm: Data/hora da última atualização
 * - SEM esta config, os campos ficam NULL!
 */
@Configuration // 📌 Marca como classe de configuração do Spring
@EnableJpaAuditing // ✨ ATIVA auditoria: @CreatedDate, @LastModifiedDate
public class JpaConfig {
    // 🎩 Configuração mínima mas ESSENCIAL para auditoria funcionar
}
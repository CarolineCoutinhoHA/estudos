package com.example.demo.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "tb_usuario") // Nome explícito para a tabela
@Getter 
@Setter // Necessário para Spring Security e hash de senha
@NoArgsConstructor
@AllArgsConstructor
@Builder // ✨ Builder pattern para atualizações elegantes
@EntityListeners(AuditingEntityListener.class) // 🔧 Habilita auditoria automática
public class Usuario {
    
    // PK que será usada para associação no Produto
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario") // Nome explícito
    private Long id; 

    // Login: Deve ser único e não nulo
    @Column(nullable = false, unique = true, length = 100)
    private String email; 

    // Senha ENCRIPTADA: Armazenará o hash
    @Column(nullable = false, length = 255)
    private String senha; 

    @Column(nullable = false, length = 50)
    private String nome;

    // Permissão: Usada pelo @PreAuthorize
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20) // Nome e length explícitos
    private Role role;

    // 📅 AUDITORIA AUTOMÁTICA
    @CreatedDate
    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @LastModifiedDate
    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm; 
}
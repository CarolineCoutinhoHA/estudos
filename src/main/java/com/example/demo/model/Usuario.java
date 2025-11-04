package com.example.demo.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tb_usuario") // Nome explícito para a tabela
@Getter 
@Setter // Necessário para Spring Security e hash de senha
@NoArgsConstructor
@AllArgsConstructor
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
}
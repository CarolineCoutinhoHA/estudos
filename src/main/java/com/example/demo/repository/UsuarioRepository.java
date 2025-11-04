package com.example.demo.repository;

import com.example.demo.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// NOTE: Removemos os imports java.util.Optional e as interfaces customizadas

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // 🛑 SEM MÉTODOS CUSTOMIZADOS!
    // Apenas os métodos herdados (save, findById, findAll, etc.) estarão disponíveis.

    // A lógica de busca por email e checagem de existência será feita pelo Service, 
    // usando métodos que o JpaRepository já fornece.
}
package com.example.demo.dto;

import com.example.demo.model.Role;
import java.time.LocalDateTime;

public record UsuarioResponseDTO(
    Long id,
    String nome,
    String email,
    Role role,
    LocalDateTime criadoEm,
    LocalDateTime atualizadoEm
) { }
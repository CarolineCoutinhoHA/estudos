package com.example.demo.dto;

import com.example.demo.model.Role;

public record UsuarioResponseDTO(
    Long id,
    String nome,
    String email,
    Role role
) { }
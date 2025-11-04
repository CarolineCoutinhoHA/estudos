package com.example.demo.dto;

public record LoginResponseDTO(
    String token,
    String nome,
    String email,
    String role
) {}
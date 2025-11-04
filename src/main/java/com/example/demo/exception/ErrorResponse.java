package com.example.demo.exception;

// Usamos Record para garantir que o corpo do erro seja imutável e padronizado.
public record ErrorResponse(
    int status,        // O código HTTP (e.g., 404, 400).
    String errorCode,  // O código interno da aplicação (e.g., RESOURCE_NOT_FOUND).
    String message,    // A mensagem detalhada do erro.
    String path        // A URI da requisição que falhou.
) {}
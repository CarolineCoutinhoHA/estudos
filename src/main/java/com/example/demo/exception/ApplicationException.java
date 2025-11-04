package com.example.demo.exception;

// Esta exceção é um marcador para erros gerais de lógica de aplicação
public class ApplicationException extends RuntimeException {

    public ApplicationException(String message) {
        super(message);
    }
}
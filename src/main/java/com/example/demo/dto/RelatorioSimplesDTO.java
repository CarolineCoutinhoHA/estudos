package com.example.demo.dto;

import java.time.LocalDate;

public record RelatorioSimplesDTO(
    String nomeProduto,
    LocalDate dataDoLote
) { }
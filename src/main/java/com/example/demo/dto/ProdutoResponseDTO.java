package com.example.demo.dto;

import com.example.demo.model.Categoria;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.math.BigDecimal;

public record ProdutoResponseDTO(
    Long id, 
    String nome,
    String descricao,
    boolean disponivel, 
    Categoria categoria,
    LocalDate dataDeLote,
    LocalDate dataValidade,
    Integer quantidade, 
    BigDecimal preco,
    LocalDateTime criadoEm,
    LocalDateTime atualizadoEm
) { }
package com.example.demo.dto;

import com.example.demo.model.Categoria;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.math.BigDecimal;

/**
 * 📦 DTO DE ENTRADA - Validações Robustas
 * 
 * HACKATHON SHOWCASE: Demonstre as validações ao vivo!
 * - Tente enviar nome vazio → Erro 400
 * - Tente enviar preço negativo → Erro 400
 * - Tente enviar data inválida → Erro 400
 * - Todas as mensagens em português!
 */
public record ProdutoRequestDTO(

    // ============================================================================
    // 🏷️ NOME DO PRODUTO - Campo Obrigatório Principal
    // ============================================================================
    /**
     * 🏷️ NOME - Identificação do Produto
     * 
     * HACKATHON DEMO: Teste estas validações!
     * - Envie nome vazio "" → Erro: "O nome do produto é obrigatório"
     * - Envie nome "AB" → Erro: "O nome deve ter entre 3 e 100 caracteres"
     * - Envie nome com 101 chars → Erro de tamanho
     * 
     * VALIDAÇÕES:
     * - @NotBlank: Não pode ser null, vazio ou só espaços
     * - @Size: Entre 3 e 100 caracteres
     */
    @NotBlank(message = "O nome do produto é obrigatório") // ⛔ Não pode ser vazio/null/espaços
    @Size(min = 3, max = 100, message = "O nome deve ter entre 3 e 100 caracteres") // 📏 Tamanho controlado
    String nome,

    // ============================================================================
    // 📝 DESCRIÇÃO - Campo Opcional
    // ============================================================================
    /**
     * 📝 DESCRIÇÃO - Detalhes do Produto (Opcional)
     * 
     * HACKATHON EXPLAIN:
     * - Campo OPCIONAL (pode ser null)
     * - Se informado, máximo 255 caracteres
     * - Usado para detalhes adicionais
     */
    @Size(max = 255, message = "A descrição pode ter no máximo 255 caracteres") // 📏 Limite de tamanho
    String descricao, // ✅ OPCIONAL: Pode ser null
    
    @NotNull(message = "O ID do usuário é obrigatório.") 
    @Positive(message = "O ID do usuário deve ser um número positivo.")
    Long usuarioId,
    
    @NotNull(message = "A categoria é obrigatória.")
    Categoria categoria, 
    
    // Validações temporais
    @NotNull(message = "A data de lote é obrigatória.")
    @PastOrPresent(message = "A data de lote não pode ser futura.")
    LocalDate dataDeLote,

    @NotNull(message = "A data de validade é obrigatória.")
    @Future(message = "A data de validade deve ser futura.")
    LocalDate dataValidade,
    
    // ============================================================================
    // 📦 QUANTIDADE - Controle de Estoque
    // ============================================================================
    /**
     * 📦 QUANTIDADE - Estoque Inicial
     * 
     * HACKATHON DEMO:
     * - Teste quantidade 0 → Erro: "A quantidade mínima deve ser 1"
     * - Teste quantidade negativa → Erro: "A quantidade mínima deve ser 1"
     * - Teste null → Erro: "A quantidade é obrigatória"
     */
    @Min(value = 1, message = "A quantidade mínima deve ser 1.") // 🔢 Mínimo: 1 unidade
    @NotNull(message = "A quantidade é obrigatória.") // ⛔ Não pode ser null
    Integer quantidade,
    
    // ============================================================================
    // 💰 PREÇO - Valor Comercial
    // ============================================================================
    /**
     * 💰 PREÇO - Valor de Venda
     * 
     * HACKATHON SHOWCASE:
     * - BigDecimal: Precisão financeira (sem erros de arredondamento)
     * - @Positive: Deve ser > 0 (não aceita 0 ou negativo)
     * - @NotNull: Campo obrigatório
     * 
     * TESTE:
     * - Preço -100.00 → Erro: "O preço deve ser positivo"
     * - Preço 0.00 → Erro: "O preço deve ser positivo"
     */
    @NotNull(message = "O preço é obrigatório.") // ⛔ Não pode ser null
    @Positive(message = "O preço deve ser positivo.") // 💰 Deve ser > 0 (não aceita zero)
    BigDecimal preco // 💰 BigDecimal para precisão financeira
    
) { 
    // 🎩 RECORD: Imutável, thread-safe, equals/hashCode automáticos
}
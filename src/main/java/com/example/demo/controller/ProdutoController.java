package com.example.demo.controller;

import com.example.demo.dto.ProdutoRequestDTO;
import com.example.demo.dto.ProdutoResponseDTO;
import com.example.demo.service.ProdutoService; // O Cozinheiro Chefe
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder; // Para construir a URL 201 Created

import java.net.URI;
import java.util.List;

/**
 * 🎯 CONTROLLER REST - Porta de Entrada da API
 * 
 * HACKATHON DEMO: Use estes endpoints para impressionar!
 * - POST /api/produtos (Criar)
 * - GET /api/produtos (Listar)
 * - GET /api/produtos/{id} (Buscar)
 * - PUT /api/produtos/{id} (Atualizar)
 * - POST /api/produtos/{id}/venda (Vender - DESTAQUE!)
 * - DELETE /api/produtos/{id} (Soft Delete)
 */
@RestController // 🌐 Marca como Controller REST (retorna JSON automaticamente)
@RequestMapping("/api/produtos") // 📍 Base URL: localhost:8080/api/produtos
@RequiredArgsConstructor // 🔧 Injeção de dependências via construtor
@Slf4j // 📝 Logger automático para rastrear requisições
@Validated // ✅ Valida parâmetros de URL (@Positive, @NotNull)
@Tag(name = "Produtos", description = "API de gerenciamento de produtos") // 📚 Documentação Swagger
public class ProdutoController {

    // 📌 INJEÇÃO DE DEPENDÊNCIA (Constructor Injection - Melhor Prática)
    private final ProdutoService produtoService; // 🎯 Service contém TODA a lógica de negócio

    // ============================================================================
    // 🎆 1. POST: CRIAR PRODUTO - ENDPOINT PRINCIPAL DO HACKATHON!
    // ============================================================================
    /**
     * 🎆 CRIAR PRODUTO - SHOWCASE PRINCIPAL!
     * 
     * HACKATHON DEMO SCRIPT:
     * 1. Mostre JSON válido → 201 Created + Location header
     * 2. Teste dados inválidos → 400 Bad Request + mensagens em português
     * 3. Destaque validações automáticas (@Valid)
     * 4. Explique padrão REST (Location header)
     * 
     * FLUXO TÉCNICO:
     * JSON → @RequestBody → DTO → @Valid → Service → Entity → DB → DTO → JSON
     */
    @PostMapping // 📬 HTTP POST /api/produtos
    @Operation(summary = "Criar produto", description = "Cria um novo produto no sistema") // 📚 Swagger Doc
    public ResponseEntity<ProdutoResponseDTO> criarProduto(
            @RequestBody @Valid ProdutoRequestDTO dto) { // 📦 JSON → DTO + Validação automática
        
        log.info("🎆 [HACKATHON DEMO] Criando produto: {}", dto.nome()); // 📝 Log visível no console
        
        // 🎯 DELEGAÇÃO: Controller apenas roteia, Service processa
        ProdutoResponseDTO produtoCriado = produtoService.criarProduto(dto);

        // 🏆 PADRÃO REST SÊANIOR: Location Header
        // Constrói URI do recurso criado (Ex: /api/produtos/123)
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()           // 📍 URL atual: /api/produtos
                .path("/{id}")                  // 🔗 Adiciona: /{id}
                .buildAndExpand(produtoCriado.id()) // 🔢 Substitui {id} pelo ID real
                .toUri();                       // 🌐 Converte para URI

        // 🏆 RESPOSTA PROFISSIONAL: 201 Created + Location + Body
        return ResponseEntity.created(location).body(produtoCriado);
    }

    // ----------------------------------------------------
    // 2. GET: BUSCAR POR ID (HTTP 200 OK ou 404 via Handler)
    // URL: GET /api/produtos/{id}
    // ----------------------------------------------------
    @GetMapping("/{id}")
    public ResponseEntity<ProdutoResponseDTO> buscarPorId(@PathVariable Long id) {
        // Service lança ResourceNotFoundException (404) se não achar. Controller só delega.
        ProdutoResponseDTO produto = produtoService.buscarPorId(id);
        return ResponseEntity.ok(produto); // 200 OK
    }

    // ----------------------------------------------------
    // 3. GET: LISTAR TODOS DISPONÍVEIS
    // URL: GET /api/produtos
    // ----------------------------------------------------
    @GetMapping
    public ResponseEntity<List<ProdutoResponseDTO>> listarTodosDisponiveis() {
        List<ProdutoResponseDTO> produtos = produtoService.listarTodosDisponiveis();
        return ResponseEntity.ok(produtos); // 200 OK
    }
    
    // ----------------------------------------------------
    // 4. PUT: ATUALIZAR (HTTP 200 OK)
    // URL: PUT /api/produtos/{id}
    // ----------------------------------------------------
    @PutMapping("/{id}")
    public ResponseEntity<ProdutoResponseDTO> atualizarProduto(
            @PathVariable Long id, 
            @RequestBody @Valid ProdutoRequestDTO dto) { // @Valid garante a validade da entrada
        
        ProdutoResponseDTO produtoAtualizado = produtoService.atualizarProduto(id, dto);
        return ResponseEntity.ok(produtoAtualizado);
    }
    
    // ============================================================================
    // 🛍️ 5. POST: REGISTRAR VENDA - DESTAQUE TÉCNICO DO HACKATHON!
    // ============================================================================
    /**
     * 🛍️ REGISTRAR VENDA - FUNCIONALIDADE DE NEGÓCIO!
     * 
     * HACKATHON SHOWCASE:
     * - Demonstre controle de estoque em tempo real
     * - Mostre validações de parâmetros (@Positive)
     * - Provoque erro de estoque insuficiente
     * - Destaque alertas de estoque crítico
     * 
     * EXEMPLO DE USO:
     * POST /api/produtos/1/venda?quantidade=10
     * 
     * VALIDAÇÕES AUTOMÁTICAS:
     * - ID deve ser positivo (@Positive)
     * - Quantidade deve ser positiva (@Positive)
     * - Produto deve existir (404 se não existir)
     * - Estoque deve ser suficiente (400 se insuficiente)
     */
    @PostMapping("/{id}/venda") // 🛍️ POST /api/produtos/{id}/venda
    @Operation(summary = "Registrar venda", description = "Registra uma venda e atualiza o estoque") // 📚 Swagger
    public ResponseEntity<ProdutoResponseDTO> registrarVenda(
            @PathVariable @Positive Long id,           // 🔢 ID do produto (deve ser > 0)
            @RequestParam @Positive Integer quantidade) { // 🔢 Quantidade (deve ser > 0)
        
        log.info("🛍️ [HACKATHON DEMO] Registrando venda - Produto: {}, Quantidade: {}", id, quantidade);
        
        // 🎯 DELEGAÇÃO: Service contém lógica de estoque
        ProdutoResponseDTO produto = produtoService.registrarVenda(id, quantidade);
        
        log.info("✅ Venda registrada com sucesso! Novo estoque: {}", produto.quantidade());
        return ResponseEntity.ok(produto); // 🏆 200 OK + produto atualizado
    }

    // ----------------------------------------------------
    // 6. DELETE: SOFT DELETE (HTTP 204 No Content)
    // URL: DELETE /api/produtos/{id}
    // ----------------------------------------------------
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarProduto(@PathVariable Long id) {
        produtoService.deletarProduto(id);
        // Padrão sênior para DELETE bem-sucedido
        return ResponseEntity.noContent().build(); 
    }
}
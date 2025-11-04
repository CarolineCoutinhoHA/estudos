package com.example.demo.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import java.util.stream.Collectors;

/**
 * 🛑 GLOBAL EXCEPTION HANDLER - Tratamento Centralizado de Erros
 * 
 * HACKATHON POWER: Impressiona juízes com tratamento profissional!
 * - Respostas padronizadas em JSON
 * - Códigos HTTP corretos
 * - Mensagens em português
 * - Logging automático de erros
 * - Captura TODOS os tipos de erro
 */
@ControllerAdvice // 🌐 Intercepta TODAS as exceptions da aplicação
@Slf4j // 📝 Logger para rastrear erros
@Order(Ordered.HIGHEST_PRECEDENCE) // 🏆 Prioridade máxima (executa primeiro)
public class GlobalExceptionHandler {
    
    private String getPath(WebRequest request) {
        return request.getDescription(false).replace("uri=", "");
    }

    private ResponseEntity<ErrorResponse> buildResponse(HttpStatus status, String errorCode, String message, WebRequest request) {
        ErrorResponse errorResponse = new ErrorResponse(
            status.value(),
            errorCode,
            message,
            getPath(request)
        );
        return ResponseEntity.status(status).body(errorResponse);
    }

    // ============================================================================
    // 🔎 1. RECURSO NÃO ENCONTRADO - HTTP 404 NOT FOUND
    // ============================================================================
    /**
     * 🔎 TRATA RECURSOS NÃO ENCONTRADOS
     * 
     * HACKATHON DEMO:
     * - GET /api/produtos/999 (ID inexistente)
     * - Resposta: 404 + JSON padronizado
     * - Log de warning para monitoramento
     * 
     * QUANDO ACONTECE:
     * - Service.findByIdOrThrow() não encontra produto
     * - Service.findUsuarioById() não encontra usuário
     */
    @ExceptionHandler(ResourceNotFoundException.class) // 🎯 Captura ResourceNotFoundException
    public ResponseEntity<ErrorResponse> handleResourceNotFound(ResourceNotFoundException ex, WebRequest request) {
        log.warn("🔎 [404] Resource not found: {}", ex.getMessage()); // 📝 Log para monitoramento
        return buildResponse(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", ex.getMessage(), request);
    }

    // ============================================================================
    // ⚠️ 2. REGRAS DE NEGÓCIO - HTTP 400 BAD REQUEST
    // ============================================================================
    /**
     * ⚠️ TRATA VIOLAÇÕES DE REGRAS DE NEGÓCIO
     * 
     * HACKATHON SHOWCASE:
     * - Estoque insuficiente para venda
     * - Data de validade muito próxima
     * - Categoria vs prazo máximo excedido
     * - Transferência de propriedade não permitida
     * 
     * EXEMPLOS:
     * - Vender 100 quando só tem 50 em estoque
     * - Produto com validade de apenas 10 dias
     */
    @ExceptionHandler(BusinessException.class) // 🎯 Captura BusinessException
    public ResponseEntity<ErrorResponse> handleBusinessError(BusinessException ex, WebRequest request) {
        log.warn("⚠️ [400] Business rule violation: {}", ex.getMessage()); // 📝 Log da regra violada
        return buildResponse(HttpStatus.BAD_REQUEST, "BUSINESS_RULE_VIOLATION", ex.getMessage(), request);
    }
    
    // 2.5. ⚠️ ERRO DE APLICAÇÃO GERAL (HTTP 400 - ApplicationException)
    @ExceptionHandler(ApplicationException.class)
    public ResponseEntity<ErrorResponse> handleApplicationError(ApplicationException ex, WebRequest request) {
        return buildResponse(HttpStatus.BAD_REQUEST, "APPLICATION_ERROR", ex.getMessage(), request);
    }
    
    // 3. 💥 ERRO DE CONCORRÊNCIA (@VERSION) (HTTP 409)
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ErrorResponse> handleOptimisticLock(OptimisticLockingFailureException ex, WebRequest request) {
        return buildResponse(HttpStatus.CONFLICT, "CONCURRENT_MODIFICATION", "O recurso foi alterado por outro usuário. Recarregue e tente novamente.", request);
    }

    // 4. 🛑 ERRO DE INTEGRIDADE DE DADOS (HTTP 409 Conflict ou 400 Bad Request)
    // Ex: Tentativa de salvar um e-mail que já existe (UNIQUE CONSTRAINT)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(DataIntegrityViolationException ex, WebRequest request) {
        // Detecção: Busca por mensagens comuns de restrição única
        String message = "Violação de integridade de dados. Verifique se o e-mail ou CPF já está cadastrado.";
        
        return buildResponse(HttpStatus.CONFLICT, "DATA_INTEGRITY_VIOLATION", message, request);
    }

    // ============================================================================
    // ❌ 5. VALIDAÇÕES DE DTO - HTTP 400 BAD REQUEST
    // ============================================================================
    /**
     * ❌ TRATA ERROS DE VALIDAÇÃO DE DTO (@Valid)
     * 
     * HACKATHON DEMO PRINCIPAL:
     * - Nome vazio → "nome: O nome do produto é obrigatório"
     * - Preço negativo → "preco: O preço deve ser positivo"
     * - Email inválido → "email: Email deve ter formato válido"
     * 
     * COMO FUNCIONA:
     * 1. @Valid no Controller aciona validações
     * 2. Bean Validation verifica annotations do DTO
     * 3. Se inválido: MethodArgumentNotValidException
     * 4. Este handler captura e formata mensagens
     * 5. Cliente recebe 400 + lista de erros em português
     */
    @ExceptionHandler(MethodArgumentNotValidException.class) // 🎯 Captura erros de @Valid
    public ResponseEntity<ErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex, WebRequest request) {
        
        // 🔄 PROCESSA ERROS: Extrai campo + mensagem de cada erro
        String errors = ex.getBindingResult().getFieldErrors()
                .stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage()) // 🏷️ "campo: mensagem"
                .collect(Collectors.joining("; ")); // 🔗 Junta com "; "

        log.warn("❌ [400] Validation errors: {}", errors); // 📝 Log dos erros
        return buildResponse(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Falha na validação dos campos: " + errors, request);
    }

    // 6. 💣 TRATA QUALQUER OUTRO ERRO NÃO MAPEADO (HTTP 500)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex, WebRequest request) {
        log.error("Unexpected error occurred", ex);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_SERVER_ERROR", "Ocorreu um erro interno inesperado no servidor.", request);
    }
}
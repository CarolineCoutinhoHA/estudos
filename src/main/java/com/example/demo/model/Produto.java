package com.example.demo.model;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import java.math.BigDecimal; 

/**
 * 🏢 ENTITY PRINCIPAL - Modelo de Domínio Rico
 * 
 * HACKATHON HIGHLIGHTS:
 * - Auditoria completa (@CreatedDate, @LastModifiedDate, @Version)
 * - Regras de negócio encapsuladas (diminuirEstoque, aumentarEstoque)
 * - Proteção de dados históricos (updatable = false)
 * - Índices para performance
 * - UUID interno para segurança
 */
@Entity // 💾 Marca como tabela do banco de dados
@Table(name = "tb_produto", indexes = { // 🚀 Índices para PERFORMANCE
    @Index(name = "idx_produto_categoria", columnList = "categoria"),     // 🔍 Busca por categoria
    @Index(name = "idx_produto_disponivel", columnList = "disponivel")   // 🔍 Filtro disponíveis
})
@Getter // 🔒 Lombok: Apenas getters (setters controlados manualmente)
@NoArgsConstructor // 🔧 Construtor vazio para JPA
@AllArgsConstructor // 🔧 Construtor completo para testes
@Builder // ✨ Builder pattern para atualizações elegantes
@ToString(onlyExplicitlyIncluded = true) // 📝 ToString apenas campos marcados
@EqualsAndHashCode(onlyExplicitlyIncluded = true) // ⚖️ Equals apenas campos marcados
@EntityListeners(AuditingEntityListener.class) // 🔍 Auditoria automática JPA
@FieldDefaults(level = AccessLevel.PRIVATE) // 🔒 Todos os campos private por padrão
public class Produto {

    // ============================================================================
    // 🔑 IDENTIFICADORES E CONTROLE JPA - FUNDAMENTOS DA ENTITY
    // ============================================================================
    
    /**
     * 🔑 CHAVE PRIMÁRIA - ID Principal
     * 
     * HACKATHON EXPLAIN:
     * - @Id: Marca como chave primária
     * - @GeneratedValue(IDENTITY): Auto-increment do banco
     * - @Column(name): Nome explícito da coluna
     * - @ToString.Include: Aparece no toString() para debug
     */
    @Id // 🔑 Chave primária
    @GeneratedValue(strategy = GenerationType.IDENTITY) // 🔢 Auto-increment (1, 2, 3...)
    @Column(name = "id_produto") // 💾 Nome explícito da coluna no banco
    @ToString.Include // 📝 Aparece no toString() para debug
    Long id; // 🔢 Tipo Long para suportar grandes volumes

    /**
     * 🆔 UUID INTERNO - Segurança Adicional
     * 
     * HACKATHON HIGHLIGHT:
     * - UUID: Identificador único universal (segurança)
     * - updatable = false: NUNCA pode ser alterado
     * - unique = true: Único em todo o banco
     * - @EqualsAndHashCode.Include: Usado para comparação de objetos
     */
    @EqualsAndHashCode.Include // ⚖️ Usado para equals() e hashCode()
    @Column(name = "uuid_interno", updatable = false, nullable = false, unique = true)
    UUID uii; // 🆔 UUID para segurança (gerado automaticamente)

    /**
     * 🔄 CONTROLE DE CONCORRÊNCIA - Evita Conflitos
     * 
     * HACKATHON SHOWCASE:
     * - @Version: JPA incrementa automaticamente a cada update
     * - Evita que 2 usuários editem simultaneamente
     * - Se conflito: OptimisticLockingFailureException
     */
    @Version // 🔄 Controle de concorrência otimista
    @Column(name = "versao", nullable = false)
    Long version; // 🔢 Incrementado automaticamente: 1, 2, 3...
    
    // --- DADOS BÁSICOS ---
    @Column(name = "nome", nullable = false, length = 100)
    private String nome;

    @Column(name = "descricao", nullable = true, length = 255) // Clareza: Opcional
    private String descricao;
    
    @Column(name = "categoria", nullable = false, length = 50) 
    @Enumerated(EnumType.STRING)
    private Categoria categoria;
    
    // --- DADOS DE LOTE (IMUTÁVEIS) ---
    @Column(name = "data_lote", nullable = false, updatable = false) // Proteção Histórica
    private LocalDate dataDeLote; 
    
    @Column(name = "data_validade", nullable = false, updatable = false) // Proteção Histórica
    private LocalDate dataValidade; 
    
    // --- ESTOQUE E PREÇO ---
    @Column(name = "quantidade", nullable = false)
    private Integer quantidade; 
    
    @Column(name = "preco", nullable = false, precision = 10, scale = 2) // Blindagem Financeira
    private BigDecimal preco; 

    // STATUS LÓGICO
    @Column(name = "disponivel", nullable = false)
    @Builder.Default
    private boolean disponivel = true; 

    // --- AUDITORIA ---
    @CreatedDate
    @Column(name = "criado_em", nullable = false, updatable = false) // Fixo
    private LocalDateTime criadoEm;

    @LastModifiedDate
    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;

    // --- RELACIONAMENTO (REGISTRADOR DO PRODUTO - IMUTÁVEL) ---
    @ManyToOne(fetch = FetchType.LAZY) 
    @JoinColumn(name = "fk_registrador_id", nullable = false, updatable = false) // BLINDAGEM NO DB
    @ToString.Exclude
    private Usuario usuario; 

    // --- RELACIONAMENTO (ÚLTIMO OPERADOR/EDITOR) ---
    // REMOVIDO @LastModifiedBy para branch fundação (sem Spring Security)
    // Será adicionado nas branches B/C/E com segurança
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_ultimo_editor_id")
    @ToString.Exclude
    private Usuario ultimoEditor; 

    // ============================================================================
    // ⚙️ CICLO DE VIDA JPA - INICIALIZAÇÃO AUTOMÁTICA
    // ============================================================================
    
    /**
     * ⚙️ INICIALIZAÇÃO AUTOMÁTICA - Antes de Salvar
     * 
     * HACKATHON EXPLAIN:
     * - @PrePersist: Executado ANTES de salvar no banco pela primeira vez
     * - UUID: Gerado automaticamente se não informado
     * - Preço: Inicializado com ZERO se não informado
     */
    @PrePersist // ⚙️ Executado ANTES de salvar pela primeira vez
    public void prePersist() {
        if (uii == null) { 
            uii = UUID.randomUUID(); // 🆔 Gera UUID único automaticamente
        }
        if (preco == null) { 
            preco = BigDecimal.ZERO; // 💰 Preço padrão: R$ 0,00
        }
    }
    
    // ============================================================================
    // 🎯 MÉTODOS DE NEGÓCIO - DOMAIN-DRIVEN DESIGN
    // ============================================================================
    
    // 📝 SETTERS SIMPLES (Atribuição Direta)
    public void setNome(String nome) { this.nome = nome; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public void setPreco(BigDecimal preco) { this.preco = preco; } 
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
    
    /**
     * 👥 ATRIBUIR REGISTRADOR - Usado APENAS na Criação
     * 
     * HACKATHON EXPLAIN:
     * - Método específico para atribuir o criador do produto
     * - Usado apenas uma vez (na criação)
     * - Depois fica imutável (updatable = false)
     */
    public void atribuirRegistrador(Usuario usuario) {
        this.usuario = usuario; // 👥 Define quem criou o produto (imutável)
    }
    
    /**
     * 🛍️ DIMINUIR ESTOQUE - Regra de Negócio Principal!
     * 
     * HACKATHON SHOWCASE:
     * - Validação de negócio na entity (DDD)
     * - Não permite estoque negativo
     * - Lança exceção com mensagem clara
     * - Service captura e converte para BusinessException
     */
    public void diminuirEstoque(Integer quantidade) {
        // 🛑 GUARDA DE SEGURANÇA: Validação de Negócio
        if (this.quantidade < quantidade) {
            throw new IllegalArgumentException(
                "Estoque insuficiente. Tentativa de vender " + quantidade + 
                " quando só havia " + this.quantidade
            );
        }
        this.quantidade -= quantidade; // 🔢 Diminui estoque
    }
    
    /**
     * 📦 AUMENTAR ESTOQUE - Recebimento/Devolução
     * 
     * HACKATHON EXPLAIN:
     * - Usado para recebimento de mercadorias
     * - Usado para devoluções de vendas
     * - Sempre aumenta (sem validação de limite)
     */
    public void aumentarEstoque(Integer quantidade) {
        this.quantidade += quantidade; // 📦 Aumenta estoque
    }
    
    /**
     * ❌ SOFT DELETE - Desativar Produto
     * 
     * HACKATHON HIGHLIGHT:
     * - NãO remove do banco (preserva histórico)
     * - Apenas marca como indisponível
     * - Consultas filtram por disponivel = true
     */
    public void desativar() {
        this.disponivel = false; // ❌ Marca como inativo (soft delete)
    }
    
    /**
     * ✅ REATIVAR PRODUTO - Voltar à Ativa
     */
    public void ativar() {
        this.disponivel = true; // ✅ Marca como ativo novamente
    }
}
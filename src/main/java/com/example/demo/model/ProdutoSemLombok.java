package com.example.demo.model;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import java.math.BigDecimal;

@Entity
@Table(name = "tb_produto", indexes = {
    @Index(name = "idx_produto_categoria", columnList = "categoria"),
    @Index(name = "idx_produto_disponivel", columnList = "disponivel")
})
@EntityListeners(AuditingEntityListener.class)
public class ProdutoSemLombok {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_produto")
    private Long id;

    @Column(name = "uuid_interno", updatable = false, nullable = false, unique = true)
    private UUID uii;

    @Version
    @Column(name = "versao", nullable = false)
    private Long version;
    
    @Column(name = "nome", nullable = false, length = 100)
    private String nome;

    @Column(name = "descricao", nullable = true, length = 255)
    private String descricao;
    
    @Column(name = "categoria", nullable = false, length = 50) 
    @Enumerated(EnumType.STRING)
    private Categoria categoria;
    
    @Column(name = "data_lote", nullable = false, updatable = false)
    private LocalDate dataDeLote; 
    
    @Column(name = "data_validade", nullable = false, updatable = false)
    private LocalDate dataValidade; 
    
    @Column(name = "quantidade", nullable = false)
    private Integer quantidade; 
    
    @Column(name = "preco", nullable = false, precision = 10, scale = 2)
    private BigDecimal preco; 

    @Column(name = "disponivel", nullable = false)
    private boolean disponivel = true; 

    @CreatedDate
    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @LastModifiedDate
    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;

    @ManyToOne(fetch = FetchType.LAZY) 
    @JoinColumn(name = "fk_registrador_id", nullable = false, updatable = false)
    private Usuario usuario; 

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_ultimo_editor_id")
    private Usuario ultimoEditor; 

    // Construtores
    public ProdutoSemLombok() {}

    public ProdutoSemLombok(String nome, String descricao, Categoria categoria, 
                           LocalDate dataDeLote, LocalDate dataValidade, 
                           Integer quantidade, BigDecimal preco) {
        this.nome = nome;
        this.descricao = descricao;
        this.categoria = categoria;
        this.dataDeLote = dataDeLote;
        this.dataValidade = dataValidade;
        this.quantidade = quantidade;
        this.preco = preco;
    }

    // Getters
    public Long getId() { return id; }
    public UUID getUii() { return uii; }
    public Long getVersion() { return version; }
    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
    public Categoria getCategoria() { return categoria; }
    public LocalDate getDataDeLote() { return dataDeLote; }
    public LocalDate getDataValidade() { return dataValidade; }
    public Integer getQuantidade() { return quantidade; }
    public BigDecimal getPreco() { return preco; }
    public boolean isDisponivel() { return disponivel; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public LocalDateTime getAtualizadoEm() { return atualizadoEm; }
    public Usuario getUsuario() { return usuario; }
    public Usuario getUltimoEditor() { return ultimoEditor; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setUii(UUID uii) { this.uii = uii; }
    public void setVersion(Long version) { this.version = version; }
    public void setNome(String nome) { this.nome = nome; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
    public void setDataDeLote(LocalDate dataDeLote) { this.dataDeLote = dataDeLote; }
    public void setDataValidade(LocalDate dataValidade) { this.dataValidade = dataValidade; }
    public void setQuantidade(Integer quantidade) { this.quantidade = quantidade; }
    public void setPreco(BigDecimal preco) { this.preco = preco; }
    public void setDisponivel(boolean disponivel) { this.disponivel = disponivel; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
    public void setAtualizadoEm(LocalDateTime atualizadoEm) { this.atualizadoEm = atualizadoEm; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public void setUltimoEditor(Usuario ultimoEditor) { this.ultimoEditor = ultimoEditor; }

    // Métodos de negócio
    @PrePersist
    public void prePersist() {
        if (uii == null) { 
            uii = UUID.randomUUID();
        }
        if (preco == null) { 
            preco = BigDecimal.ZERO;
        }
    }
    
    public void atribuirRegistrador(Usuario usuario) {
        this.usuario = usuario;
    }
    
    public void diminuirEstoque(Integer quantidade) {
        if (this.quantidade < quantidade) {
            throw new IllegalArgumentException(
                "Estoque insuficiente. Tentativa de vender " + quantidade + 
                " quando só havia " + this.quantidade
            );
        }
        this.quantidade -= quantidade;
    }
    
    public void aumentarEstoque(Integer quantidade) {
        this.quantidade += quantidade;
    }
    
    public void desativar() {
        this.disponivel = false;
    }
    
    public void ativar() {
        this.disponivel = true;
    }

    @Override
    public String toString() {
        return "Produto{" +
                "id=" + id +
                ", nome='" + nome + '\'' +
                ", categoria=" + categoria +
                ", preco=" + preco +
                ", quantidade=" + quantidade +
                ", disponivel=" + disponivel +
                '}';
    }
}
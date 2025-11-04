# 🏢 ENTITY PRODUTO - EXPLICAÇÃO COMPLETA

## 📋 **VISÃO GERAL**
A Entity Produto é o **MODELO DE DOMÍNIO RICO**. Contém dados + comportamentos + regras de negócio.

## 🏗️ **ANNOTATIONS JPA E LOMBOK**

### **@Entity**
```java
@Entity // 💾 Marca como tabela do banco
```
- **O QUE FAZ**: JPA reconhece como entidade persistente
- **RESULTADO**: Spring cria tabela automaticamente
- **HACKATHON TIP**: "Mapeamento objeto-relacional automático"

### **@Table com Índices**
```java
@Table(name = "tb_produto", indexes = {
    @Index(name = "idx_produto_categoria", columnList = "categoria"),
    @Index(name = "idx_produto_disponivel", columnList = "disponivel")
})
```
- **O QUE FAZ**: Define nome da tabela + índices para performance
- **ÍNDICES**: Aceleram consultas por categoria e disponibilidade
- **HACKATHON TIP**: "Otimização de performance com índices automáticos"

### **@Getter (Lombok)**
```java
@Getter // 🔒 Apenas getters automáticos
```
- **O QUE FAZ**: Lombok gera todos os getters
- **ESTRATÉGIA**: Setters são manuais (controle de mutação)
- **VANTAGEM**: Encapsulamento + métodos de negócio controlados

### **@FieldDefaults(level = PRIVATE)**
```java
@FieldDefaults(level = AccessLevel.PRIVATE) // 🔒 Todos private
```
- **O QUE FAZ**: Todos os campos ficam private automaticamente
- **VANTAGEM**: Não precisa escrever `private` em cada campo
- **HACKATHON TIP**: "Encapsulamento automático"

### **@EntityListeners(AuditingEntityListener.class)**
```java
@EntityListeners(AuditingEntityListener.class) // 🔍 Auditoria automática
```
- **O QUE FAZ**: Habilita @CreatedDate e @LastModifiedDate
- **FUNCIONA COM**: @EnableJpaAuditing na configuração
- **RESULTADO**: Campos preenchidos automaticamente

## 🔑 **CAMPOS E MAPEAMENTOS**

### **Chave Primária**
```java
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
@Column(name = "id_produto")
@ToString.Include
private Long id;
```
- **@Id**: Chave primária
- **@GeneratedValue(IDENTITY)**: Auto-increment do banco
- **@Column(name = "id_produto")**: Nome explícito da coluna
- **@ToString.Include**: Aparece no toString()

### **UUID Interno (Segurança)**
```java
@EqualsAndHashCode.Include
@Column(name = "uuid_interno", updatable = false, nullable = false, unique = true)
private UUID uii;
```
- **UUID**: Identificador único universal
- **updatable = false**: Nunca pode ser alterado
- **unique = true**: Único no banco
- **@EqualsAndHashCode.Include**: Usado para comparação
- **HACKATHON TIP**: "Segurança adicional com UUID"

### **Controle de Concorrência**
```java
@Version
@Column(name = "versao", nullable = false)
private Long version;
```
- **@Version**: Controle de concorrência otimista
- **COMO FUNCIONA**: JPA incrementa automaticamente a cada update
- **PROTEÇÃO**: Se dois usuários editam simultaneamente, o segundo recebe erro
- **HACKATHON TIP**: "Controle de concorrência automático"

### **Dados Históricos Protegidos**
```java
@Column(name = "data_lote", nullable = false, updatable = false)
private LocalDate dataDeLote;

@Column(name = "data_validade", nullable = false, updatable = false)
private LocalDate dataValidade;
```
- **updatable = false**: NUNCA podem ser alterados após criação
- **LÓGICA**: Dados históricos são imutáveis
- **HACKATHON TIP**: "Proteção de dados históricos para auditoria"

### **Auditoria Automática**
```java
@CreatedDate
@Column(name = "criado_em", nullable = false, updatable = false)
private LocalDateTime criadoEm;

@LastModifiedDate
@Column(name = "atualizado_em", nullable = false)
private LocalDateTime atualizadoEm;
```
- **@CreatedDate**: Preenchido automaticamente na criação
- **@LastModifiedDate**: Atualizado automaticamente a cada save()
- **FUNCIONA COM**: @EnableJpaAuditing + AuditingEntityListener

### **Relacionamentos**
```java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "fk_registrador_id", nullable = false, updatable = false)
@ToString.Exclude
private Usuario usuario;
```
- **@ManyToOne**: Muitos produtos → Um usuário
- **FetchType.LAZY**: Carrega usuário apenas quando acessado (performance)
- **updatable = false**: Registrador nunca muda
- **@ToString.Exclude**: Não aparece no toString (evita lazy loading)

## 🎯 **MÉTODOS DE NEGÓCIO**

### **@PrePersist - Inicialização**
```java
@PrePersist
public void prePersist() {
    if (uii == null) { uii = UUID.randomUUID(); }
    if (preco == null) { preco = BigDecimal.ZERO; }
}
```
- **QUANDO EXECUTA**: Antes de salvar no banco pela primeira vez
- **LÓGICA**: Inicializa campos obrigatórios
- **UUID**: Gerado automaticamente se não informado

### **Controle de Estoque (Regras de Negócio)**
```java
public void diminuirEstoque(Integer quantidade) {
    if (this.quantidade < quantidade) {
        throw new IllegalArgumentException("Estoque insuficiente. Tentativa de vender " + quantidade + " quando só havia " + this.quantidade);
    }
    this.quantidade -= quantidade;
}
```
- **LÓGICA**: Valida antes de diminuir
- **PROTEÇÃO**: Não permite estoque negativo
- **DOMAIN-DRIVEN DESIGN**: Regra fica na entity

### **Soft Delete**
```java
public void desativar() {
    this.disponivel = false;
}

public void ativar() {
    this.disponivel = true;
}
```
- **SOFT DELETE**: Não remove do banco, apenas marca como inativo
- **VANTAGEM**: Mantém histórico para auditoria
- **CONSULTAS**: Filtram por `disponivel = true`

## 🎪 **DEMONSTRAÇÃO NO HACKATHON**

### **1. Mostre o Mapeamento Automático**:
- Inicie a aplicação
- Acesse H2 Console: `http://localhost:8080/h2-console`
- Mostre tabela `TB_PRODUTO` criada automaticamente
- Destaque os índices criados

### **2. Demonstre Auditoria**:
```sql
-- Crie um produto via API
-- Depois consulte no H2:
SELECT id_produto, nome, criado_em, atualizado_em, versao FROM tb_produto;

-- Atualize o produto via API
-- Consulte novamente - veja atualizado_em e versao mudando!
```

### **3. Teste Controle de Concorrência**:
- Abra produto no Postman
- Simule dois updates simultâneos
- Mostre erro de OptimisticLockingFailureException

### **4. Demonstre Regras de Negócio**:
```bash
# Tente vender mais que o estoque
POST /api/produtos/1/venda?quantidade=999

# Veja erro: "Estoque insuficiente"
```

## 🛡️ **PADRÕES DE DESIGN APLICADOS**

### **Domain-Driven Design**
- **Entidade Rica**: Dados + Comportamentos
- **Regras na Entity**: `diminuirEstoque()`, `ativar()`
- **Linguagem Ubíqua**: Métodos com nomes do domínio

### **Encapsulamento**
- **Getters Automáticos**: @Getter
- **Setters Controlados**: Apenas alguns campos
- **Métodos de Negócio**: Para mutações complexas

### **Auditoria**
- **Quem**: ultimoEditor (será implementado nas branches de segurança)
- **Quando**: criadoEm, atualizadoEm
- **Versão**: @Version para controle de concorrência

### **Performance**
- **Lazy Loading**: Relacionamentos carregados sob demanda
- **Índices**: Consultas otimizadas
- **Soft Delete**: Histórico preservado

## 🔧 **FRASES DE IMPACTO PARA JUÍZES**

1. **"Entity rica com regras de negócio encapsuladas"**
2. **"Auditoria completa: sabemos quem, quando e qual versão"**
3. **"Controle de concorrência automático com @Version"**
4. **"Proteção de dados históricos com updatable=false"**
5. **"Performance otimizada com lazy loading e índices"**
6. **"Domain-Driven Design: comportamentos na entity"**
7. **"Soft delete para preservar histórico de auditoria"**

## 📊 **CAMPOS POR CATEGORIA**

| Categoria | Campos | Propósito |
|-----------|--------|-----------|
| **Identificação** | id, uii | Chaves primária e única |
| **Controle** | version, disponivel | Concorrência e soft delete |
| **Negócio** | nome, categoria, preco, quantidade | Dados do produto |
| **Histórico** | dataDeLote, dataValidade | Imutáveis após criação |
| **Auditoria** | criadoEm, atualizadoEm | Timestamps automáticos |
| **Relacionamentos** | usuario, ultimoEditor | Quem criou/editou |
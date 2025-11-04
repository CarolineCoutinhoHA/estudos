# 🎯 PRODUTOSERVICE - EXPLICAÇÃO COMPLETA

## 📋 **VISÃO GERAL**
O ProdutoService é o **CORAÇÃO** da aplicação. Aqui ficam TODAS as regras de negócio.

## 🏗️ **ARQUITETURA E ANNOTATIONS**

### **@Service**
```java
@Service // 📌 O que faz?
```
- **O QUE FAZ**: Marca a classe como um componente de serviço do Spring
- **COMO FUNCIONA**: Spring cria UMA instância e gerencia automaticamente
- **HACKATHON TIP**: Diga aos juízes "Esta é a camada de negócio da Clean Architecture"

### **@RequiredArgsConstructor**
```java
@RequiredArgsConstructor // 🔧 Substitui @Autowired
```
- **O QUE FAZ**: Lombok gera construtor com todos os campos `final`
- **COMO FUNCIONA**: Spring injeta dependências via construtor (melhor prática)
- **VANTAGEM**: Não precisa de @Autowired, código mais limpo
- **HACKATHON TIP**: "Usamos Constructor Injection, a melhor prática de injeção"

### **@Slf4j**
```java
@Slf4j // 📝 Logger automático
```
- **O QUE FAZ**: Lombok cria automaticamente `private static final Logger log`
- **COMO USAR**: `log.info("mensagem")`, `log.error("erro", exception)`
- **HACKATHON TIP**: Mostre os logs no console durante a demo

### **@Validated**
```java
@Validated // ✅ Validação de parâmetros
```
- **O QUE FAZ**: Habilita validação nos parâmetros dos métodos
- **COMO FUNCIONA**: Funciona com @NotNull, @Positive, @Valid
- **HACKATHON TIP**: "Validação em múltiplas camadas para robustez"

### **@Transactional(readOnly = true)**
```java
@Transactional(readOnly = true) // 🚀 Performance
```
- **O QUE FAZ**: Todas as operações são READ-ONLY por padrão
- **COMO FUNCIONA**: Banco otimiza queries de leitura
- **VANTAGEM**: Performance melhor, menos locks no banco
- **HACKATHON TIP**: "Otimização de performance com transações read-only"

## 🔧 **INJEÇÃO DE DEPENDÊNCIAS**

```java
private final ProdutoRepository produtoRepository; // 💾 Banco de dados
private final UsuarioRepository usuarioRepository;  // 👥 Relacionamentos
private final ProdutoMapper mapper;                 // 🔄 Conversões
```

### **COMO FUNCIONA**:
1. Spring vê os campos `final`
2. @RequiredArgsConstructor gera construtor
3. Spring injeta automaticamente na criação

### **VANTAGENS**:
- ✅ Imutável (final)
- ✅ Testável (pode mockar no construtor)
- ✅ Sem @Autowired (código limpo)

## 📊 **CONSTANTES DE NEGÓCIO**

```java
private static final int VALIDADE_MINIMA_DIAS = 30;           // ⏰ Regra de negócio
private static final int ESTOQUE_MINIMO = 10;                 // 🚨 Alerta crítico
private static final int ESTOQUE_CRITICO_CANCELAMENTO = 5;    // 🆘 Devolução prioritária
```

### **LÓGICA DE NEGÓCIO**:
- **VALIDADE_MINIMA_DIAS**: Produto deve ter pelo menos 30 dias para ser aceito
- **ESTOQUE_MINIMO**: Quando estoque ≤ 10, sistema alerta
- **ESTOQUE_CRITICO_CANCELAMENTO**: Quando estoque ≤ 5, devolução vai direto pro estoque

## 🎯 **MÉTODOS PRINCIPAIS**

### **1. criarProduto() - SHOWCASE PRINCIPAL**

```java
@Transactional // 🔒 Sobrescreve readOnly para escrita
public ProdutoResponseDTO criarProduto(@Valid @NotNull ProdutoRequestDTO dto)
```

#### **FLUXO DE EXECUÇÃO**:
1. **Validação automática**: @Valid valida o DTO
2. **Regras de negócio**: `validarRegrasDeEstoque(dto)`
3. **Conversão**: `mapper.toEntity(dto)` - DTO → Entity
4. **Relacionamento**: Busca usuário e atribui como registrador
5. **Persistência**: Salva no banco
6. **Resposta**: `mapper.toResponseDTO()` - Entity → DTO

#### **VALIDAÇÕES APLICADAS**:
- ✅ DTO válido (@Valid)
- ✅ Validade mínima (30 dias)
- ✅ Data lote < data validade
- ✅ Categoria vs prazo máximo
- ✅ Usuário existe

### **2. registrarVenda() - DESTAQUE TÉCNICO**

```java
public ProdutoResponseDTO registrarVenda(@NotNull @Positive Long produtoId, 
                                       @NotNull @Positive Integer quantidadeVendida)
```

#### **LÓGICA DE NEGÓCIO**:
1. **Busca produto**: Lança 404 se não existir
2. **Verifica disponibilidade**: Produto deve estar ativo
3. **Controle de estoque**: Usa método da entity `diminuirEstoque()`
4. **Alerta crítico**: Se estoque ≤ 10, mostra alerta
5. **Auditoria**: Salva com timestamp automático

#### **TRATAMENTO DE ERROS**:
```java
try {
    produto.diminuirEstoque(quantidadeVendida); 
} catch (IllegalArgumentException e) {
    throw new BusinessException(e.getMessage()); 
}
```
- **LÓGICA**: Entity valida regra, Service trata exceção
- **VANTAGEM**: Regra fica na entity (Domain-Driven Design)

## 🛡️ **MÉTODOS HELPER (VALIDAÇÕES)**

### **findByIdOrThrow()**
```java
private Produto findByIdOrThrow(Long id) {
    return produtoRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Produto com ID " + id + " não encontrado."));
}
```
- **PADRÃO DRY**: Don't Repeat Yourself
- **LÓGICA**: Busca ou lança 404 padronizado
- **USO**: Todos os métodos que precisam buscar produto

### **validarRegrasDeEstoque()**
```java
private void validarRegrasDeEstoque(ProdutoRequestDTO dto) {
    // 1. Validade mínima
    if (dto.dataValidade().isBefore(LocalDate.now().plusDays(VALIDADE_MINIMA_DIAS))) {
         throw new BusinessException("O produto deve ter pelo menos " + VALIDADE_MINIMA_DIAS + " dias de validade para garantir o giro de estoque.");
    }
    
    // 2. Lógica temporal
    if (dto.dataDeLote().isAfter(dto.dataValidade())) {
         throw new BusinessException("A data de lote não pode ser posterior à data de validade.");
    }
    
    // 3. Categoria vs prazo
    if (dto.categoria().excedePrazoMaximo(dto.dataDeLote(), dto.dataValidade())) {
        throw new BusinessException("O prazo entre lote e validade excede o máximo permitido para a categoria " + dto.categoria().name());
    }
}
```

#### **LÓGICA DETALHADA**:
1. **Validade mínima**: Produto deve durar pelo menos 30 dias
2. **Consistência temporal**: Lote não pode ser depois da validade
3. **Regra de categoria**: Cada categoria tem prazo máximo específico

## 🎪 **DEMONSTRAÇÃO NO HACKATHON**

### **ROTEIRO DE APRESENTAÇÃO**:

1. **Mostre a arquitetura**:
   - "Service contém TODAS as regras de negócio"
   - "Injeção de dependências via construtor"
   - "Transações otimizadas para performance"

2. **Demonstre validações**:
   - Crie produto válido ✅
   - Tente criar com data inválida ❌
   - Mostre mensagem de erro em português

3. **Destaque a venda**:
   - Registre uma venda
   - Mostre estoque diminuindo
   - Provoque alerta crítico

### **FRASES DE IMPACTO**:
- "Todas as regras de negócio estão centralizadas no Service"
- "Validação em múltiplas camadas garante robustez"
- "Domain-Driven Design: regras na entity, orquestração no service"
- "Performance otimizada com transações read-only por padrão"
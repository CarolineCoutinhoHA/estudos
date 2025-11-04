# 🧪 TESTES UNITÁRIOS - EXPLICAÇÃO COMPLETA

## 📋 **VISÃO GERAL**
Os testes unitários **PROVAM** que sua lógica funciona. Essencial para impressionar no hackathon!

## 🏗️ **ESTRUTURA DOS TESTES**

### **@ExtendWith(MockitoExtension.class)**
```java
@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {
```
- **O QUE FAZ**: Integra Mockito com JUnit 5
- **RESULTADO**: Permite usar @Mock, @InjectMocks
- **HACKATHON TIP**: "Testes isolados com mocks"

### **@Mock vs @InjectMocks**
```java
@Mock
private ProdutoRepository produtoRepository;  // Mock (falso)

@InjectMocks
private ProdutoService produtoService;        // Real (com mocks injetados)
```
- **@Mock**: Cria objeto falso (mock)
- **@InjectMocks**: Cria objeto real com mocks injetados
- **LÓGICA**: Testa apenas o Service, não o banco

## 🎯 **PADRÃO AAA (Arrange-Act-Assert)**

### **Estrutura de Teste**
```java
@Test
void criarProduto_DeveRetornarProdutoResponseDTO_QuandoDadosValidos() {
    // ARRANGE (Given) - Preparar dados
    when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
    when(mapper.toEntity(produtoRequestDTO)).thenReturn(produto);
    
    // ACT (When) - Executar ação
    ProdutoResponseDTO resultado = produtoService.criarProduto(produtoRequestDTO);
    
    // ASSERT (Then) - Verificar resultado
    assertNotNull(resultado);
    assertEquals("Produto Teste", resultado.nome());
}
```

### **ARRANGE - Preparação**
- **Criar objetos**: DTOs, entities, dados de teste
- **Configurar mocks**: `when().thenReturn()`
- **Definir cenário**: Dados válidos/inválidos

### **ACT - Execução**
- **Chamar método**: O que está sendo testado
- **Uma ação apenas**: Foco no que importa

### **ASSERT - Verificação**
- **Verificar resultado**: `assertEquals()`, `assertNotNull()`
- **Verificar comportamento**: `verify()`

## 🛡️ **TIPOS DE TESTE**

### **1. Teste de Sucesso**
```java
@Test
void criarProduto_DeveRetornarProdutoResponseDTO_QuandoDadosValidos() {
    // Testa fluxo feliz - tudo funciona
}
```
- **OBJETIVO**: Provar que funciona quando deveria
- **CENÁRIO**: Dados válidos, mocks configurados
- **VERIFICAÇÃO**: Resultado correto

### **2. Teste de Exceção**
```java
@Test
void criarProduto_DeveLancarResourceNotFoundException_QuandoUsuarioNaoExiste() {
    // Given
    when(usuarioRepository.findById(1L)).thenReturn(Optional.empty());

    // When & Then
    assertThrows(ResourceNotFoundException.class, 
        () -> produtoService.criarProduto(produtoRequestDTO));
}
```
- **OBJETIVO**: Provar que falha quando deveria
- **CENÁRIO**: Dados inválidos, condições de erro
- **VERIFICAÇÃO**: Exception correta

### **3. Teste de Regra de Negócio**
```java
@Test
void registrarVenda_DeveReduzirEstoque_QuandoQuantidadeDisponivel() {
    // Testa lógica específica do domínio
}
```
- **OBJETIVO**: Provar regras de negócio
- **CENÁRIO**: Situações específicas do domínio
- **VERIFICAÇÃO**: Comportamento esperado

## 🔧 **MOCKITO - CONFIGURAÇÃO**

### **when().thenReturn()**
```java
when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
```
- **O QUE FAZ**: "Quando chamar findById(1L), retorne produto"
- **USO**: Simular retorno de métodos

### **when().thenThrow()**
```java
when(produtoRepository.findById(999L)).thenThrow(new RuntimeException("Erro"));
```
- **O QUE FAZ**: "Quando chamar findById(999L), lance exceção"
- **USO**: Simular erros

### **verify()**
```java
verify(produtoRepository).save(any(Produto.class));
```
- **O QUE FAZ**: Verifica se método foi chamado
- **USO**: Garantir que ação foi executada

### **any(), eq(), anyLong()**
```java
verify(produtoRepository).save(any(Produto.class));  // Qualquer Produto
verify(mapper).toEntity(eq(produtoRequestDTO));      // DTO específico
when(repository.findById(anyLong())).thenReturn(...); // Qualquer Long
```

## 🎪 **DEMONSTRAÇÃO NO HACKATHON**

### **1. Execute os Testes**
```bash
# No terminal:
mvn test

# Ou no IDE: Clique direito na classe → Run Tests
```

### **2. Mostre Cobertura**
- **Todos os cenários**: Sucesso + erro
- **Regras de negócio**: Validações testadas
- **Mocks isolados**: Não depende de banco

### **3. Destaque Qualidade**
- "Testes garantem que a lógica funciona"
- "Cobertura de cenários de sucesso e erro"
- "Testes isolados com mocks"
- "Execução rápida (sem banco)"

## 🏆 **FRASES DE IMPACTO**

1. **"Testes unitários garantem qualidade do código"**
2. **"Cobertura completa: sucesso e cenários de erro"**
3. **"Testes isolados com Mockito - execução rápida"**
4. **"Regras de negócio validadas automaticamente"**
5. **"TDD: desenvolvimento orientado por testes"**
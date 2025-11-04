# 🌐 PRODUTOCONTROLLER - EXPLICAÇÃO COMPLETA

## 📋 **VISÃO GERAL**
O Controller é a **PORTA DE ENTRADA** da API. Recebe requisições HTTP e delega para o Service.

## 🏗️ **ANNOTATIONS E FUNCIONAMENTO**

### **@RestController**
```java
@RestController // 🌐 Controller REST
```
- **O QUE FAZ**: Combina @Controller + @ResponseBody
- **COMO FUNCIONA**: Retorna JSON automaticamente (não precisa @ResponseBody em cada método)
- **HACKATHON TIP**: "API REST que retorna JSON automaticamente"

### **@RequestMapping("/api/produtos")**
```java
@RequestMapping("/api/produtos") // 📍 Base URL
```
- **O QUE FAZ**: Define URL base para TODOS os endpoints da classe
- **RESULTADO**: Todos os métodos herdam `/api/produtos`
- **EXEMPLO**: `@GetMapping("/{id}")` vira `GET /api/produtos/{id}`

### **@RequiredArgsConstructor**
```java
@RequiredArgsConstructor // 🔧 Injeção limpa
```
- **O QUE FAZ**: Gera construtor para campos `final`
- **VANTAGEM**: Não precisa @Autowired
- **HACKATHON TIP**: "Constructor Injection, melhor prática"

### **@Slf4j**
```java
@Slf4j // 📝 Logger automático
```
- **O QUE FAZ**: Cria `log` automaticamente
- **USO**: `log.info("Criando produto: {}", nome)`
- **HACKATHON TIP**: Mostre logs no console durante demo

### **@Validated**
```java
@Validated // ✅ Validação de parâmetros
```
- **O QUE FAZ**: Valida parâmetros de URL e query
- **FUNCIONA COM**: @Positive, @NotNull nos parâmetros
- **EXEMPLO**: `@PathVariable @Positive Long id`

### **@Tag (OpenAPI/Swagger)**
```java
@Tag(name = "Produtos", description = "API de gerenciamento de produtos")
```
- **O QUE FAZ**: Documenta a API no Swagger
- **RESULTADO**: Aparece organizado no Swagger UI
- **HACKATHON TIP**: "Documentação automática da API"

## 🎯 **ENDPOINTS PRINCIPAIS**

### **1. POST /api/produtos - CRIAR PRODUTO**

```java
@PostMapping
@Operation(summary = "Criar produto", description = "Cria um novo produto no sistema")
public ResponseEntity<ProdutoResponseDTO> criarProduto(
        @RequestBody @Valid ProdutoRequestDTO dto) {
```

#### **ANNOTATIONS EXPLICADAS**:
- **@PostMapping**: HTTP POST no endpoint base (`/api/produtos`)
- **@Operation**: Documentação Swagger do endpoint
- **@RequestBody**: JSON da requisição → DTO automaticamente
- **@Valid**: Aciona validações do DTO (Bean Validation)

#### **FLUXO COMPLETO**:
1. **Requisição HTTP POST** com JSON no body
2. **Spring converte** JSON → ProdutoRequestDTO
3. **@Valid aciona** validações do DTO
4. **Se inválido**: GlobalExceptionHandler trata (400 Bad Request)
5. **Se válido**: Chama `produtoService.criarProduto(dto)`
6. **Service processa** e retorna ProdutoResponseDTO
7. **Spring converte** DTO → JSON automaticamente
8. **Resposta HTTP 201** Created com Location header

#### **LOCATION HEADER (PADRÃO REST)**:
```java
URI location = ServletUriComponentsBuilder
        .fromCurrentRequest()
        .path("/{id}")
        .buildAndExpand(produtoCriado.id())
        .toUri();

return ResponseEntity.created(location).body(produtoCriado);
```
- **O QUE FAZ**: Cria URL do recurso criado
- **EXEMPLO**: `Location: /api/produtos/123`
- **PADRÃO REST**: Cliente sabe onde encontrar o recurso criado

### **2. GET /api/produtos/{id} - BUSCAR POR ID**

```java
@GetMapping("/{id}")
public ResponseEntity<ProdutoResponseDTO> buscarPorId(@PathVariable Long id) {
```

#### **ANNOTATIONS EXPLICADAS**:
- **@GetMapping("/{id}")**: GET em `/api/produtos/123`
- **@PathVariable**: Captura `{id}` da URL
- **Long id**: Spring converte string → Long automaticamente

#### **FLUXO**:
1. **GET /api/produtos/123**
2. **Spring extrai** `123` e converte para Long
3. **Chama** `produtoService.buscarPorId(123L)`
4. **Se não existe**: Service lança ResourceNotFoundException
5. **GlobalExceptionHandler** converte em 404 Not Found
6. **Se existe**: Retorna 200 OK com JSON

### **3. POST /api/produtos/{id}/venda - REGISTRAR VENDA**

```java
@PostMapping("/{id}/venda")
@Operation(summary = "Registrar venda", description = "Registra uma venda e atualiza o estoque")
public ResponseEntity<ProdutoResponseDTO> registrarVenda(
        @PathVariable @Positive Long id,
        @RequestParam @Positive Integer quantidade) {
```

#### **ANNOTATIONS EXPLICADAS**:
- **@PathVariable @Positive**: ID deve ser positivo
- **@RequestParam @Positive**: Query parameter deve ser positivo
- **@Positive**: Validação automática (> 0)

#### **EXEMPLO DE USO**:
```
POST /api/produtos/123/venda?quantidade=10
```

#### **VALIDAÇÕES AUTOMÁTICAS**:
- Se `id ≤ 0`: Erro 400 "deve ser positivo"
- Se `quantidade ≤ 0`: Erro 400 "deve ser positivo"
- Se produto não existe: Erro 404 "não encontrado"
- Se estoque insuficiente: Erro 400 "estoque insuficiente"

## 🛡️ **TRATAMENTO DE ERROS AUTOMÁTICO**

### **COMO FUNCIONA**:
1. **Controller** apenas delega para Service
2. **Service** lança exceptions específicas
3. **GlobalExceptionHandler** captura e converte em HTTP

### **FLUXO DE ERRO**:
```java
// 1. Service lança
throw new ResourceNotFoundException("Produto não encontrado");

// 2. GlobalExceptionHandler captura
@ExceptionHandler(ResourceNotFoundException.class)
public ResponseEntity<ErrorResponse> handleResourceNotFound(...)

// 3. Cliente recebe
HTTP 404 Not Found
{
  "status": 404,
  "errorCode": "RESOURCE_NOT_FOUND",
  "message": "Produto não encontrado",
  "path": "/api/produtos/999"
}
```

## 🎪 **DEMONSTRAÇÃO NO HACKATHON**

### **ROTEIRO DE APRESENTAÇÃO**:

#### **1. Mostre a Arquitetura REST**:
- "Controller é apenas roteamento, Service tem a lógica"
- "Padrão REST com códigos HTTP corretos"
- "Documentação automática com OpenAPI"

#### **2. Demonstre Endpoints ao Vivo**:

**Criar Produto (Sucesso)**:
```bash
POST /api/produtos
{
  "nome": "Notebook Gamer",
  "categoria": "NAO_PERECIVEL",
  "dataDeLote": "2024-01-15",
  "dataValidade": "2025-01-15",
  "quantidade": 50,
  "preco": 2500.00,
  "usuarioId": 1
}

# Resposta: 201 Created + Location header
```

**Demonstrar Validações**:
```bash
POST /api/produtos
{
  "nome": "",  # ❌ Nome vazio
  "preco": -100  # ❌ Preço negativo
}

# Resposta: 400 Bad Request com mensagens em português
```

**Registrar Venda**:
```bash
POST /api/produtos/1/venda?quantidade=10

# Mostra estoque diminuindo!
```

#### **3. Destaque Técnico**:
- "Validação em múltiplas camadas"
- "Tratamento de erros centralizado"
- "Códigos HTTP semânticos"
- "Documentação automática"

### **FRASES DE IMPACTO**:
- "API REST seguindo todas as convenções"
- "Validação automática com Bean Validation"
- "Tratamento de erros padronizado e profissional"
- "Documentação automática com OpenAPI/Swagger"
- "Controller limpo: apenas roteamento, lógica no Service"

## 🔧 **CÓDIGOS HTTP USADOS**

| Código | Quando Usar | Exemplo |
|--------|-------------|---------|
| 200 OK | Operação sucesso | GET, PUT |
| 201 Created | Recurso criado | POST |
| 204 No Content | Sucesso sem retorno | DELETE |
| 400 Bad Request | Dados inválidos | Validação falha |
| 404 Not Found | Recurso não existe | ID inexistente |
| 409 Conflict | Conflito de dados | Email duplicado |
| 500 Internal Error | Erro não tratado | Exception genérica |
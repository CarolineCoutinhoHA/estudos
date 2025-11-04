# 🌐 REST API - MELHORES PRÁTICAS PARA HACKATHON

## 📚 ÍNDICE
1. [Princípios REST](#princípios-rest)
2. [Design de URLs](#design-de-urls)
3. [HTTP Status Codes](#http-status-codes)
4. [Request/Response](#requestresponse)
5. [Validação e Tratamento de Erros](#validação-e-tratamento-de-erros)
6. [Versionamento](#versionamento)
7. [Documentação com Swagger](#documentação-com-swagger)
8. [Segurança](#segurança)
9. [Performance](#performance)
10. [Dicas Avançadas](#dicas-avançadas)

---

## 🎯 PRINCÍPIOS REST

### **REST = Representational State Transfer**

#### **6 Princípios Fundamentais:**

1. **Client-Server**: Separação de responsabilidades
2. **Stateless**: Cada requisição é independente
3. **Cacheable**: Respostas podem ser cacheadas
4. **Uniform Interface**: Interface consistente
5. **Layered System**: Arquitetura em camadas
6. **Code on Demand**: Código executável (opcional)

### **Richardson Maturity Model**

```java
// Level 0: The Swamp of POX (Plain Old XML)
POST /api/getProduct
POST /api/createProduct
POST /api/updateProduct

// Level 1: Resources
GET  /api/products/123
POST /api/products
PUT  /api/products/123

// Level 2: HTTP Verbs
GET    /api/products/123     // 200 OK
POST   /api/products         // 201 Created
PUT    /api/products/123     // 200 OK
DELETE /api/products/123     // 204 No Content

// Level 3: Hypermedia Controls (HATEOAS)
{
  "id": 123,
  "nome": "Produto A",
  "_links": {
    "self": { "href": "/api/products/123" },
    "vendas": { "href": "/api/products/123/vendas" },
    "categoria": { "href": "/api/categories/5" }
  }
}
```

---

## 🔗 DESIGN DE URLs

### **Convenções de Nomenclatura**

```java
// ✅ CORRETO
GET    /api/produtos              // Coleção (plural)
GET    /api/produtos/123          // Recurso específico
GET    /api/produtos/123/vendas   // Sub-recurso
POST   /api/produtos              // Criar
PUT    /api/produtos/123          // Atualizar completo
PATCH  /api/produtos/123          // Atualizar parcial
DELETE /api/produtos/123          // Deletar

// ❌ INCORRETO
GET /api/getProdutos              // Verbo na URL
GET /api/produto                  // Singular
GET /api/Produtos                 // Maiúscula
GET /api/produtos_vendas          // Underscore
```

### **Hierarquia de Recursos**

```java
@RestController
@RequestMapping("/api")
public class ProdutoController {
    
    // Produtos
    @GetMapping("/produtos")                    // GET /api/produtos
    @GetMapping("/produtos/{id}")               // GET /api/produtos/123
    @PostMapping("/produtos")                   // POST /api/produtos
    @PutMapping("/produtos/{id}")               // PUT /api/produtos/123
    @DeleteMapping("/produtos/{id}")            // DELETE /api/produtos/123
    
    // Sub-recursos
    @GetMapping("/produtos/{id}/vendas")        // GET /api/produtos/123/vendas
    @PostMapping("/produtos/{id}/vendas")       // POST /api/produtos/123/vendas
    @GetMapping("/produtos/{id}/categoria")     // GET /api/produtos/123/categoria
    
    // Ações específicas (quando necessário)
    @PostMapping("/produtos/{id}/ativar")       // POST /api/produtos/123/ativar
    @PostMapping("/produtos/{id}/desativar")    // POST /api/produtos/123/desativar
    @PostMapping("/produtos/{id}/venda")        // POST /api/produtos/123/venda
}
```

### **Query Parameters**

```java
@RestController
public class ProdutoController {
    
    @GetMapping("/produtos")
    public ResponseEntity<Page<ProdutoResponseDTO>> listar(
        // Filtros
        @RequestParam(required = false) String nome,
        @RequestParam(required = false) Categoria categoria,
        @RequestParam(required = false) BigDecimal precoMin,
        @RequestParam(required = false) BigDecimal precoMax,
        @RequestParam(required = false) Boolean disponivel,
        
        // Paginação
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        
        // Ordenação
        @RequestParam(defaultValue = "nome") String sort,
        @RequestParam(defaultValue = "asc") String direction,
        
        // Campos específicos
        @RequestParam(required = false) String fields
    ) {
        // Implementação...
    }
}

// Exemplos de uso:
// GET /api/produtos?nome=notebook&categoria=ELETRONICOS
// GET /api/produtos?precoMin=100&precoMax=500
// GET /api/produtos?page=0&size=10&sort=preco&direction=desc
// GET /api/produtos?fields=id,nome,preco
```

---

## 📊 HTTP STATUS CODES

### **Códigos Essenciais**

```java
@RestController
public class ProdutoController {
    
    // 2xx Success
    @GetMapping("/produtos/{id}")
    public ResponseEntity<ProdutoResponseDTO> buscar(@PathVariable Long id) {
        ProdutoResponseDTO produto = service.buscarPorId(id);
        return ResponseEntity.ok(produto); // 200 OK
    }
    
    @PostMapping("/produtos")
    public ResponseEntity<ProdutoResponseDTO> criar(@RequestBody @Valid ProdutoRequestDTO dto) {
        ProdutoResponseDTO produto = service.criarProduto(dto);
        
        URI location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(produto.id())
            .toUri();
            
        return ResponseEntity.created(location).body(produto); // 201 Created + Location header
    }
    
    @PutMapping("/produtos/{id}")
    public ResponseEntity<ProdutoResponseDTO> atualizar(
        @PathVariable Long id, 
        @RequestBody @Valid ProdutoRequestDTO dto) {
        
        ProdutoResponseDTO produto = service.atualizarProduto(id, dto);
        return ResponseEntity.ok(produto); // 200 OK
    }
    
    @DeleteMapping("/produtos/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletarProduto(id);
        return ResponseEntity.noContent().build(); // 204 No Content
    }
    
    // 3xx Redirection
    @GetMapping("/produtos/{id}/redirect")
    public ResponseEntity<Void> redirect(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.MOVED_PERMANENTLY)
            .location(URI.create("/api/produtos/" + id))
            .build(); // 301 Moved Permanently
    }
}
```

### **Tratamento de Erros**

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    // 400 Bad Request
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> 
            errors.put(error.getField(), error.getDefaultMessage())
        );
        
        ErrorResponse errorResponse = new ErrorResponse(
            "Dados inválidos",
            "VALIDATION_ERROR",
            errors
        );
        
        return ResponseEntity.badRequest().body(errorResponse); // 400 Bad Request
    }
    
    // 401 Unauthorized
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthentication(AuthenticationException ex) {
        ErrorResponse errorResponse = new ErrorResponse(
            "Credenciais inválidas",
            "AUTHENTICATION_ERROR",
            null
        );
        
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse); // 401
    }
    
    // 403 Forbidden
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAuthorization(AccessDeniedException ex) {
        ErrorResponse errorResponse = new ErrorResponse(
            "Acesso negado",
            "AUTHORIZATION_ERROR",
            null
        );
        
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse); // 403
    }
    
    // 404 Not Found
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        ErrorResponse errorResponse = new ErrorResponse(
            ex.getMessage(),
            "RESOURCE_NOT_FOUND",
            null
        );
        
        return ResponseEntity.notFound().build(); // 404 Not Found
    }
    
    // 409 Conflict
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusiness(BusinessException ex) {
        ErrorResponse errorResponse = new ErrorResponse(
            ex.getMessage(),
            "BUSINESS_ERROR",
            null
        );
        
        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse); // 409
    }
    
    // 422 Unprocessable Entity
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrity(DataIntegrityViolationException ex) {
        ErrorResponse errorResponse = new ErrorResponse(
            "Violação de integridade dos dados",
            "DATA_INTEGRITY_ERROR",
            null
        );
        
        return ResponseEntity.unprocessableEntity().body(errorResponse); // 422
    }
    
    // 500 Internal Server Error
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(Exception ex) {
        log.error("Erro interno do servidor", ex);
        
        ErrorResponse errorResponse = new ErrorResponse(
            "Erro interno do servidor",
            "INTERNAL_SERVER_ERROR",
            null
        );
        
        return ResponseEntity.internalServerError().body(errorResponse); // 500
    }
}
```

---

## 📝 REQUEST/RESPONSE

### **Content Negotiation**

```java
@RestController
public class ProdutoController {
    
    @GetMapping(value = "/produtos/{id}", 
                produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<ProdutoResponseDTO> buscar(
        @PathVariable Long id,
        @RequestHeader(value = "Accept", defaultValue = "application/json") String acceptHeader) {
        
        ProdutoResponseDTO produto = service.buscarPorId(id);
        return ResponseEntity.ok(produto);
    }
    
    @PostMapping(value = "/produtos",
                 consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE},
                 produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<ProdutoResponseDTO> criar(@RequestBody @Valid ProdutoRequestDTO dto) {
        // Implementação...
    }
}
```

### **Headers Importantes**

```java
@RestController
public class ProdutoController {
    
    @GetMapping("/produtos")
    public ResponseEntity<List<ProdutoResponseDTO>> listar(
        @RequestHeader(value = "If-None-Match", required = false) String etag,
        @RequestHeader(value = "If-Modified-Since", required = false) String ifModifiedSince) {
        
        List<ProdutoResponseDTO> produtos = service.listarTodos();
        
        // ETag para cache
        String currentEtag = generateEtag(produtos);
        if (currentEtag.equals(etag)) {
            return ResponseEntity.status(HttpStatus.NOT_MODIFIED).build(); // 304
        }
        
        return ResponseEntity.ok()
            .header("ETag", currentEtag)
            .header("Cache-Control", "max-age=3600") // 1 hora
            .header("Last-Modified", ZonedDateTime.now().toString())
            .body(produtos);
    }
    
    @PostMapping("/produtos")
    public ResponseEntity<ProdutoResponseDTO> criar(@RequestBody @Valid ProdutoRequestDTO dto) {
        ProdutoResponseDTO produto = service.criarProduto(dto);
        
        return ResponseEntity.created(location)
            .header("ETag", generateEtag(produto))
            .header("X-Request-ID", UUID.randomUUID().toString())
            .body(produto);
    }
}
```

### **DTOs Bem Estruturados**

```java
// Request DTO
public record ProdutoRequestDTO(
    @NotBlank(message = "Nome é obrigatório")
    @Size(min = 2, max = 100, message = "Nome deve ter entre 2 e 100 caracteres")
    String nome,
    
    @NotNull(message = "Preço é obrigatório")
    @DecimalMin(value = "0.01", message = "Preço deve ser maior que zero")
    @Digits(integer = 8, fraction = 2, message = "Preço deve ter no máximo 8 dígitos inteiros e 2 decimais")
    BigDecimal preco,
    
    @NotNull(message = "Categoria é obrigatória")
    Categoria categoria,
    
    @NotNull(message = "Quantidade é obrigatória")
    @Min(value = 0, message = "Quantidade não pode ser negativa")
    Integer quantidade,
    
    @Size(max = 500, message = "Descrição deve ter no máximo 500 caracteres")
    String descricao,
    
    @NotNull(message = "Data de validade é obrigatória")
    @Future(message = "Data de validade deve ser futura")
    LocalDate dataValidade,
    
    @NotNull(message = "Data do lote é obrigatória")
    @PastOrPresent(message = "Data do lote não pode ser futura")
    LocalDate dataDeLote
) {
    // Validação customizada
    @AssertTrue(message = "Data do lote deve ser anterior à data de validade")
    public boolean isDataLoteValida() {
        return dataDeLote == null || dataValidade == null || dataDeLote.isBefore(dataValidade);
    }
}

// Response DTO
public record ProdutoResponseDTO(
    Long id,
    String nome,
    BigDecimal preco,
    Categoria categoria,
    Integer quantidade,
    String descricao,
    LocalDate dataValidade,
    LocalDate dataDeLote,
    Boolean disponivel,
    LocalDateTime criadoEm,
    LocalDateTime atualizadoEm,
    String criadoPor,
    String atualizadoPor,
    Long version
) {}

// DTO para listagem (menos campos)
public record ProdutoSummaryDTO(
    Long id,
    String nome,
    BigDecimal preco,
    Categoria categoria,
    Integer quantidade,
    Boolean disponivel
) {}
```

---

## ✅ VALIDAÇÃO E TRATAMENTO DE ERROS

### **Bean Validation**

```java
// Validações customizadas
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ProdutoValidator.class)
public @interface ValidProduto {
    String message() default "Produto inválido";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}

public class ProdutoValidator implements ConstraintValidator<ValidProduto, ProdutoRequestDTO> {
    
    @Override
    public boolean isValid(ProdutoRequestDTO produto, ConstraintValidatorContext context) {
        boolean valid = true;
        
        // Validação complexa: categoria vs prazo de validade
        if (produto.categoria() == Categoria.PERECIVEL) {
            long diasValidade = ChronoUnit.DAYS.between(produto.dataDeLote(), produto.dataValidade());
            if (diasValidade > 30) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate(
                    "Produtos perecíveis não podem ter mais de 30 dias de validade")
                    .addPropertyNode("dataValidade")
                    .addConstraintViolation();
                valid = false;
            }
        }
        
        return valid;
    }
}

// Usar no DTO
@ValidProduto
public record ProdutoRequestDTO(
    // campos...
) {}
```

### **Grupos de Validação**

```java
// Interfaces para grupos
public interface CreateGroup {}
public interface UpdateGroup {}

// DTO com grupos
public record ProdutoRequestDTO(
    @Null(groups = CreateGroup.class, message = "ID deve ser nulo na criação")
    @NotNull(groups = UpdateGroup.class, message = "ID é obrigatório na atualização")
    Long id,
    
    @NotBlank(groups = {CreateGroup.class, UpdateGroup.class})
    String nome
) {}

// Controller com grupos
@RestController
@Validated
public class ProdutoController {
    
    @PostMapping("/produtos")
    public ResponseEntity<ProdutoResponseDTO> criar(
        @RequestBody @Validated(CreateGroup.class) ProdutoRequestDTO dto) {
        // Implementação...
    }
    
    @PutMapping("/produtos/{id}")
    public ResponseEntity<ProdutoResponseDTO> atualizar(
        @PathVariable Long id,
        @RequestBody @Validated(UpdateGroup.class) ProdutoRequestDTO dto) {
        // Implementação...
    }
}
```

### **Error Response Padronizado**

```java
public record ErrorResponse(
    String message,
    String code,
    LocalDateTime timestamp,
    String path,
    Map<String, Object> details
) {
    public ErrorResponse(String message, String code, Map<String, Object> details) {
        this(message, code, LocalDateTime.now(), null, details);
    }
}

// Uso no exception handler
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(
        MethodArgumentNotValidException ex, 
        HttpServletRequest request) {
        
        Map<String, Object> details = new HashMap<>();
        Map<String, String> fieldErrors = new HashMap<>();
        
        ex.getBindingResult().getFieldErrors().forEach(error -> 
            fieldErrors.put(error.getField(), error.getDefaultMessage())
        );
        
        details.put("fieldErrors", fieldErrors);
        details.put("rejectedValue", ex.getBindingResult().getTarget());
        
        ErrorResponse errorResponse = new ErrorResponse(
            "Dados de entrada inválidos",
            "VALIDATION_ERROR",
            LocalDateTime.now(),
            request.getRequestURI(),
            details
        );
        
        return ResponseEntity.badRequest().body(errorResponse);
    }
}
```

---

## 🔄 VERSIONAMENTO

### **Estratégias de Versionamento**

```java
// 1. URL Path Versioning
@RestController
@RequestMapping("/api/v1/produtos")
public class ProdutoV1Controller {
    // Versão 1
}

@RestController
@RequestMapping("/api/v2/produtos")
public class ProdutoV2Controller {
    // Versão 2
}

// 2. Header Versioning
@RestController
@RequestMapping("/api/produtos")
public class ProdutoController {
    
    @GetMapping(headers = "API-Version=1")
    public ResponseEntity<ProdutoV1DTO> listarV1() {
        // Versão 1
    }
    
    @GetMapping(headers = "API-Version=2")
    public ResponseEntity<ProdutoV2DTO> listarV2() {
        // Versão 2
    }
}

// 3. Accept Header Versioning
@RestController
public class ProdutoController {
    
    @GetMapping(value = "/api/produtos", produces = "application/vnd.api.v1+json")
    public ResponseEntity<ProdutoV1DTO> listarV1() {
        // Versão 1
    }
    
    @GetMapping(value = "/api/produtos", produces = "application/vnd.api.v2+json")
    public ResponseEntity<ProdutoV2DTO> listarV2() {
        // Versão 2
    }
}

// 4. Query Parameter Versioning
@RestController
public class ProdutoController {
    
    @GetMapping(value = "/api/produtos", params = "version=1")
    public ResponseEntity<ProdutoV1DTO> listarV1() {
        // Versão 1
    }
    
    @GetMapping(value = "/api/produtos", params = "version=2")
    public ResponseEntity<ProdutoV2DTO> listarV2() {
        // Versão 2
    }
}
```

---

## 📚 DOCUMENTAÇÃO COM SWAGGER

### **Configuração Avançada**

```java
@Configuration
public class SwaggerConfig {
    
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Sistema de Gestão de Produtos API")
                .version("2.0")
                .description("API REST completa para gerenciamento de produtos com autenticação JWT")
                .termsOfService("https://example.com/terms")
                .contact(new Contact()
                    .name("Hackathon Team")
                    .email("team@hackathon.com")
                    .url("https://github.com/CarolineCoutinhoHA/estudos"))
                .license(new License()
                    .name("MIT License")
                    .url("https://opensource.org/licenses/MIT")))
            .externalDocs(new ExternalDocumentation()
                .description("Documentação Completa")
                .url("https://docs.example.com"))
            .addSecurityItem(new SecurityRequirement().addList("Bearer Authentication"))
            .components(new Components()
                .addSecuritySchemes("Bearer Authentication",
                    new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                        .description("Insira o token JWT (sem 'Bearer ')"))
                .addSchemas("ErrorResponse", new Schema<ErrorResponse>()
                    .type("object")
                    .description("Resposta padrão de erro")))
            .servers(Arrays.asList(
                new Server().url("http://localhost:8080").description("Desenvolvimento"),
                new Server().url("https://api.example.com").description("Produção")
            ));
    }
}
```

### **Documentação Detalhada**

```java
@RestController
@RequestMapping("/api/produtos")
@Tag(name = "Produtos", description = "Operações relacionadas ao gerenciamento de produtos")
public class ProdutoController {
    
    @PostMapping
    @Operation(
        summary = "Criar novo produto",
        description = "Cria um novo produto no sistema com todas as validações de negócio aplicadas",
        tags = {"Produtos"}
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "201",
            description = "Produto criado com sucesso",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ProdutoResponseDTO.class),
                examples = @ExampleObject(
                    name = "Produto criado",
                    value = """
                        {
                          "id": 1,
                          "nome": "Notebook Dell",
                          "preco": 2500.00,
                          "categoria": "ELETRONICOS",
                          "quantidade": 10,
                          "disponivel": true
                        }
                        """
                )
            ),
            headers = @Header(
                name = "Location",
                description = "URL do recurso criado",
                schema = @Schema(type = "string")
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Dados de entrada inválidos",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Não autorizado - Token JWT inválido ou ausente"
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Acesso negado - Usuário sem permissão"
        )
    })
    public ResponseEntity<ProdutoResponseDTO> criar(
        @RequestBody 
        @Valid 
        @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Dados do produto a ser criado",
            required = true,
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ProdutoRequestDTO.class),
                examples = @ExampleObject(
                    name = "Exemplo de produto",
                    value = """
                        {
                          "nome": "Notebook Dell Inspiron",
                          "preco": 2500.00,
                          "categoria": "ELETRONICOS",
                          "quantidade": 10,
                          "descricao": "Notebook para uso profissional",
                          "dataValidade": "2025-12-31",
                          "dataDeLote": "2024-01-15"
                        }
                        """
                )
            )
        ) 
        ProdutoRequestDTO dto) {
        
        // Implementação...
    }
    
    @GetMapping
    @Operation(
        summary = "Listar produtos",
        description = "Lista produtos com filtros opcionais e paginação"
    )
    @Parameters({
        @Parameter(
            name = "nome",
            description = "Filtro por nome do produto (busca parcial)",
            example = "notebook",
            schema = @Schema(type = "string")
        ),
        @Parameter(
            name = "categoria",
            description = "Filtro por categoria",
            example = "ELETRONICOS",
            schema = @Schema(implementation = Categoria.class)
        ),
        @Parameter(
            name = "page",
            description = "Número da página (inicia em 0)",
            example = "0",
            schema = @Schema(type = "integer", minimum = "0")
        ),
        @Parameter(
            name = "size",
            description = "Tamanho da página",
            example = "20",
            schema = @Schema(type = "integer", minimum = "1", maximum = "100")
        )
    })
    public ResponseEntity<Page<ProdutoResponseDTO>> listar(
        @RequestParam(required = false) String nome,
        @RequestParam(required = false) Categoria categoria,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size) {
        
        // Implementação...
    }
}
```

---

## 🔐 SEGURANÇA

### **CORS Configuration**

```java
@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
            .allowedOrigins("http://localhost:3000", "https://app.example.com")
            .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
            .allowedHeaders("*")
            .allowCredentials(true)
            .maxAge(3600);
    }
}
```

### **Rate Limiting**

```java
@Component
public class RateLimitingFilter implements Filter {
    
    private final Map<String, List<Long>> requestCounts = new ConcurrentHashMap<>();
    private final int MAX_REQUESTS = 100;
    private final long TIME_WINDOW = 60000; // 1 minuto
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        String clientIp = getClientIp(httpRequest);
        
        if (isRateLimited(clientIp)) {
            httpResponse.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            httpResponse.getWriter().write("Rate limit exceeded");
            return;
        }
        
        chain.doFilter(request, response);
    }
    
    private boolean isRateLimited(String clientIp) {
        long currentTime = System.currentTimeMillis();
        
        requestCounts.computeIfAbsent(clientIp, k -> new ArrayList<>());
        List<Long> requests = requestCounts.get(clientIp);
        
        // Remove requisições antigas
        requests.removeIf(time -> currentTime - time > TIME_WINDOW);
        
        if (requests.size() >= MAX_REQUESTS) {
            return true;
        }
        
        requests.add(currentTime);
        return false;
    }
}
```

---

## ⚡ PERFORMANCE

### **Paginação Eficiente**

```java
@RestController
public class ProdutoController {
    
    @GetMapping("/produtos")
    public ResponseEntity<Page<ProdutoResponseDTO>> listar(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(defaultValue = "nome") String sort,
        @RequestParam(defaultValue = "asc") String direction) {
        
        // Validar parâmetros
        if (size > 100) size = 100; // Limite máximo
        
        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction) 
            ? Sort.Direction.DESC 
            : Sort.Direction.ASC;
            
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));
        
        Page<ProdutoResponseDTO> produtos = service.listarPaginado(pageable);
        
        return ResponseEntity.ok()
            .header("X-Total-Count", String.valueOf(produtos.getTotalElements()))
            .header("X-Total-Pages", String.valueOf(produtos.getTotalPages()))
            .body(produtos);
    }
}
```

### **Cache HTTP**

```java
@RestController
public class ProdutoController {
    
    @GetMapping("/produtos/{id}")
    public ResponseEntity<ProdutoResponseDTO> buscar(
        @PathVariable Long id,
        @RequestHeader(value = "If-None-Match", required = false) String ifNoneMatch) {
        
        ProdutoResponseDTO produto = service.buscarPorId(id);
        
        // Gerar ETag baseado no conteúdo
        String etag = "\"" + produto.hashCode() + "\"";
        
        // Verificar se o cliente já tem a versão atual
        if (etag.equals(ifNoneMatch)) {
            return ResponseEntity.status(HttpStatus.NOT_MODIFIED)
                .eTag(etag)
                .build();
        }
        
        return ResponseEntity.ok()
            .eTag(etag)
            .cacheControl(CacheControl.maxAge(Duration.ofMinutes(5)))
            .body(produto);
    }
}
```

---

## 💡 DICAS AVANÇADAS

### **1. Async Processing**

```java
@RestController
public class ProdutoController {
    
    @PostMapping("/produtos/import")
    public ResponseEntity<Map<String, String>> importarProdutos(
        @RequestParam("file") MultipartFile file) {
        
        // Processar assincronamente
        CompletableFuture<Void> future = service.importarProdutosAsync(file);
        
        String jobId = UUID.randomUUID().toString();
        
        // Armazenar referência do job
        jobService.salvarJob(jobId, future);
        
        Map<String, String> response = Map.of(
            "jobId", jobId,
            "status", "PROCESSING",
            "statusUrl", "/api/jobs/" + jobId
        );
        
        return ResponseEntity.accepted()
            .header("Location", "/api/jobs/" + jobId)
            .body(response);
    }
    
    @GetMapping("/jobs/{jobId}")
    public ResponseEntity<Map<String, Object>> verificarStatus(@PathVariable String jobId) {
        JobStatus status = jobService.getStatus(jobId);
        
        Map<String, Object> response = Map.of(
            "jobId", jobId,
            "status", status.getStatus(),
            "progress", status.getProgress(),
            "result", status.getResult()
        );
        
        return ResponseEntity.ok(response);
    }
}
```

### **2. Conditional Requests**

```java
@RestController
public class ProdutoController {
    
    @PutMapping("/produtos/{id}")
    public ResponseEntity<ProdutoResponseDTO> atualizar(
        @PathVariable Long id,
        @RequestBody @Valid ProdutoRequestDTO dto,
        @RequestHeader(value = "If-Match", required = false) String ifMatch) {
        
        ProdutoResponseDTO produtoAtual = service.buscarPorId(id);
        
        // Verificar concorrência otimista
        if (ifMatch != null) {
            String currentEtag = "\"" + produtoAtual.version() + "\"";
            if (!currentEtag.equals(ifMatch)) {
                return ResponseEntity.status(HttpStatus.PRECONDITION_FAILED).build();
            }
        }
        
        ProdutoResponseDTO produtoAtualizado = service.atualizarProduto(id, dto);
        
        return ResponseEntity.ok()
            .eTag("\"" + produtoAtualizado.version() + "\"")
            .body(produtoAtualizado);
    }
}
```

### **3. Bulk Operations**

```java
@RestController
public class ProdutoController {
    
    @PostMapping("/produtos/batch")
    public ResponseEntity<List<ProdutoResponseDTO>> criarEmLote(
        @RequestBody @Valid List<ProdutoRequestDTO> produtos) {
        
        // Validar tamanho do lote
        if (produtos.size() > 100) {
            throw new BusinessException("Máximo 100 produtos por lote");
        }
        
        List<ProdutoResponseDTO> criados = service.criarEmLote(produtos);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(criados);
    }
    
    @PatchMapping("/produtos/batch")
    public ResponseEntity<List<ProdutoResponseDTO>> atualizarEmLote(
        @RequestBody @Valid List<ProdutoUpdateDTO> updates) {
        
        List<ProdutoResponseDTO> atualizados = service.atualizarEmLote(updates);
        
        return ResponseEntity.ok(atualizados);
    }
}
```

---

## 🎯 RESUMO PARA HACKATHON

### **Checklist de Qualidade:**

- ✅ **URLs RESTful**: Recursos em plural, hierarquia clara
- ✅ **HTTP Status corretos**: 200, 201, 204, 400, 401, 403, 404, 409, 500
- ✅ **Validação robusta**: Bean Validation + validações customizadas
- ✅ **Tratamento de erros**: GlobalExceptionHandler com respostas padronizadas
- ✅ **Documentação**: Swagger com exemplos e descrições detalhadas
- ✅ **Segurança**: CORS, Rate Limiting, Autenticação JWT
- ✅ **Performance**: Paginação, Cache HTTP, ETags
- ✅ **Headers apropriados**: Location, ETag, Cache-Control

### **Frases de impacto:**
- "API RESTful seguindo as melhores práticas do Richardson Maturity Model"
- "Tratamento de erros padronizado com códigos HTTP apropriados"
- "Documentação automática e interativa com Swagger/OpenAPI"
- "Validação em múltiplas camadas com Bean Validation"
- "Cache HTTP implementado com ETags para otimização de performance"